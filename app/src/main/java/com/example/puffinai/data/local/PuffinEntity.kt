package com.example.puffinai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "automation_logs")
data class AutomationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val featureType: String,
    val packageName: String?,
    val textSnippet: String,
    val resultLabel: String,
    val timestamp: Long
)