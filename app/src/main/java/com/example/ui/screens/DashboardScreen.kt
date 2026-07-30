package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TradeEntity
import com.example.ui.TraderViewModel
import com.example.ui.components.PropFirmGauge
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: TraderViewModel,
    onNavigateToChart: () -> Unit,
    onNavigateToStrategies: () -> Unit
) {
    val account by viewModel.defaultAccount.collectAsState()
    val isBotActive by viewModel.isBotActive.collectAsState()
    val openTrades by viewModel.openTrades.collectAsState()
    val todayMicroProfit by viewModel.todayMicroProfitGained.collectAsState()
    val totalTradesToday by viewModel.totalTradesExecutedToday.collectAsState()
    val prices by viewModel.currentPrices.collectAsState()

    val currentAcc = account

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Master Bot Status Banner
        item {
            val pulseAlpha by rememberInfiniteTransition().animateFloat(
                initialValue = 0.4f,
                targetValue = 0.9f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isBotActive) ProBlue.copy(alpha = 0.6f) else DarkBorder,
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (isBotActive) ProBlue.copy(alpha = if (isBotActive) pulseAlpha * 0.35f else 0.15f) else DarkSurfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBotActive) Icons.Default.SmartToy else Icons.Default.PauseCircle,
                                contentDescription = "Bot Status",
                                tint = if (isBotActive) ProBlue else TextMuted,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isBotActive) "ربات خودکار فعال است" else "ربات متوقف شد",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(if (isBotActive) EmeraldBull else CrimsonBear, CircleShape)
                                )
                            }
                            Text(
                                text = if (isBotActive) "در حال اسکن بازار و صید سودهای خرد..." else "جهت شروع الگوریتم‌های خودکار دکمه را بزنید",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = isBotActive,
                        onCheckedChange = { viewModel.toggleBotActive() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ProBlue,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = DarkSurfaceVariant
                        )
                    )
                }
            }
        }

        // Quick Stats Row (Sleek Interface Header Component)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Equity Stat Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, DarkBorder, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "EQUITY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format("%,.2f", currentAcc?.equity ?: 50245.80)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }

                // Drawdown Stat Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, DarkBorder, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "DRAWDOWN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "-1.24%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonBear
                        )
                    }
                }

                // Growth Strategy Stat Card (Border Highlight)
                Card(
                    modifier = Modifier
                        .weight(1.1f)
                        .border(1.dp, ProBlue.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(26.dp)
                                .background(ProBlue, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "GROWTH STRATEGY",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isBotActive) "Active ⚡" else "Paused",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isBotActive) ProBlue else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Balance & Account Card
        item {
            val bal = currentAcc?.currentBalance ?: 10000.0
            val eq = currentAcc?.equity ?: 10000.0
            val profitFloating = eq - bal

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                DarkSurface,
                                Color(0xFF0F172A)
                            )
                        )
                    )
                    .border(1.dp, ElectricCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentAcc?.accountName ?: "حساب زنده xChief",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "بروکر: ${currentAcc?.brokerName ?: "xChief"} (${currentAcc?.accountType ?: "LIVE"})",
                                fontSize = 12.sp,
                                color = GoldProp
                            )
                        }

                        Surface(
                            color = ElectricCyan.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Wifi,
                                    contentDescription = "Online",
                                    tint = EmeraldBull,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "متصل • 14ms",
                                    fontSize = 11.sp,
                                    color = EmeraldBull
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "موجودی حساب (Balance)",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "$${String.format("%,.2f", bal)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = DarkBorder)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "ارزش ویژه (Equity)", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = "$${String.format("%,.2f", eq)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }

                        Column {
                            Text(text = "سود/زیان شناور (PnL)", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = "${if (profitFloating >= 0) "+$" else "-$"}${String.format("%.2f", Math.abs(profitFloating))}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profitFloating >= 0) EmeraldBull else CrimsonBear
                            )
                        }

                        Column {
                            Text(text = "نرخ موفقیت (Win Rate)", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = "92.4%",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldBull
                            )
                        }
                    }
                }
            }
        }

        // Prop Firm Guard Gauge (If Prop Account active)
        currentAcc?.let { acc ->
            item {
                PropFirmGauge(account = acc)
            }
        }

        // Micro-Profit Special Strategy Spotlight Card (Sleek Interface Controller)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ProBlue.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "استراتژی رشد خرد (Micro-Growth)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "افزایش تدریجی حساب با سودهای کوچک و مداوم",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        IconButton(
                            onClick = onNavigateToStrategies,
                            modifier = Modifier
                                .size(38.dp)
                                .background(ProBlue.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Config",
                                tint = ProBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = DarkBorder.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Target per trade
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(DarkSurfaceVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🎯", fontSize = 14.sp)
                            }
                            Column {
                                Text(text = "Target", fontSize = 10.sp, color = TextMuted)
                                Text(text = "+0.25% / Trade", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ProBlue)
                            }
                        }

                        // Max Risk per trade
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(DarkSurfaceVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🛡️", fontSize = 14.sp)
                            }
                            Column {
                                Text(text = "Max Risk", fontSize = 10.sp, color = TextMuted)
                                Text(text = "0.10%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.closeAllPositions() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonBear.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(CrimsonBear, CrimsonBear)))
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Close All",
                        tint = CrimsonBear,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "بستن همه معاملات", color = CrimsonBear, fontSize = 12.sp)
                }

                Button(
                    onClick = onNavigateToChart,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = "Chart",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "مشاهده چارت MT", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Active Open Positions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "معاملات فعال خودکار (${openTrades.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                if (openTrades.isNotEmpty()) {
                    Text(
                        text = "به‌روزرسانی زنده",
                        fontSize = 11.sp,
                        color = EmeraldBull
                    )
                }
            }
        }

        // Open Positions List
        if (openTrades.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "No trades",
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "هیچ معامله باز فعالی وجود ندارد.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(openTrades) { trade ->
                OpenTradeCard(
                    trade = trade,
                    currentPrice = prices[trade.symbol] ?: trade.openPrice,
                    onCloseClick = {
                        val p = prices[trade.symbol] ?: trade.openPrice
                        viewModel.manualTrade("CLOSE", trade.symbol, trade.lotSize)
                    }
                )
            }
        }
    }
}

@Composable
fun OpenTradeCard(
    trade: TradeEntity,
    currentPrice: Double,
    onCloseClick: () -> Unit
) {
    val isBuy = trade.orderType == "BUY"
    val diff = if (isBuy) currentPrice - trade.openPrice else trade.openPrice - currentPrice
    val pnl = if (trade.symbol == "XAUUSD") diff * trade.lotSize * 100.0 else diff * trade.lotSize * 100000.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (isBuy) EmeraldBull.copy(alpha = 0.2f) else CrimsonBear.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = trade.orderType,
                        color = if (isBuy) EmeraldBull else CrimsonBear,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column {
                    Text(
                        text = "${trade.symbol} • ${trade.lotSize} لات",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ورود: ${String.format("%.2f", trade.openPrice)} ← زنده: ${String.format("%.2f", currentPrice)}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "استراتژی: ${trade.strategyName}",
                        fontSize = 10.sp,
                        color = GoldProp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (pnl >= 0) "+$" else "-$"}${String.format("%.2f", Math.abs(pnl))}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (pnl >= 0) EmeraldBull else CrimsonBear
                )

                Spacer(modifier = Modifier.height(4.dp))

                IconButton(
                    onClick = onCloseClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = CrimsonBear
                    )
                }
            }
        }
    }
}
