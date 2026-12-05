package com.example.puffinai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.features.full.agent.CalendarEvent
import com.example.puffinai.features.full.agent.parseCalendarEvents
import com.example.puffinai.inference.InferenceEngineProvider
import com.example.puffinai.inference.PromptBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CalendarState {
    object Input : CalendarState
    object Generating : CalendarState
    data class Ready(val events: List<CalendarEvent>, val currentIndex: Int = 0) : CalendarState
}

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val engineProvider: InferenceEngineProvider
): ViewModel() {

    private val _state = MutableStateFlow<CalendarState>(CalendarState.Input)
    val state: StateFlow<CalendarState> = _state.asStateFlow()

    fun generateEvent(instruction: String) {
        if (instruction.isBlank()) return
        viewModelScope.launch {
            _state.value = CalendarState.Generating
            val engine = engineProvider.getEngine()
            val raw = engine.generate(PromptBuilder.calendarEventPrompt(instruction))
            val events = parseCalendarEvents(raw)
            _state.value = CalendarState.Ready(events, currentIndex = 0)
        }
    }

    fun advanceToNext() {
        val current = _state.value
        if (current is CalendarState.Ready && current.currentIndex < current.events.lastIndex) {
            _state.value = current.copy(currentIndex = current.currentIndex + 1)
        } else {
            reset()
        }
    }

    fun reset() {
        _state.value = CalendarState.Input
    }
}