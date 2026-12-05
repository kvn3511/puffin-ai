package com.example.puffinai.ui.viewmodels

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.features.full.agent.VoiceNoteResult
import com.example.puffinai.features.full.agent.VoiceNoteResultBus
import com.example.puffinai.features.full.agent.VoiceProcessingService
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.WhisperEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface VoiceNoteState {
    object Idle : VoiceNoteState
    object Recording : VoiceNoteState
    object Transcribing : VoiceNoteState
    object Summarizing : VoiceNoteState
    data class Ready(val bullets: String) : VoiceNoteState
    data class Error(val message: String) : VoiceNoteState
}

@HiltViewModel
class VoiceNoteViewModel @Inject constructor(
    @ApplicationContext private val context: Context
): ViewModel() {

    private val _state = MutableStateFlow<VoiceNoteState>(VoiceNoteState.Idle)
    val state: StateFlow<VoiceNoteState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            VoiceNoteResultBus.results.collect { result ->
                _state.value = when (result) {
                    is VoiceNoteResult.Success -> VoiceNoteState.Ready(result.bullets)
                    is VoiceNoteResult.Failure -> VoiceNoteState.Error(result.message)
                }
            }
        }
    }
    fun startRecording() {
        _state.value = VoiceNoteState.Recording
    }

    fun processRecording(audioFilePath: String) {
        _state.value = VoiceNoteState.Transcribing
        val intent = Intent(context, VoiceProcessingService::class.java).apply {
            putExtra(VoiceProcessingService.EXTRA_AUDIO_PATH, audioFilePath)
        }
        context.startForegroundService(intent)
    }

    fun reset() {
        _state.value = VoiceNoteState.Idle
    }
}