package com.example.puffinai.features.full.agent

import android.Manifest
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import java.io.File
import java.io.FileOutputStream

class AudioRecorder(private val context: Context) {
    private val sampleRate = 16000
    private var audioRecord: AudioRecord? = null
    @Volatile
    private var recording = false
    private var recordingThread: Thread? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startRecording(outputFile: File) {
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize
        )
        audioRecord?.startRecording()
        recording = true

        recordingThread = Thread {
            val data = ByteArray(bufferSize)
            FileOutputStream(outputFile).use { output ->
                while (recording) {
                    val read = audioRecord?.read(data, 0, data.size) ?: 0
                    if (read > 0) output.write(data, 0, read)
                }
            }
        }.also { it.start() }
    }

    fun stopRecording() {
        recording = false
        recordingThread?.join()
        recordingThread = null

        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}