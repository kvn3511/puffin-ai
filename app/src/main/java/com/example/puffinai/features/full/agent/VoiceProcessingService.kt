package com.example.puffinai.features.full.agent

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.PromptBuilder
import com.example.puffinai.inference.WhisperEngine
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.puffinai.R
import kotlinx.coroutines.cancel

@AndroidEntryPoint
class VoiceProcessingService : Service() {

    @Inject
    lateinit var whisperEngine: WhisperEngine
    @Inject lateinit var engineProvider: InferenceEngineProvider

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val audioPath = intent?.getStringExtra(EXTRA_AUDIO_PATH)
        if (audioPath == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        createChannelIfNeeded()
        startForeground(NOTIFICATION_ID, buildNotification())

        scope.launch {
            try {
                val transcript = whisperEngine.transcribe(audioPath)
                val engine = engineProvider.getEngine()
                val bullets = engine.generate(PromptBuilder.bulletPointPrompt(transcript))
                VoiceNoteResultBus.emit(VoiceNoteResult.Success(bullets))
            } catch (e: Exception) {
                VoiceNoteResultBus.emit(
                    VoiceNoteResult.Failure(
                        e.message ?: "Something went wrong"
                    )
                )
            } finally {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }


    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Processing your voice note")
            .setContentText("Puffin is transcribing and summarizing…")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Voice Note Processing", NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_AUDIO_PATH = "audio_path"
        private const val NOTIFICATION_ID = 42
        private const val CHANNEL_ID = "voice_processing"
    }
}