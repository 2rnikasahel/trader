package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow

class TraderRepository(private val dao: TradeDao) {

    val accounts: Flow<List<TradeAccountEntity>> = dao.getAllAccounts()
    val defaultAccount: Flow<TradeAccountEntity?> = dao.getDefaultAccount()
    val strategies: Flow<List<StrategyConfigEntity>> = dao.getAllStrategies()
    val openTrades: Flow<List<TradeEntity>> = dao.getOpenTrades()
    val closedTrades: Flow<List<TradeEntity>> = dao.getClosedTrades()
    val recentLogs: Flow<List<LogEntity>> = dao.getRecentLogs()

    suspend fun seedDefaultsIfEmpty() {
        // Default Strategies
        val defaultStrategies = listOf(
            StrategyConfigEntity(
                id = 1,
                keyName = "MICRO_PROFIT",
                titleFa = "استراتژی رشد سود خرد (Micro-Profit Accumulator)",
                descriptionFa = "صید سودهای ۳ تا ۸ پیپ در فواصل زمانی کوتاه با معامله خودکار و ترکیب سود (Auto-Compounding) جهت رشد شتابان حساب.",
                isActive = true,
                lotSize = 0.02,
                targetProfitPips = 5.0,
                stopLossPips = 12.0,
                maxDailyTrades = 100,
                isAutoCompound = true
            ),
            StrategyConfigEntity(
                id = 2,
                keyName = "SMC_SCALPER",
                titleFa = "استراتژی نقدینگی و اوردربلاک (Smart Money Concepts)",
                descriptionFa = "شناسایی ورود بانک‌ها، اوردربلاک‌های H1/M15 و شکار نقدینگی قبل از حرکت‌های پرقدرت market.",
                isActive = false,
                lotSize = 0.05,
                targetProfitPips = 25.0,
                stopLossPips = 10.0,
                maxDailyTrades = 15,
                isAutoCompound = false
            ),
            StrategyConfigEntity(
                id = 3,
                keyName = "GRID_BOT",
                titleFa = "ربات شبکه‌ای کم‌ریسک (Safe Grid Scalper)",
                descriptionFa = "ارسال سفارشات شبکه‌ای خرید و فروش در نواحی رنج با مدیریت سود متوسط و کنترل دراوداون.",
                isActive = false,
                lotSize = 0.01,
                targetProfitPips = 10.0,
                stopLossPips = 30.0,
                maxDailyTrades = 40,
                isAutoCompound = true
            ),
            StrategyConfigEntity(
                id = 4,
                keyName = "TREND_BREAKOUT",
                titleFa = "شکارچی شکست سطح (Trend & Breakout Master)",
                descriptionFa = "ورود هوشمند در هنگام شکست کانال‌های قیمتی و خطوط روند کلیدی طلا و جفت ارزها.",
                isActive = false,
                lotSize = 0.03,
                targetProfitPips = 40.0,
                stopLossPips = 20.0,
                maxDailyTrades = 10,
                isAutoCompound = false
            ),
            StrategyConfigEntity(
                id = 5,
                keyName = "AI_SENTIMENT",
                titleFa = "هوش مصنوعی و فیلتر اخبار (AI Machine Sentiment)",
                descriptionFa = "تحلیل اخبار فورس‌ماژور و اخبار اقتصادی ForexFactory و جلوگیری از معامله در تقویم اقتصادی داغ.",
                isActive = true,
                lotSize = 0.02,
                targetProfitPips = 18.0,
                stopLossPips = 15.0,
                maxDailyTrades = 20,
                isAutoCompound = true
            )
        )
        dao.insertStrategies(defaultStrategies)

        // Default Accounts (XChief & FTMO Prop)
        val accountXChief = TradeAccountEntity(
            id = 1,
            accountName = "حساب زنده xChief ECN",
            accountNumber = "8841920",
            serverName = "XChief-Direct",
            brokerName = "xChief",
            accountType = "LIVE",
            initialBalance = 10000.0,
            currentBalance = 10845.50,
            equity = 10920.20,
            leverage = "1:500",
            isConnected = true,
            isDefault = true,
            investorPassword = "••••••••",
            masterPassword = "••••••••"
        )

        val accountProp = TradeAccountEntity(
            id = 2,
            accountName = "حساب پراپ ۱۰۰ هزار دلاری FTMO",
            accountNumber = "9904123",
            serverName = "FTMO-Server3",
            brokerName = "FTMO (Prop Firm)",
            accountType = "PROP",
            initialBalance = 100000.0,
            currentBalance = 104250.00,
            equity = 104890.00,
            leverage = "1:100",
            isConnected = true,
            isDefault = false,
            propMaxDailyLossPercent = 5.0,
            propMaxTotalLossPercent = 10.0,
            propProfitTargetPercent = 10.0,
            investorPassword = "••••••••",
            masterPassword = "••••••••"
        )

        dao.insertAccount(accountXChief)
        dao.insertAccount(accountProp)

        // Seed initial log
        dao.insertLog(
            LogEntity(
                tag = "MT_SERVER",
                level = "SUCCESS",
                message = "اتصال موفقیت‌آمیز به سرور XChief-Direct (پینگ: 14ms)"
            )
        )
        dao.insertLog(
            LogEntity(
                tag = "MICRO_PROFIT",
                level = "INFO",
                message = "استراتژی رشد سود خرد آماده‌سازی شد. تارگت ۵ پیپ."
            )
        )
    }

    suspend fun setDefaultAccount(account: TradeAccountEntity) {
        dao.clearDefaultAccounts()
        dao.updateAccount(account.copy(isDefault = true))
    }

    suspend fun updateAccount(account: TradeAccountEntity) {
        dao.updateAccount(account)
    }

    suspend fun insertAccount(account: TradeAccountEntity): Long {
        return dao.insertAccount(account)
    }

    suspend fun updateStrategy(strategy: StrategyConfigEntity) {
        dao.updateStrategy(strategy)
    }

    suspend fun openNewTrade(trade: TradeEntity): Long {
        val id = dao.insertTrade(trade)
        dao.insertLog(
            LogEntity(
                tag = "ORDER_EXEC",
                level = "INFO",
                message = "سفارش ${if (trade.orderType == "BUY") "خرید" else "فروش"} ${trade.lotSize} لات ${trade.symbol} در قیمت ${trade.openPrice} ثبت شد."
            )
        )
        return id
    }

    suspend fun closeTrade(trade: TradeEntity, closePrice: Double, pnl: Double, closeReason: String) {
        val updated = trade.copy(
            status = closeReason,
            closePrice = closePrice,
            profitLoss = pnl,
            closeTime = System.currentTimeMillis()
        )
        dao.updateTrade(updated)
        dao.insertLog(
            LogEntity(
                tag = "ORDER_EXEC",
                level = if (pnl >= 0) "SUCCESS" else "WARN",
                message = "سفارش #${trade.ticketNumber} بسته شد ($closeReason). سود/زیان: ${if (pnl >= 0) "+$" else "-$"}${String.format("%.2f", Math.abs(pnl))}"
            )
        )
    }

    suspend fun logMessage(tag: String, level: String, message: String) {
        dao.insertLog(LogEntity(tag = tag, level = level, message = message))
    }
}
