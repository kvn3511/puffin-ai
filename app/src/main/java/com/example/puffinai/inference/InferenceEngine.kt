package com.example.puffinai.inference

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.pytorch.executorch.extension.llm.LlmCallback
import org.pytorch.executorch.extension.llm.LlmGenerationConfig
import org.pytorch.executorch.extension.llm.LlmModule
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

interface InferenceEngine {
    suspend fun ensureLoaded(onProgress: ((Float) -> Unit)? = null)
    suspend fun generate(prompt: String): String
    suspend fun generateStreaming(prompt: String, onPartial: (String) -> Unit): String
    suspend fun stopGeneration()
}
