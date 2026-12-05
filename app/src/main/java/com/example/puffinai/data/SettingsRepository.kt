package com.example.puffinai.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val retentionDaysKey = intPreferencesKey("notification_retention_days")

    val retentionDays: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[retentionDaysKey] ?: 7 // Default to 7 days
    }

    suspend fun updateRetentionDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[retentionDaysKey] = days
        }
    }
}
