package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "strategy_configs")
data class StrategyConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keyName: String, // "MICRO_PROFIT", "SMC_SCALPER", "GRID_BOT", "MARTINGALE", "BREAKOUT", "AI_SENTIMENT"
    val titleFa: String, // e.g. "استراتژی رشد سود خرد (Micro-Profit Accumulator)"
    val descriptionFa: String,
    val isActive: Boolean = false,
    val lotSize: Double = 0.01,
    val targetProfitPips: Double = 5.0, // Scalp TP pips (for Micro Profit)
    val stopLossPips: Double = 15.0,
    val maxDailyTrades: Int = 50,
    val isAutoCompound: Boolean = true, // Re-invest micro profits to grow balance
    val maxConcurrentPositions: Int = 3,
    val trailingStopPips: Double = 3.0,
    val minWinProbability: Double = 85.0 // % filter
)
