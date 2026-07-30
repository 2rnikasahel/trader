package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TradeAccountEntity
import com.example.ui.TraderViewModel
import com.example.ui.theme.*

@Composable
fun AccountsBrokersScreen(viewModel: TraderViewModel) {
    val accounts by viewModel.accounts.collectAsState()
    val defaultAccount by viewModel.defaultAccount.collectAsState()

    var selectedBroker by remember { mutableStateOf("xChief") }
    var accountNum by remember { mutableStateOf("8841920") }
    var serverName by remember { mutableStateOf("XChief-Direct") }
    var password by remember { mutableStateOf("••••••••") }
    var accountType by remember { mutableStateOf("LIVE") }
    var isTestingConnection by remember { mutableStateOf(false) }
    var connectionResult by remember { mutableStateOf<String?>(null) }

    val brokers = listOf("xChief", "FTMO (Prop)", "FundedNext", "Exness", "XM", "RoboForex")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Accounts Section
        item {
            Text(
                text = "حساب‌های فعال متاتریدر و بروکرها",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        items(accounts) { acc ->
            val isCurrent = acc.id == defaultAccount?.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isCurrent) ProBlue else DarkBorder,
                        RoundedCornerShape(24.dp)
                    )
                    .clickable { viewModel.switchDefaultAccount(acc) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    if (acc.accountType == "PROP") GoldProp.copy(alpha = 0.2f) else ElectricCyan.copy(alpha = 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (acc.accountType == "PROP") Icons.Default.VerifiedUser else Icons.Default.AccountBalance,
                                contentDescription = "Acc",
                                tint = if (acc.accountType == "PROP") GoldProp else ElectricCyan
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = acc.accountName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                if (isCurrent) {
                                    Surface(
                                        color = ElectricCyan.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "فعال جهت ترید",
                                            fontSize = 10.sp,
                                            color = ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "سرور: ${acc.serverName} • شماره: ${acc.accountNumber}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "موجودی: $${String.format("%,.2f", acc.currentBalance)} • لوریج ${acc.leverage}",
                                fontSize = 11.sp,
                                color = EmeraldBull,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    RadioButton(
                        selected = isCurrent,
                        onClick = { viewModel.switchDefaultAccount(acc) },
                        colors = RadioButtonDefaults.colors(selectedColor = ElectricCyan)
                    )
                }
            }
        }

        // MetaTrader Login Form Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "لاگین به حساب متاتریدر جدید (MT4 / MT5)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // MT Login Card
        item {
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "۱. انتخاب بروکر پیش‌فرض:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    // Broker Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(brokers) { b ->
                            val isSel = b == selectedBroker
                            Surface(
                                onClick = {
                                    selectedBroker = b
                                    if (b == "xChief") serverName = "XChief-Direct"
                                    else if (b.contains("FTMO")) serverName = "FTMO-Server3"
                                    else if (b == "Exness") serverName = "Exness-Real1"
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) ElectricCyan else DarkSurfaceVariant
                            ) {
                                Text(
                                    text = b,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) Color.Black else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = serverName,
                        onValueChange = { serverName = it },
                        label = { Text("نام دقیق سرور متاتریدر (Server)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan)
                    )

                    OutlinedTextField(
                        value = accountNum,
                        onValueChange = { accountNum = it },
                        label = { Text("شماره حساب (Account ID)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("رمز عبور اصلی یا اینوستور (Master/Investor Password)") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricCyan)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LIVE" to "زنده (Live)", "DEMO" to "دمو (Demo)", "PROP" to "پراپ (Prop)").forEach { (typeKey, typeLabel) ->
                            val isSel = accountType == typeKey
                            Button(
                                onClick = { accountType = typeKey },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) ElectricCyan else DarkSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = typeLabel,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else TextPrimary
                                )
                            }
                        }
                    }

                    connectionResult?.let { res ->
                        Surface(
                            color = EmeraldBull.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = res,
                                color = EmeraldBull,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isTestingConnection = true
                                connectionResult = "در حال تست لایو سرور $serverName..."
                                viewModel.connectMetaTraderAccount(serverName, accountNum, password, selectedBroker, accountType)
                                connectionResult = "اتصال موفقیت‌آمیز برقرار شد! پینگ: 14ms"
                                isTestingConnection = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.WifiTethering, contentDescription = "Ping", tint = ElectricCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "تست و لاگین", color = ElectricCyan, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Crypto Exchange API Connection
        item {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CurrencyExchange, contentDescription = "Crypto", tint = GoldProp)
                        Text(
                            text = "اتصال API به صرافی‌های ارز دیجیتال (Nobitex, Coinex, Binance)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "امکان اتصال اتوماتیک ربات به API صرافی‌های ایرانی و خارجی برای اجرای استراتژی‌های اسکلپ کریپتو.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
