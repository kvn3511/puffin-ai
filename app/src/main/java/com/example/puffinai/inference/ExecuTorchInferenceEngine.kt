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

@Singleton
class ExecuTorchInferenceEngine @Inject constructor(
    @ApplicationContext private val context: Context
) : InferenceEngine {

    private var llm: LlmModule? = null
    private val initializationMutex = Mutex()

    private val generationConfig = LlmGenerationConfig.create()
        .seqLen(2048)
        .maxNewTokens(512)
        .echo(false)
        .build()

    override suspend fun ensureLoaded(onProgress: ((Float) -> Unit)?) {
        if (llm != null) return
        initializationMutex.withLock {
            if (llm != null) return
            withContext(Dispatchers.IO) {
                val files = ModelManager.downloadLfmModelToFile(context, onProgress)
                llm = LlmModule(files.modelPath, files.tokenizerPath, 0.7f)
                llm!!.load()
            }
        }
    }

    override suspend fun generate(prompt: String): String {
        ensureLoaded()
        llm!!.resetContext()
        return withContext(Dispatchers.IO) {
            suspendCancellableCoroutine { continuation ->
                val response = StringBuilder()
                var tokensGenerated = 0
                llm!!.generate(
                    prompt,
                    generationConfig.seqLen,
                    object : LlmCallback {
                        override fun onResult(result: String?) {
                            if (!continuation.isActive) {
                                llm!!.stop()
                                return
                            }
                            if (result == null) return
                            tokensGenerated++
                            if (generationConfig.maxNewTokens > 0 && tokensGenerated >= generationConfig.maxNewTokens) {
                                llm!!.stop()
                            }
                            if (result == "<|im_end|>") {
                                if (!continuation.isCompleted) continuation.resume(response.toString())
                                return
                            }
                            response.append(result)
                        }
                        override fun onStats(stats: String?) {}
                    },
                    generationConfig.isEcho
                )
            }
        }
    }

    override suspend fun generateStreaming(prompt: String, onPartial: (String) -> Unit): String {
        ensureLoaded()
        llm!!.resetContext()
        return withContext(Dispatchers.IO) {
            suspendCancellableCoroutine { continuation ->
                val response = StringBuilder()
                var tokensGenerated = 0
                llm!!.generate(
                    prompt,
                    generationConfig.seqLen,
                    object : LlmCallback {
                        override fun onResult(result: String?) {
                            if (!continuation.isActive) {
                                llm!!.stop()
                                return
                            }
                            if (result == null) return
                            tokensGenerated++
                            if (generationConfig.maxNewTokens > 0 && tokensGenerated >= generationConfig.maxNewTokens) {
                                llm!!.stop()
                            }
                            if (result == "<|im_end|>") {
                                if (!continuation.isCompleted) continuation.resume(response.toString())
                                return
                            }
                            response.append(result)
                            onPartial(response.toString())
                        }
                        override fun onStats(stats: String?) {}
                    },
                    generationConfig.isEcho
                )
            }
        }
    }

    override suspend fun stopGeneration() {
        llm?.stop()
    }
}