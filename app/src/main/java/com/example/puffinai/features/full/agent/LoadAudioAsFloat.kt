package com.example.puffinai.features.full.agent

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

fun loadAudioAsFloatPcm(filePath: String): FloatArray {
    val bytes = File(filePath).readBytes()
    val shortBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
    val samples = ShortArray(shortBuffer.remaining())
    shortBuffer.get(samples)
    return FloatArray(samples.size) { samples[it] / 32768.0f }
}