package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TradeDao {
    // Accounts
    @Query("SELECT * FROM trade_accounts ORDER BY id ASC")
    fun getAllAccounts(): Flow<List<TradeAccountEntity>>

    @Query("SELECT * FROM trade_accounts WHERE isDefault = 1 LIMIT 1")
    fun getDefaultAccount(): Flow<TradeAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: TradeAccountEntity): Long

    @Update
    suspend fun updateAccount(account: TradeAccountEntity)

    @Query("UPDATE trade_accounts SET isDefault = 0")
    suspend fun clearDefaultAccounts()

    // Strategies
    @Query("SELECT * FROM strategy_configs ORDER BY id ASC")
    fun getAllStrategies(): Flow<List<StrategyConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStrategies(strategies: List<StrategyConfigEntity>)

    @Update
    suspend fun updateStrategy(strategy: StrategyConfigEntity)

    // Trades
    @Query("SELECT * FROM trades ORDER BY openTime DESC")
    fun getAllTrades(): Flow<List<TradeEntity>>

    @Query("SELECT * FROM trades WHERE status = 'OPEN' ORDER BY openTime DESC")
    fun getOpenTrades(): Flow<List<TradeEntity>>

    @Query("SELECT * FROM trades WHERE status != 'OPEN' ORDER BY closeTime DESC")
    fun getClosedTrades(): Flow<List<TradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: TradeEntity): Long

    @Update
    suspend fun updateTrade(trade: TradeEntity)

    @Query("DELETE FROM trades")
    suspend fun deleteAllTrades()

    // Logs
    @Query("SELECT * FROM bot_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<LogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntity)

    @Query("DELETE FROM bot_logs")
    suspend fun clearLogs()
}
