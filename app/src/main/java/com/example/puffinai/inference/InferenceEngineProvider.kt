package com.example.puffinai.inference

import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.tier.TierResolver
import javax.inject.Inject

class InferenceEngineProvider @Inject constructor(
    private val tierResolver: TierResolver,
    private val executorchEngine: ExecuTorchInferenceEngine,
    private val mediaPipeEngine: MediaPipeInferenceEngine
) {
    suspend fun getEngine(): InferenceEngine {
        return when (tierResolver.currentTier()) {
            DeviceTier.TIER_0 -> executorchEngine
            DeviceTier.TIER_1 -> mediaPipeEngine
        }
    }
}