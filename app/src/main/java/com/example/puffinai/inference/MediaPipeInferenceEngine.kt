package com.example.puffinai.inference

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class MediaPipeInferenceEngine @Inject constructor(
    @ApplicationContext private val context: Context
) : InferenceEngine {

    private var llm: LlmInference? = null
    private val initializationMutex = Mutex()
    private var activeJob: Job? = null

    override suspend fun ensureLoaded(onProgress: ((Float) -> Unit)?) {
        if (llm != null) return
        initializationMutex.withLock {
            if (llm != null) return
            withContext(Dispatchers.IO) {
                val modelPath = ModelManager.downloadGemmaModelToFile(context, onProgress)
                System.gc()
                try {
                    val options = LlmInference.LlmInferenceOptions.builder()
                        .setModelPath(modelPath)
                        .setPreferredBackend(LlmInference.Backend.CPU)
                        .setMaxTokens(512)
                        .build()
                    llm = LlmInference.createFromOptions(context, options)
                } catch (e: Throwable) {
                    Log.e("PuffinAI", "Failed to initialize MediaPipe LlmInference engine", e)
                    llm = null
                    throw e
                }
            }
        }
    }

    override suspend fun generate(prompt: String): String {
        ensureLoaded()
        return withContext(Dispatchers.IO) { llm!!.generateResponse(prompt) }
    }

    override suspend fun generateStreaming(prompt: String, onPartial: (String) -> Unit): String {
        ensureLoaded()
        return coroutineScope {
            val deferred = async(Dispatchers.IO) {
                suspendCancellableCoroutine { continuation ->
                    val fullResponse = StringBuilder()
                    llm!!.generateResponseAsync(prompt) { partialResult, done ->
                        if (!continuation.isActive) return@generateResponseAsync
                        fullResponse.append(partialResult)
                        onPartial(fullResponse.toString())
                        if (done && !continuation.isCompleted) {
                            continuation.resume(fullResponse.toString())
                        }
                    }
                    continuation.invokeOnCancellation {}
                }
            }
            activeJob = deferred
            deferred.await()
        }
    }

    override suspend fun stopGeneration() {
        activeJob?.cancel()
        activeJob = null

        initializationMutex.withLock {
            try {
                llm?.close()
            } catch (e: Exception) {
                //forcing null below regardless
            } finally {
                llm = null
            }
        }
    }
}