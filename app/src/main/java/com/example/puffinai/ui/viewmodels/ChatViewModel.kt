package com.example.puffinai.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.features.full.chat.ChatMessage
import com.example.puffinai.features.full.chat.ChatRole
import com.example.puffinai.inference.InferenceEngine
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.PromptBuilder
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.tier.TierResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ChatUiState {
    object Idle : ChatUiState
    object Generating : ChatUiState
    data class Error(val message: String) : ChatUiState
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val engineProvider: InferenceEngineProvider,
    private val tierResolver: TierResolver
): ViewModel() {

    val currentTier: StateFlow<DeviceTier> = tierResolver.currentTierFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeviceTier.TIER_0)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var activeEngine: InferenceEngine? = null
    private var generationJob: Job? = null

    fun sendMessage(userInput: String) {
        if(userInput.isBlank() || _uiState.value == ChatUiState.Generating) return

        val userMessage = ChatMessage(role = ChatRole.USER, content = userInput)
        _messages.value = _messages.value + userMessage

        val assistantMessage = ChatMessage(role = ChatRole.ASSISTANT, content = "")
        _messages.value = _messages.value + assistantMessage

        generationJob = viewModelScope.launch {
            _uiState.value = ChatUiState.Generating
            try {
                val engine = engineProvider.getEngine()
                activeEngine = engine
                val prompt = PromptBuilder.buildChatPrompt(_messages.value.dropLast(1))

                try {
                    val finalResponse = engine.generateStreaming(prompt) { partial ->
                        updateLastAssistantMessageRaw(partial)
                    }
                    Log.d("PuffinAI_Chat", "sendMessage completed normally")
                    val displayResponse = if (looksTruncated(finalResponse)) {
                        "$finalResponse…"  }
                    else {
                        finalResponse
                    }
                    updateLastAssistantMessage(displayResponse)
                } catch (e: Exception) {
                    Log.e("PuffinAI_Chat", "sendMessage threw", e)
                    if (generationJob?.isCancelled != true) {
                        updateLastAssistantMessageRaw("Sorry, I couldn't process that.")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ChatUiState.Error(e.message ?: "Something went wrong")
                updateLastAssistantMessageRaw("Sorry, I couldn't process that.")
            } finally {
                _uiState.value = ChatUiState.Idle
                activeEngine = null
                generationJob = null
            }
        }
    }

    private fun updateLastAssistantMessageRaw(content: String) {
        val current = _messages.value
        if (current.isEmpty()) return
        val updated = current.toMutableList()
        updated[updated.lastIndex] = updated.last().copy(content = content)
        _messages.value = updated
    }

    private fun updateLastAssistantMessage(content: String) {
        val cleaned = PromptBuilder.cleanModelOutput(stripMarkdown(content))
        updateLastAssistantMessageRaw(cleaned)
    }

    fun stripMarkdown(text: String): String {
        return text
            .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
            .replace(Regex("\\*(.*?)\\*"), "$1")
            .replace(Regex("#{1,6}\\s"), "")
    }

    private fun looksTruncated(text: String): Boolean {
        val trimmed = text.trim()
        return trimmed.isNotEmpty() && trimmed.last() !in listOf('.', '!', '?', '"', ')')
    }

    fun stopGeneration() {
        generationJob?.cancel()
        viewModelScope.launch {
            activeEngine?.stopGeneration()
            _uiState.value = ChatUiState.Idle
            activeEngine = null
            generationJob = null
        }
    }

    fun clearConversation() {
        _messages.value = emptyList()
        _uiState.value = ChatUiState.Idle
    }
}