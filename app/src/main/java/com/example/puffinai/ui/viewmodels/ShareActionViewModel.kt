package com.example.puffinai.ui.viewmodels

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.analytics.Analytics
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.PromptBuilder
import com.example.puffinai.inference.PromptBuilder.cleanModelOutput
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.tier.TierResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ShareAction { IDENTIFY_LANGUAGE, FIX_GRAMMAR, SPELL_CHECK, REWRITE, SHORTEN, SUMMARIZE }

sealed interface ShareState {
    object Idle : ShareState
    data class Streaming(val partial: String) : ShareState
    data class Result(val output: String) : ShareState
}

@HiltViewModel
class ShareActionViewModel @Inject constructor(
    private val engineProvider: InferenceEngineProvider,
    private val tierResolver: TierResolver
) : ViewModel() {

    private val _state = MutableStateFlow<ShareState>(ShareState.Idle)
    val state: StateFlow<ShareState> = _state.asStateFlow()

    private val _currentTier = MutableStateFlow<DeviceTier>(DeviceTier.TIER_1)
    val currentTier: StateFlow<DeviceTier> = _currentTier.asStateFlow()

    init {
        viewModelScope.launch {
            _currentTier.value = tierResolver.currentTier()
        }
    }

    fun process(text: String, action: ShareAction) {
        viewModelScope.launch {

            _state.value = ShareState.Streaming("")

            val tier = tierResolver.currentTier()
            val engine = engineProvider.getEngine()
            val prompt = when (action) {
                ShareAction.IDENTIFY_LANGUAGE -> PromptBuilder.languageIdPrompt(text, tier)
                ShareAction.FIX_GRAMMAR -> PromptBuilder.grammarCleanupPrompt(text, tier)
                ShareAction.SPELL_CHECK -> PromptBuilder.spellCheckPrompt(text, tier)
                ShareAction.REWRITE -> PromptBuilder.rewritePrompt(text)
                ShareAction.SHORTEN -> PromptBuilder.shortenPrompt(text)
                ShareAction.SUMMARIZE -> PromptBuilder.summarizePrompt(text)
            }

            try {
                val final = engine.generateStreaming(prompt) { partial ->
                    _state.value = ShareState.Streaming(partial)
                }

                _state.value = ShareState.Result(cleanModelOutput(final))

                Log.d("PuffinAI", "Raw prompt sent: '$prompt'")

                _state.value = ShareState.Result(final)

            } catch(e: Exception) {
                throw e
            }
        }
    }
}