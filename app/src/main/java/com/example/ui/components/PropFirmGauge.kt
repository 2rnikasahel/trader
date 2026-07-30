package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TradeAccountEntity
import com.example.ui.theme.*

@Composable
fun PropFirmGauge(
    account: TradeAccountEntity,
    todayLossPercent: Double = 1.2, // Current daily drawdown %
    totalLossPercent: Double = 2.4, // Current max overall drawdown %
    modifier: Modifier = Modifier
) {
    val isProp = account.accountType == "PROP"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isProp) GoldProp.copy(alpha = 0.5f) else DarkBorder,
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isProp) GoldProp.copy(alpha = 0.2f) else ElectricCyan.copy(alpha = 0.2f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isProp) Icons.Default.VerifiedUser else Icons.Default.Shield,
                            contentDescription = "Shield",
                            tint = if (isProp) GoldProp else ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isProp) "محافظت هوشمند حساب پراپ (Prop Guard)" else "سیستم مدیریت ریسک و دراوداون",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "سرور: ${account.serverName} • حساب #${account.accountNumber}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    color = if (todayLossPercent < account.propMaxDailyLossPercent * 0.7) EmeraldBull.copy(alpha = 0.2f) else CrimsonBear.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (todayLossPercent < account.propMaxDailyLossPercent * 0.7) "وضعیت: ایمن" else "هشدار ریسک",
                        color = if (todayLossPercent < account.propMaxDailyLossPercent * 0.7) EmeraldBull else CrimsonBear,
                        fontSize = 11.sp,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Drawdown Meter
            val dailyProgress = (todayLossPercent / account.propMaxDailyLossPercent).coerceIn(0.0, 1.0).toFloat()
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "افت روزانه (Daily Loss): ${String.format("%.2f", todayLossPercent)}%",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "حد مجاز: ${account.propMaxDailyLossPercent}%",
                        fontSize = 12.sp,
                        color = CrimsonBear
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { dailyProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (dailyProgress > 0.7f) CrimsonBear else ElectricCyan,
                    trackColor = DarkSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Total Drawdown Meter
            val totalProgress = (totalLossPercent / account.propMaxTotalLossPercent).coerceIn(0.0, 1.0).toFloat()
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "کل دراوداون (Max Total Loss): ${String.format("%.2f", totalLossPercent)}%",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "حد مجاز: ${account.propMaxTotalLossPercent}%",
                        fontSize = 12.sp,
                        color = CrimsonBear
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { totalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (totalProgress > 0.7f) CrimsonBear else NeonBlue,
                    trackColor = DarkSurfaceVariant
                )
            }

            if (isProp) {
                Spacer(modifier = Modifier.height(12.dp))

                // Prop Profit Target Meter
                val profitGained = ((account.equity - account.initialBalance) / account.initialBalance * 100.0).coerceAtLeast(0.0)
                val targetProgress = (profitGained / account.propProfitTargetPercent).coerceIn(0.0, 1.0).toFloat()

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "پیشرفت تارگت پراپ: ${String.format("%.2f", profitGained)}%",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "تارگت قبولی: ${account.propProfitTargetPercent}%",
                            fontSize = 12.sp,
                            color = GoldProp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { targetProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = GoldProp,
                        trackColor = DarkSurfaceVariant
                    )
                }
            }
        }
    }
}
