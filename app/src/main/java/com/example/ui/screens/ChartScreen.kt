package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TraderViewModel
import com.example.ui.components.CandlestickChart
import com.example.ui.theme.*

@Composable
fun ChartScreen(viewModel: TraderViewModel) {
    val selectedSymbol by viewModel.selectedSymbol.collectAsState()
    val selectedTf by viewModel.selectedTimeframe.collectAsState()
    val candlesMap by viewModel.candlesMap.collectAsState()
    val prices by viewModel.currentPrices.collectAsState()
    val openTrades by viewModel.openTrades.collectAsState()

    val showEma by viewModel.showEma.collectAsState()
    val showRsi by viewModel.showRsi.collectAsState()

    val symbols = listOf("XAUUSD", "EURUSD", "GBPUSD", "BTCUSD", "USDJPY")
    val timeframes = listOf("M1", "M5", "M15", "H1", "H4", "D1")

    val currentPrice = prices[selectedSymbol] ?: 2384.50
    val candles = candlesMap[selectedSymbol] ?: emptyList()

    var lotSize by remember { mutableStateOf(0.02) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Symbol Selector Bar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(symbols) { sym ->
                val isSelected = sym == selectedSymbol
                val symPrice = prices[sym] ?: 0.0

                Surface(
                    onClick = { viewModel.selectSymbol(sym) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) ProBlue else DarkSurface,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (sym == "XAUUSD") "طلا (XAUUSD)" else sym,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else TextPrimary
                        )
                        Text(
                            text = String.format("%.2f", symPrice),
                            fontSize = 11.sp,
                            color = if (isSelected) Color.Black.copy(alpha = 0.8f) else TextSecondary
                        )
                    }
                }
            }
        }

        // Timeframe & Indicators Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(timeframes) { tf ->
                    val isSelected = tf == selectedTf
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) ElectricCyan.copy(alpha = 0.2f) else DarkSurface,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable { viewModel.selectTimeframe(tf) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tf,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) ElectricCyan else TextSecondary
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = showEma,
                    onClick = { viewModel.toggleEma() },
                    label = { Text("EMA 20", fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                        selectedLabelColor = ElectricCyan
                    )
                )

                FilterChip(
                    selected = showRsi,
                    onClick = { viewModel.toggleRsi() },
                    label = { Text("RSI(14)", fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurpleAI.copy(alpha = 0.2f),
                        selectedLabelColor = PurpleAI
                    )
                )
            }
        }

        // Main Candlestick Chart Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            CandlestickChart(
                candles = candles,
                symbol = selectedSymbol,
                currentPrice = currentPrice,
                openTrades = openTrades,
                showEma = showEma,
                showRsi = showRsi
            )
        }

        // Quick Order Execution Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "پنل ثبت معامله دستی $selectedSymbol",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    // Lot Selector Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { if (lotSize > 0.01) lotSize = String.format("%.2f", lotSize - 0.01).toDouble() },
                            modifier = Modifier
                                .size(28.dp)
                                .background(DarkSurfaceVariant, RoundedCornerShape(6.dp))
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = TextPrimary)
                        }

                        Text(
                            text = "${String.format("%.2f", lotSize)} لات",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )

                        IconButton(
                            onClick = { lotSize = String.format("%.2f", lotSize + 0.01).toDouble() },
                            modifier = Modifier
                                .size(28.dp)
                                .background(DarkSurfaceVariant, RoundedCornerShape(6.dp))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // BUY / SELL Instant Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.manualTrade("SELL", selectedSymbol, lotSize) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonBear),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "فروش (SELL)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = String.format("%.2f", currentPrice - 0.05),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.manualTrade("BUY", selectedSymbol, lotSize) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBull),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "خرید (BUY)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = String.format("%.2f", currentPrice + 0.05),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Live Depth of Market / Order Book simulation
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text(
                    text = "عمق بازار MT5 (Order Book)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "حجم پیشنهاد فروش (Asks)", fontSize = 11.sp, color = CrimsonBear)
                        Spacer(modifier = Modifier.height(4.dp))
                        repeat(3) { i ->
                            val askP = currentPrice + (3 - i) * 0.12
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = String.format("%.2f", askP), fontSize = 11.sp, color = CrimsonBear)
                                Text(text = "${(15..80).random()} lot", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "حجم پیشنهاد خرید (Bids)", fontSize = 11.sp, color = EmeraldBull)
                        Spacer(modifier = Modifier.height(4.dp))
                        repeat(3) { i ->
                            val bidP = currentPrice - (i + 1) * 0.12
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = String.format("%.2f", bidP), fontSize = 11.sp, color = EmeraldBull)
                                Text(text = "${(20..110).random()} lot", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
