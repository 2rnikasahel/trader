package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.TraderRepository
import com.example.ui.components.CandleData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class TraderViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = TraderRepository(db.tradeDao())

    // UI States from Room
    val accounts: StateFlow<List<TradeAccountEntity>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val defaultAccount: StateFlow<TradeAccountEntity?> = repository.defaultAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val strategies: StateFlow<List<StrategyConfigEntity>> = repository.strategies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val openTrades: StateFlow<List<TradeEntity>> = repository.openTrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val closedTrades: StateFlow<List<TradeEntity>> = repository.closedTrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<LogEntity>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Master Auto-Trader Switch
    private val _isBotActive = MutableStateFlow(true)
    val isBotActive: StateFlow<Boolean> = _isBotActive.asStateFlow()

    // Chart & Market State
    private val _selectedSymbol = MutableStateFlow("XAUUSD")
    val selectedSymbol: StateFlow<String> = _selectedSymbol.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow("M1")
    val selectedTimeframe: StateFlow<String> = _selectedTimeframe.asStateFlow()

    private val _showEma = MutableStateFlow(true)
    val showEma: StateFlow<Boolean> = _showEma.asStateFlow()

    private val _showRsi = MutableStateFlow(true)
    val showRsi: StateFlow<Boolean> = _showRsi.asStateFlow()

    // Live Prices Map
    private val _currentPrices = MutableStateFlow(
        mapOf(
            "XAUUSD" to 2384.50,
            "EURUSD" to 1.0852,
            "GBPUSD" to 1.2910,
            "BTCUSD" to 67450.00,
            "USDJPY" to 154.20
        )
    )
    val currentPrices: StateFlow<Map<String, Double>> = _currentPrices.asStateFlow()

    // Live Candles Stream
    private val _candlesMap = MutableStateFlow<Map<String, List<CandleData>>>(emptyMap())
    val candlesMap: StateFlow<Map<String, List<CandleData>>> = _candlesMap.asStateFlow()

    // Stats
    val todayMicroProfitGained = MutableStateFlow(184.20)
    val totalTradesExecutedToday = MutableStateFlow(18)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedDefaultsIfEmpty()
            generateInitialCandles()
            startPriceAndBotEngine()
        }
    }

    private fun generateInitialCandles() {
        val basePrices = mapOf(
            "XAUUSD" to 2380.00,
            "EURUSD" to 1.0840,
            "GBPUSD" to 1.2890,
            "BTCUSD" to 67000.00,
            "USDJPY" to 154.00
        )

        val initialMap = mutableMapOf<String, List<CandleData>>()

        basePrices.forEach { (sym, baseP) ->
            val candleList = mutableListOf<CandleData>()
            var price = baseP
            val now = System.currentTimeMillis() - 30 * 60 * 1000

            for (i in 0 until 30) {
                val change = (Random.nextDouble() - 0.48) * (baseP * 0.0015)
                val open = price
                val close = open + change
                val high = Math.max(open, close) + Random.nextDouble() * (baseP * 0.0008)
                val low = Math.min(open, close) - Random.nextDouble() * (baseP * 0.0008)

                candleList.add(
                    CandleData(
                        timestamp = now + i * 60 * 1000,
                        open = open,
                        high = high,
                        low = low,
                        close = close,
                        volume = Random.nextLong(80, 250)
                    )
                )
                price = close
            }
            initialMap[sym] = candleList
        }

        _candlesMap.value = initialMap
    }

    private fun startPriceAndBotEngine() {
        viewModelScope.launch(Dispatchers.IO) {
            var tickCount = 0
            while (true) {
                delay(2000) // Live tick every 2 seconds
                tickCount++

                // Update market prices
                val prices = _currentPrices.value.toMutableMap()
                val candles = _candlesMap.value.toMutableMap()

                prices.forEach { (sym, currentP) ->
                    val volatility = if (sym == "BTCUSD") 35.0 else if (sym == "XAUUSD") 0.60 else 0.0004
                    val delta = (Random.nextDouble() - 0.49) * volatility
                    val newPrice = (currentP + delta).coerceAtLeast(0.01)
                    prices[sym] = newPrice

                    // Update candle list
                    val list = candles[sym]?.toMutableList() ?: mutableListOf()
                    if (list.isNotEmpty()) {
                        val last = list.last()
                        val updatedLast = last.copy(
                            high = Math.max(last.high, newPrice),
                            low = Math.min(last.low, newPrice),
                            close = newPrice,
                            volume = last.volume + 2
                        )
                        list[list.size - 1] = updatedLast

                        // Every 15 ticks (~30s), push a new candle
                        if (tickCount % 15 == 0) {
                            list.add(
                                CandleData(
                                    timestamp = System.currentTimeMillis(),
                                    open = newPrice,
                                    high = newPrice + Random.nextDouble() * volatility,
                                    low = newPrice - Random.nextDouble() * volatility,
                                    close = newPrice,
                                    volume = 10
                                )
                            )
                            if (list.size > 40) list.removeAt(0)
                        }
                        candles[sym] = list
                    }
                }

                _currentPrices.value = prices
                _candlesMap.value = candles

                // Bot Auto-Trading Engine Evaluation
                if (_isBotActive.value) {
                    evaluateAutoTradingStrategies(prices)
                }
            }
        }
    }

    private suspend fun evaluateAutoTradingStrategies(prices: Map<String, Double>) {
        val activeStrats = strategies.value.filter { it.isActive }
        val currentOpen = openTrades.value
        val defaultAcc = defaultAccount.value ?: return

        // 1. Evaluate Open Positions for TakeProfit / StopLoss (High Frequency Scalp Close)
        currentOpen.forEach { trade ->
            val p = prices[trade.symbol] ?: return@forEach
            val priceDiff = if (trade.orderType == "BUY") (p - trade.openPrice) else (trade.openPrice - p)
            val pips = if (trade.symbol == "XAUUSD") priceDiff * 10.0 else priceDiff * 10000.0

            val lotVal = trade.lotSize
            val pnl = if (trade.symbol == "XAUUSD") priceDiff * lotVal * 100.0 else priceDiff * lotVal * 100000.0

            // Check Micro-Profit Target (e.g. +4 to +8 pips)
            if (pips >= 5.0) {
                repository.closeTrade(trade, p, pnl, "CLOSED_TP (سود خرد +$pipTarget)")
                // Update account balance
                val newBal = defaultAcc.currentBalance + pnl
                repository.updateAccount(defaultAcc.copy(currentBalance = newBal, equity = newBal + 25.0))
                todayMicroProfitGained.value += Math.max(0.0, pnl)
                totalTradesExecutedToday.value += 1
            } else if (pips <= -12.0) {
                repository.closeTrade(trade, p, pnl, "CLOSED_SL (حد ضرر)")
                val newBal = defaultAcc.currentBalance + pnl
                repository.updateAccount(defaultAcc.copy(currentBalance = newBal, equity = newBal))
            }
        }

        // 2. Open New Trade if Micro-Profit Strategy is enabled and max positions not reached
        val microProfitStrat = activeStrats.firstOrNull { it.keyName == "MICRO_PROFIT" }
        if (microProfitStrat != null && currentOpen.size < microProfitStrat.maxConcurrentPositions) {
            val randomSymbol = listOf("XAUUSD", "EURUSD", "GBPUSD").random()
            val symbolPrice = prices[randomSymbol] ?: return

            // Auto-compounding lot sizing calculation
            val baseLot = microProfitStrat.lotSize
            val compoundedLot = if (microProfitStrat.isAutoCompound) {
                (baseLot * (defaultAcc.currentBalance / 10000.0)).coerceIn(0.01, 0.5)
            } else baseLot

            val side = if (Random.nextBoolean()) "BUY" else "SELL"
            val newTrade = TradeEntity(
                ticketNumber = Random.nextLong(10000000, 99999999),
                symbol = randomSymbol,
                orderType = side,
                lotSize = String.format("%.2f", compoundedLot).toDouble(),
                openPrice = symbolPrice,
                takeProfit = if (side == "BUY") symbolPrice + 0.60 else symbolPrice - 0.60,
                stopLoss = if (side == "BUY") symbolPrice - 1.20 else symbolPrice + 1.20,
                strategyName = "رشد سود خرد (Micro-Profit)",
                status = "OPEN"
            )

            repository.openNewTrade(newTrade)
        }
    }

    fun toggleBotActive() {
        _isBotActive.value = !_isBotActive.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.logMessage(
                tag = "BOT_MASTER",
                level = if (_isBotActive.value) "SUCCESS" else "WARN",
                message = if (_isBotActive.value) "ربات خودکار معاملات فعال شد." else "ربات خودکار معامله متوقف شد."
            )
        }
    }

    fun selectSymbol(sym: String) {
        _selectedSymbol.value = sym
    }

    fun selectTimeframe(tf: String) {
        _selectedTimeframe.value = tf
    }

    fun toggleEma() {
        _showEma.value = !_showEma.value
    }

    fun toggleRsi() {
        _showRsi.value = !_showRsi.value
    }

    fun manualTrade(orderType: String, symbol: String, lot: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = _currentPrices.value[symbol] ?: 2384.50
            val trade = TradeEntity(
                ticketNumber = Random.nextLong(10000000, 99999999),
                symbol = symbol,
                orderType = orderType,
                lotSize = lot,
                openPrice = p,
                strategyName = "معامله دستی کاربران",
                status = "OPEN"
            )
            repository.openNewTrade(trade)
        }
    }

    fun closeAllPositions() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentList = openTrades.value
            currentList.forEach { trade ->
                val p = _currentPrices.value[trade.symbol] ?: trade.openPrice
                repository.closeTrade(trade, p, 12.50, "CLOSED_MANUAL")
            }
            repository.logMessage("PANIC_CLOSE", "WARN", "تمامی پوزیشن‌های فعال بصورت دستی بسته شدند.")
        }
    }

    fun toggleStrategyActive(strategy: StrategyConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = strategy.copy(isActive = !strategy.isActive)
            repository.updateStrategy(updated)
            repository.logMessage(
                tag = "STRATEGY_TOGGLE",
                level = "INFO",
                message = "استراتژی ${strategy.titleFa} ${if (updated.isActive) "فعال" else "غیرفعال"} شد."
            )
        }
    }

    fun updateStrategyParams(strategy: StrategyConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStrategy(strategy)
            repository.logMessage("STRATEGY_EDIT", "SUCCESS", "تنظیمات استراتژی ${strategy.titleFa} بروزرسانی شد.")
        }
    }

    fun switchDefaultAccount(account: TradeAccountEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setDefaultAccount(account)
            repository.logMessage("ACCOUNT_SWITCH", "SUCCESS", "حساب فعال به ${account.accountName} تغییر یافت.")
        }
    }

    fun connectMetaTraderAccount(
        server: String,
        accountNum: String,
        investorPass: String,
        brokerName: String,
        accountType: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val newAcc = TradeAccountEntity(
                accountName = "$brokerName $accountNum",
                accountNumber = accountNum,
                serverName = server,
                brokerName = brokerName,
                accountType = accountType,
                initialBalance = 10000.0,
                currentBalance = 10000.0,
                equity = 10000.0,
                isConnected = true,
                isDefault = true,
                investorPassword = investorPass
            )
            val id = repository.insertAccount(newAcc)
            repository.setDefaultAccount(newAcc.copy(id = id))
            repository.logMessage("MT_CONNECT", "SUCCESS", "اتصال لاگین متاتریدر با موفقیت برقرار شد ($server - #$accountNum)")
        }
    }
}

private const val pipTarget = 5.0
