package com.example.puffinai.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.features.full.agent.EmailDraft
import com.example.puffinai.features.full.agent.parseEmailDraft
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.PromptBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface EmailDraftState {
    object Input : EmailDraftState
    object Generating : EmailDraftState
    data class Ready(val draft: EmailDraft) : EmailDraftState
}

@HiltViewModel
class EmailDraftViewModel @Inject constructor(
    private val engineProvider: InferenceEngineProvider
): ViewModel() {

    private val _state = MutableStateFlow<EmailDraftState>(EmailDraftState.Input)
    val state: StateFlow<EmailDraftState> = _state.asStateFlow()

    fun generateDraft(instruction: String) {
        if(instruction.isBlank()) return

        viewModelScope.launch {
            _state.value = EmailDraftState.Generating
            try {
                val engine = engineProvider.getEngine()
                val prompt = PromptBuilder.emailDraftPrompt(instruction)
                val raw = engine.generate(prompt)
                Log.d("PuffinAI_Email", "RAW: '$raw'")
                val draft = parseEmailDraft(raw)
                _state.value = EmailDraftState.Ready(draft)
            } catch (e: Exception) {
                _state.value = EmailDraftState.Input
                Log.e("PuffinAI", "Email draft generation failed", e)
            }
        }
    }

    fun reset() {
        _state.value = EmailDraftState.Input
    }
}