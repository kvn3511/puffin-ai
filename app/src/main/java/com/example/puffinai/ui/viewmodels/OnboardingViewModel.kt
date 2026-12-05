package com.example.puffinai.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.puffinai.inference.ExecuTorchInferenceEngine
import com.example.puffinai.inference.MediaPipeInferenceEngine
import com.example.puffinai.tier.DeviceCapabilityChecker
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.tier.TierResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val tierResolver: TierResolver,
    private val mediaPipeEngine: MediaPipeInferenceEngine,
    private val executorchEngine: ExecuTorchInferenceEngine,
    private val capabilityChecker: DeviceCapabilityChecker
) : ViewModel() {

    suspend fun runQuickCheck(): Boolean {
        Log.d("PuffinAI", "Device RAM: ${tierResolver.getDeviceRamGBForDebug()} GB")
        return tierResolver.passesQuickCheck()
    }

    suspend fun runFullBenchmark(onProgress: ((Float) -> Unit)? = null): Boolean {
        val tier = tierResolver.resolveTierForFirstLaunch(mediaPipeEngine, onProgress)
        return tier == DeviceTier.TIER_1
    }

    suspend fun hasCompletedOnboarding(): Boolean {
        val result = tierResolver.hasResolvedTier()
        Log.d("PuffinAI", "hasCompletedOnboarding = $result")
        return result
    }

    suspend fun saveOnboardingStep(step: String) {
        tierResolver.saveOnboardingStep(step)
    }

    suspend fun getSavedOnboardingStep(): String? {
        return tierResolver.getSavedOnboardingStep()
    }

    suspend fun clearOnboardingStep() {
        tierResolver.clearOnboardingStep()
    }

    suspend fun skipBenchmark(onProgress: ((Float) -> Unit)? = null) {
        tierResolver.userChoseSkip()
        executorchEngine.ensureLoaded(onProgress)
    }
}