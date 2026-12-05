package com.example.puffinai.tier

import android.content.Context
import com.example.puffinai.inference.MediaPipeInferenceEngine
import com.example.puffinai.inference.ModelManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TierResolver @Inject constructor(
    private val capabilityChecker: DeviceCapabilityChecker,
    private val preferences: TierPreferences,
    @ApplicationContext private val context: Context
) {
    companion object {
        private val FORCE_TEST_TIER: DeviceTier? = null
    }

    val currentTierFlow: Flow<DeviceTier> = preferences.tierFlow.map { savedTier ->
        FORCE_TEST_TIER ?: savedTier
    }

    suspend fun resolveTierForFirstLaunch(
        mediaPipeEngine: MediaPipeInferenceEngine,
        onProgress: ((Float) -> Unit)? = null
    ): DeviceTier {
        if (!capabilityChecker.passesStaticPreFilter()) {
            preferences.saveTier(DeviceTier.TIER_0)
            return FORCE_TEST_TIER ?: DeviceTier.TIER_0
        }

        val result = capabilityChecker.benchmarkTier1(mediaPipeEngine, onProgress)
        val resolvedTier = result.tier

        if (resolvedTier == DeviceTier.TIER_0 && FORCE_TEST_TIER != DeviceTier.TIER_1) {
            ModelManager.deleteGemmaModel(context)
        }

        preferences.saveTier(resolvedTier)
        return FORCE_TEST_TIER ?: resolvedTier
    }

    suspend fun currentTier(): DeviceTier {
        return FORCE_TEST_TIER ?: preferences.getTier() ?: DeviceTier.TIER_0
    }

    suspend fun hasResolvedTier(): Boolean = preferences.hasBenchmarked()

    suspend fun passesQuickCheck(): Boolean = capabilityChecker.passesStaticPreFilter()

    fun getDeviceRamGBForDebug(): Float = capabilityChecker.getDeviceRamGB()

    suspend fun userChoseSkip() {
        preferences.saveTier(DeviceTier.TIER_0)
    }

    suspend fun saveOnboardingStep(step: String) {
        preferences.saveOnboardingStep(step)
    }

    suspend fun getSavedOnboardingStep(): String? {
        return preferences.getOnboardingStep()
    }

    suspend fun clearOnboardingStep() {
        preferences.clearOnboardingStep()
    }
}