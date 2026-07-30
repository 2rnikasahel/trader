package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LogEntity
import com.example.ui.TraderViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogsAnalyticsScreen(viewModel: TraderViewModel) {
    val logs by viewModel.recentLogs.collectAsState()
    val closedTrades by viewModel.closedTrades.collectAsState()

    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredLogs = remember(logs, selectedFilter) {
        if (selectedFilter == "ALL") logs
        else logs.filter { it.tag == selectedFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(ProBlue.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Analytics, contentDescription = "Analytics", tint = ProBlue)
                        }

                        Column {
                            Text(
                                text = "آمار عملکرد و سیستم لاگ‌گیری لحظه‌ای",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "گزارش شفاف تمامی دستورات ارسالی ربات به متاتریدر",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "کل معاملات بسته شده", fontSize = 11.sp, color = TextMuted)
                            Text(text = "${closedTrades.size} معامله", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Column {
                            Text(text = "مجموع سود خالص", fontSize = 11.sp, color = TextMuted)
                            val totalProf = closedTrades.sumOf { it.profitLoss }
                            Text(
                                text = "${if (totalProf >= 0) "+$" else "-$"}${String.format("%.2f", Math.abs(totalProf))}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalProf >= 0) EmeraldBull else CrimsonBear
                            )
                        }

                        Column {
                            Text(text = "میزان پینگ متاتریدر", fontSize = 11.sp, color = TextMuted)
                            Text(text = "14 ms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmeraldBull)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Terminal, contentDescription = "Logs", tint = ElectricCyan)
                    Text(
                        text = "لاگ‌های سیستم (System Logs)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${filteredLogs.size} لاگ ثبت شده",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(filteredLogs) { log ->
            LogCard(log = log)
        }
    }
}

@Composable
fun LogCard(log: LogEntity) {
    val levelColor = when (log.level) {
        "SUCCESS" -> EmeraldBull
        "WARN" -> GoldProp
        "ERROR" -> CrimsonBear
        else -> ElectricCyan
    }

    val timeStr = remember(log.timestamp) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(levelColor, CircleShape)
            )

            Text(
                text = "[$timeStr]",
                fontSize = 11.sp,
                color = TextMuted,
                fontWeight = FontWeight.Medium
            )

            Surface(
                color = levelColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = log.tag,
                    fontSize = 10.sp,
                    color = levelColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Text(
                text = log.message,
                fontSize = 12.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
