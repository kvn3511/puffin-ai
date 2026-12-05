package com.example.puffinai.inference

import android.content.Context
import com.example.puffinai.features.full.agent.loadAudioAsFloatPcm
import com.whispercpp.whisper.WhisperContext
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface SpeechToTextEngine {
    suspend fun transcribe(audioFilePath: String): String
}

@Singleton
class WhisperEngine @Inject constructor(
    @ApplicationContext private val context: Context
) : SpeechToTextEngine {

    private var whisperContext: WhisperContext? = null
    private val initMutex = Mutex()

    private suspend fun ensureLoaded() {
        if (whisperContext != null) return
        initMutex.withLock {
            if (whisperContext != null) return
            withContext(Dispatchers.IO) {
                val modelPath = ModelManager.downloadWhisperModelToFile(context)
                whisperContext = WhisperContext.createContextFromFile(modelPath)
            }
        }
    }

    override suspend fun transcribe(audioFilePath: String): String {
        ensureLoaded()
        val samples = loadAudioAsFloatPcm(audioFilePath)
        return whisperContext!!.transcribeData(samples, printTimestamp = false).trim()
    }

    suspend fun release() {
        whisperContext?.release()
        whisperContext = null
    }
}