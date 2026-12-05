package com.example.puffinai.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuffinDao {

    @Insert
    suspend fun insert(entry: AutomationLogEntity)

    @Delete
    suspend fun delete(entry: AutomationLogEntity)

    @Query("SELECT * FROM automation_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<AutomationLogEntity>>

    @Query("SELECT * FROM automation_logs WHERE featureType = :type ORDER BY timestamp DESC")
    fun getLogsByType(type: String): Flow<List<AutomationLogEntity>>

    @Query("DELETE FROM automation_logs WHERE timestamp < :threshold")
    suspend fun deleteLogsOlderThan(threshold: Long)

    @Query("DELETE FROM automation_logs")
    suspend fun deleteAllLogs()
}
