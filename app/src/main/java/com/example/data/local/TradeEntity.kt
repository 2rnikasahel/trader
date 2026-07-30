package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trades")
data class TradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketNumber: Long,
    val symbol: String, // e.g. "XAUUSD", "EURUSD", "GBPUSD", "BTCUSD"
    val orderType: String, // "BUY", "SELL"
    val lotSize: Double,
    val openPrice: Double,
    val closePrice: Double = 0.0,
    val takeProfit: Double = 0.0,
    val stopLoss: Double = 0.0,
    val profitLoss: Double = 0.0, // In USD
    val strategyName: String,
    val status: String = "OPEN", // "OPEN", "CLOSED_TP", "CLOSED_SL", "CLOSED_MANUAL"
    val openTime: Long = System.currentTimeMillis(),
    val closeTime: Long = 0
)
