package com.example.puffinai.features.background.smartreply

import com.example.puffinai.data.local.AutomationLogEntity
import com.example.puffinai.data.local.PuffinDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NotificationLogRepository @Inject constructor(
    private val dao: PuffinDao
) {
    suspend fun logClassification(
        packageName: String,
        text: String,
        urgency: UrgencyLevel,
        timestamp: Long
    ) {
        dao.insert(
            AutomationLogEntity(
                featureType ="urgency_classification",
                packageName = packageName,
                textSnippet = text.take(120),
                resultLabel = urgency.name,
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteLog(log: AutomationLogEntity) {
        dao.delete(log)
    }

    suspend fun clearAllLogs() {
        dao.deleteAllLogs()
    }

    suspend fun cleanupOldLogs(retentionDays: Int) {
        val threshold = System.currentTimeMillis() - (retentionDays.toLong() * 24 * 60 * 60 * 1000)
        dao.deleteLogsOlderThan(threshold)
    }

    fun getRecentLogs(): Flow<List<AutomationLogEntity>> = dao.getRecentLogs()

}