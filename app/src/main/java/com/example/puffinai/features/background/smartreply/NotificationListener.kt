package com.example.puffinai.features.background.smartreply

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.puffinai.inference.InferenceEngine
import com.example.puffinai.inference.PromptBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.tier.TierResolver
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class NotificationListener : NotificationListenerService() {

    @Inject lateinit var engineProvider: InferenceEngineProvider
    @Inject lateinit var repository: NotificationLogRepository
    @Inject lateinit var tierResolver: TierResolver

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val relevantPackages = setOf(
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging"
    )

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("PuffinAI", "NotificationListener connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if(sbn.packageName !in relevantPackages) return

        val text = sbn.notification.extras
            .getCharSequence("android.text")
            ?.toString()
            ?: return

        if(text.isBlank()) return

        scope.launch {

            val urgency = classifyUrgency(text)
            repository.logClassification(
                packageName = sbn.packageName,
                text = text,
                urgency = urgency,
                timestamp = sbn.postTime
            )
        }
    }

    private suspend fun classifyUrgency(text: String): UrgencyLevel {

        val tier = tierResolver.currentTier()
        val engine = engineProvider.getEngine()
        val prompt = PromptBuilder.urgencyClassificationPrompt(text, tier)
        val raw = withTimeoutOrNull(15_000.milliseconds) {
            engine.generate(prompt).trim().lowercase()
        } ?: return UrgencyLevel.normal

        return when {
            raw.contains("urgent") -> UrgencyLevel.urgent
            raw.contains("normal") -> UrgencyLevel.normal
            raw.contains("low") -> UrgencyLevel.low
            else -> UrgencyLevel.normal
        }
    }
}

enum class UrgencyLevel {urgent, normal, low}