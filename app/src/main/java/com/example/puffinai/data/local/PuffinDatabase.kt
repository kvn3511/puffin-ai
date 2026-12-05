package com.example.puffinai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AutomationLogEntity::class], version = 1)
abstract class PuffinDatabase : RoomDatabase() {
    abstract fun automationLogDao(): PuffinDao
}