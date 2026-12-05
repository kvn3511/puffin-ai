package com.example.puffinai.features.full.agent

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface VoiceNoteResult {
    data class Success(val bullets: String) : VoiceNoteResult
    data class Failure(val message: String) : VoiceNoteResult
}

object VoiceNoteResultBus {
    private val _results = MutableSharedFlow<VoiceNoteResult>(replay = 1)
    val results = _results.asSharedFlow()

    suspend fun emit(result: VoiceNoteResult) {
        _results.emit(result)
    }
}