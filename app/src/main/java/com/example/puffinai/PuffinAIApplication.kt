package com.example.puffinai

import android.app.Application
import android.util.Log
import com.example.puffinai.analytics.Analytics
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.tier.TierResolver
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltAndroidApp
class PuffinAIApplication : Application() {

    @Inject lateinit var engineProvider: InferenceEngineProvider
    @Inject lateinit var tierResolver: TierResolver

    override fun onCreate() {
        super.onCreate()

        Analytics.init(this)

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
                if (tierResolver.hasResolvedTier()) {
                    engineProvider.getEngine().ensureLoaded()
                }
            } catch (e: Exception) {
                Log.w("PuffinAI", "Model warm-up failed", e)
            }
        }
    }
}