package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bot_logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String, // "MICRO_PROFIT", "MT_SERVER", "PROP_GUARD", "ORDER_EXEC"
    val level: String, // "INFO", "SUCCESS", "WARN", "ERROR"
    val message: String
)
