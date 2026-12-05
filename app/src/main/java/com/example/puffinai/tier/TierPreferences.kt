package com.example.puffinai.tier

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tierDataStore by preferencesDataStore(name = "tier_prefs")

@Singleton
class TierPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val TIER_KEY = stringPreferencesKey("device_tier")
    private val BENCHMARK_DONE_KEY = booleanPreferencesKey("benchmark_completed")
    private val ACTIVITY_EXPLAINER_SEEN_KEY = booleanPreferencesKey("activity_explainer_seen")
    private val ONBOARDING_STEP_KEY = stringPreferencesKey("onboarding_step")

    val tierFlow: kotlinx.coroutines.flow.Flow<DeviceTier> = context.tierDataStore.data.map { prefs ->
        prefs[TIER_KEY]?.let { DeviceTier.valueOf(it) } ?: DeviceTier.TIER_0
    }

    suspend fun getTier(): DeviceTier? {
        val prefs = context.tierDataStore.data.first()
        return prefs[TIER_KEY]?.let { DeviceTier.valueOf(it) }
    }

    suspend fun saveTier(tier: DeviceTier) {
        context.tierDataStore.edit {
            it[TIER_KEY] = tier.name
            it[BENCHMARK_DONE_KEY] = true
            it.remove(ONBOARDING_STEP_KEY)
        }
        Log.d("PuffinAI", "saveTier completed, tier=$tier")
    }

    suspend fun saveOnboardingStep(step: String) {
        context.tierDataStore.edit { it[ONBOARDING_STEP_KEY] = step }
    }

    suspend fun getOnboardingStep(): String? {
        val prefs = context.tierDataStore.data.first()
        return prefs[ONBOARDING_STEP_KEY]
    }

    suspend fun clearOnboardingStep() {
        context.tierDataStore.edit { it.remove(ONBOARDING_STEP_KEY) }
    }

    suspend fun hasBenchmarked(): Boolean {
        return context.tierDataStore.data.map { it[BENCHMARK_DONE_KEY] ?: false }.first()
    }

    suspend fun hasSeenActivityExplainer(): Boolean {
        return context.tierDataStore.data.map { it[ACTIVITY_EXPLAINER_SEEN_KEY] ?: false }.first()
    }

    suspend fun markActivityExplainerSeen() {
        context.tierDataStore.edit { it[ACTIVITY_EXPLAINER_SEEN_KEY] = true }
    }
}