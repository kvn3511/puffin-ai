package com.example.puffinai.inference

import android.content.Context
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object ModelManager {

    private const val GEMMA_URL = "https://github.com/kvn3511/puffinai-models/releases/download/v1.0.0/Gemma3-1B-IT_multi-prefill-seq_q8_ekv2048.task"
    private const val LFM_URL = "https://github.com/kvn3511/puffinai-models/releases/download/v1.0.0/lfm2_5_350m_xnnpack_8w4da.pte"
    private const val WHISPER_URL = "https://github.com/kvn3511/puffinai-models/releases/download/v1.0.0/ggml-tiny-q8_0.bin"
    private const val TOKENIZER_URL = "https://github.com/kvn3511/puffinai-models/releases/download/v1.0.0/tokenizer.json"

    private const val LFM_MODEL_FILE_NAME = "lfm2_5_350m_xnnpack_8w4da.pte"
    private const val LFM_TOKENIZER_FILE_NAME = "tokenizer.json"

    private const val GEMMA_MODEL_FILE_NAME = "gemma3-1b.task"

    private const val WHISPER_MODEL_FILE_NAME = "ggml-tiny.en.bin"
    data class ModelFiles(val modelPath: String, val tokenizerPath: String)

    fun downloadLfmModelToFile(context: Context, onProgress: ((Float) -> Unit)? = null): ModelFiles {
        val modelFile = File(context.filesDir, LFM_MODEL_FILE_NAME)
        val tokenizerFile = File(context.filesDir, LFM_TOKENIZER_FILE_NAME)
        downloadIfNeeded(TOKENIZER_URL, tokenizerFile)
        downloadIfNeeded(LFM_URL, modelFile, onProgress)
        return ModelFiles(modelFile.absolutePath, tokenizerFile.absolutePath)
    }

    fun downloadWhisperModelToFile(context: Context, onProgress: ((Float) -> Unit)? = null): String {
        val modelFile = File(context.filesDir, WHISPER_MODEL_FILE_NAME)
        downloadIfNeeded(WHISPER_URL, modelFile, onProgress)
        return modelFile.absolutePath
    }

    private fun downloadIfNeeded(url: String, destination: File, onProgress: ((Float) -> Unit)? = null) {
        if (destination.exists() && destination.length() > 0) return

        val tempFile = File(destination.absolutePath + ".tmp")
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }

        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Download failed: HTTP ${connection.responseCode}")
            }
            val total = connection.contentLengthLong
            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    var downloaded = 0L
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) onProgress?.invoke(downloaded.toFloat() / total)
                    }
                }
            }
            // Guard against a truncated download being treated as a valid model later
            if (total > 0 && tempFile.length() != total) {
                throw IOException("Incomplete download: ${tempFile.length()} of $total bytes")
            }
            if (!tempFile.renameTo(destination)) throw IOException("Failed to finalize download")
        } finally {
            connection.disconnect()
            if (tempFile.exists()) tempFile.delete()
        }
    }

    fun downloadGemmaModelToFile(context: Context, onProgress: ((Float) -> Unit)? = null): String {
        val modelFile = File(context.filesDir, GEMMA_MODEL_FILE_NAME)
        downloadIfNeeded(GEMMA_URL, modelFile, onProgress)
        return modelFile.absolutePath
    }

    fun deleteGemmaModel(context: Context) {
        File(context.filesDir, GEMMA_MODEL_FILE_NAME).delete()
    }
}