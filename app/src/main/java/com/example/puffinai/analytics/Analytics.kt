package com.example.puffinai.analytics

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.puffinai.BuildConfig
import com.posthog.PostHog
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig

object Analytics {

    private var currentScreen: String? = null
    private var screenEnteredAt = 0L
    private var sessionStartedAt = 0L

    fun init(app: Application) {
        val apiKey = BuildConfig.POSTHOG_API_KEY
        if (apiKey.isBlank()) return

        PostHogAndroid.setup(
            app,
            PostHogAndroidConfig(apiKey = apiKey, host = "https://us.i.posthog.com").apply {
                captureScreenViews = false
                captureDeepLinks = false
            }
        )

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                val now = SystemClock.elapsedRealtime()
                sessionStartedAt = now
                screenEnteredAt = now
            }
            override fun onStop(owner: LifecycleOwner) {
                closeScreen()
                val ms = SystemClock.elapsedRealtime() - sessionStartedAt
                if (ms > 1_000 && BuildConfig.POSTHOG_API_KEY.isNotBlank()) {
                    PostHog.capture("session_ended", properties = mapOf("duration_ms" to ms))
                }
            }
        })
    }

    fun screenEntered(name: String) {
        closeScreen()
        currentScreen = name
        screenEnteredAt = SystemClock.elapsedRealtime()
    }

    private fun closeScreen() {
        val screen = currentScreen ?: return
        val ms = SystemClock.elapsedRealtime() - screenEnteredAt
        if (ms > 500 && BuildConfig.POSTHOG_API_KEY.isNotBlank()) {
            PostHog.capture("screen_time", properties = mapOf("screen" to screen, "duration_ms" to ms))
        }
    }

    fun setEnabled(enabled: Boolean) {
        if (BuildConfig.POSTHOG_API_KEY.isBlank()) return
        if (enabled) PostHog.optIn() else PostHog.optOut()
    }

    fun isEnabled(): Boolean = BuildConfig.POSTHOG_API_KEY.isNotBlank() && !PostHog.isOptOut()

}