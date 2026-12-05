package com.example.puffinai.tier

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import com.example.puffinai.inference.InferenceEngine
import com.example.puffinai.inference.MediaPipeInferenceEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceCapabilityChecker @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val MIN_RAM_GB_FOR_TIER1_ATTEMPT = 3f
        private const val TIER1_LATENCY_THRESHOLD_MS = 5000L
    }

    fun getDeviceRamGB(): Float {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return memInfo.totalMem / (1024f * 1024f * 1024f)
    }

    fun getCoreCount(): Int = Runtime.getRuntime().availableProcessors()

    fun supports64Bit(): Boolean = Build.SUPPORTED_64_BIT_ABIS.isNotEmpty()

    fun passesStaticPreFilter(): Boolean {
        return getDeviceRamGB() >= MIN_RAM_GB_FOR_TIER1_ATTEMPT && supports64Bit()
    }

    suspend fun benchmarkTier1(
        engine: MediaPipeInferenceEngine, onProgress: ((Float) -> Unit)? = null
    ): BenchmarkResult {

        engine.ensureLoaded(onProgress)

        try {
            engine.generate("Reply with only the word OK.")
        } catch (e: Exception) {
            Log.w("PuffinAI", "Benchmark warm-up failed", e)
        }

        val start = SystemClock.elapsedRealtime()
        val response = try {
            engine.generate("Reply with only the word OK.")
        } catch (e: Exception) {
            Log.e("PuffinAI", "Benchmark generation failed", e)
            return BenchmarkResult(success = false, elapsedMs = -1, tier = DeviceTier.TIER_0)
        }
        val elapsed = SystemClock.elapsedRealtime() - start
        val tier =
            if (elapsed < TIER1_LATENCY_THRESHOLD_MS && response.isNotBlank()) DeviceTier.TIER_1 else DeviceTier.TIER_0
        Log.d(
            "PuffinAI",
            "Benchmark: elapsed=${elapsed}ms tier=$tier response='${response.take(40)}'"
        )
        return BenchmarkResult(true, elapsed, tier)
    }
}

data class BenchmarkResult(
    val success: Boolean,
    val elapsedMs: Long,
    val tier: DeviceTier
)