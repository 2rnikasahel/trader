package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trade_accounts")
data class TradeAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountName: String,
    val accountNumber: String,
    val serverName: String, // e.g., "XChief-Direct", "FTMO-Server2", "Exness-Real1"
    val brokerName: String, // e.g., "xChief", "FTMO (Prop)", "FundedNext", "Exness"
    val accountType: String, // "LIVE", "DEMO", "PROP"
    val initialBalance: Double,
    val currentBalance: Double,
    val equity: Double,
    val leverage: String = "1:500",
    val isConnected: Boolean = true,
    val isDefault: Boolean = false,
    val propMaxDailyLossPercent: Double = 5.0, // Prop Firm rules
    val propMaxTotalLossPercent: Double = 10.0,
    val propProfitTargetPercent: Double = 8.0,
    val investorPassword: String = "",
    val masterPassword: String = ""
)
