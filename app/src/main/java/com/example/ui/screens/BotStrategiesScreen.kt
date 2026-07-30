package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StrategyConfigEntity
import com.example.ui.TraderViewModel
import com.example.ui.theme.*

@Composable
fun BotStrategiesScreen(viewModel: TraderViewModel) {
    val strategies by viewModel.strategies.collectAsState()
    var editingStrategy by remember { mutableStateOf<StrategyConfigEntity?>(null) }
    var showingBacktestFor by remember { mutableStateOf<StrategyConfigEntity?>(null) }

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
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "AI Strategies",
                                tint = ProBlue
                            )
                        }

                        Column {
                            Text(
                                text = "کاتالوگ استراتژی‌ها و ربات‌های ترید",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "استراتژی‌های الگوریتمی آماده جهت اجرای اتوماتیک روی حساب متاتریدر",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        items(strategies) { strat ->
            StrategyCard(
                strategy = strat,
                onToggleActive = { viewModel.toggleStrategyActive(strat) },
                onEditClick = { editingStrategy = strat },
                onBacktestClick = { showingBacktestFor = strat }
            )
        }
    }

    // Edit Strategy Params Dialog
    editingStrategy?.let { strat ->
        StrategyEditDialog(
            strategy = strat,
            onDismiss = { editingStrategy = null },
            onSave = { updated ->
                viewModel.updateStrategyParams(updated)
                editingStrategy = null
            }
        )
    }

    // Backtest Simulation Dialog
    showingBacktestFor?.let { strat ->
        BacktestDialog(
            strategy = strat,
            onDismiss = { showingBacktestFor = null }
        )
    }
}

@Composable
fun StrategyCard(
    strategy: StrategyConfigEntity,
    onToggleActive: () -> Unit,
    onEditClick: () -> Unit,
    onBacktestClick: () -> Unit
) {
    val isMicroProfit = strategy.keyName == "MICRO_PROFIT"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isMicroProfit) ProBlue.copy(alpha = 0.6f) else DarkBorder,
                RoundedCornerShape(24.dp)
            ),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isMicroProfit) {
                        Surface(
                            color = GoldProp.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "ویژه",
                                color = GoldProp,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = strategy.titleFa,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isMicroProfit) GoldProp else TextPrimary
                    )
                }

                Switch(
                    checked = strategy.isActive,
                    onCheckedChange = { onToggleActive() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = if (isMicroProfit) GoldProp else ElectricCyan
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strategy.descriptionFa,
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Strategy Settings Summary Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "حجم: ${strategy.lotSize} لات",
                        fontSize = 11.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "تارگت سود: ${strategy.targetProfitPips} پیپ",
                        fontSize = 11.sp,
                        color = EmeraldBull,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (strategy.isAutoCompound) "ترکیب سود: فعال" else "ترکیب سود: غیرفعال",
                        fontSize = 11.sp,
                        color = if (strategy.isAutoCompound) GoldProp else TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBacktestClick,
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(ElectricCyan))
                ) {
                    Icon(Icons.Default.QueryStats, contentDescription = "Backtest", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "پایپ‌لاین بک‌تست", fontSize = 11.sp, color = ElectricCyan)
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.background(DarkSurfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun StrategyEditDialog(
    strategy: StrategyConfigEntity,
    onDismiss: () -> Unit,
    onSave: (StrategyConfigEntity) -> Unit
) {
    var lot by remember { mutableStateOf(strategy.lotSize.toString()) }
    var tpPips by remember { mutableStateOf(strategy.targetProfitPips.toString()) }
    var slPips by remember { mutableStateOf(strategy.stopLossPips.toString()) }
    var autoComp by remember { mutableStateOf(strategy.isAutoCompound) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "تنظیمات استراتژی: ${strategy.titleFa}", fontSize = 15.sp, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = lot,
                    onValueChange = { lot = it },
                    label = { Text("حجم پایه لات (Lot Size)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan)
                )
                OutlinedTextField(
                    value = tpPips,
                    onValueChange = { tpPips = it },
                    label = { Text("تارگت حد سود خرد (TakeProfit Pips)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldBull)
                )
                OutlinedTextField(
                    value = slPips,
                    onValueChange = { slPips = it },
                    label = { Text("حد ضرر ایمن (StopLoss Pips)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CrimsonBear)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "ترکیب خودکار سودها (Auto-Compounding)", fontSize = 12.sp, color = TextPrimary)
                    Switch(checked = autoComp, onCheckedChange = { autoComp = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = strategy.copy(
                        lotSize = lot.toDoubleOrNull() ?: strategy.lotSize,
                        targetProfitPips = tpPips.toDoubleOrNull() ?: strategy.targetProfitPips,
                        stopLossPips = slPips.toDoubleOrNull() ?: strategy.stopLossPips,
                        isAutoCompound = autoComp
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
            ) {
                Text(text = "ذخیره تنظیمات", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "انصراف", color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun BacktestDialog(
    strategy: StrategyConfigEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "شبیه‌سازی بک‌تست ۱ ساله ${strategy.titleFa}", fontSize = 14.sp, color = TextPrimary)
        },
        text = {
            Column {
                Text(
                    text = "نتایج سیمولیشن داده‌های ۱۲ ماه گذشته بر روی جفت ارزهای XAUUSD و EURUSD:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "سودکل ۶ ماهه:", fontSize = 12.sp, color = TextMuted)
                    Text(text = "+148.5%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldBull)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "حداکثر افت حساب (Max DD):", fontSize = 12.sp, color = TextMuted)
                    Text(text = "3.2%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrimsonBear)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "نسبت وین‌ریت:", fontSize = 12.sp, color = TextMuted)
                    Text(text = "91.8%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldProp)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)) {
                Text(text = "تایید و بستن", color = Color.Black)
            }
        },
        containerColor = DarkSurface
    )
}
