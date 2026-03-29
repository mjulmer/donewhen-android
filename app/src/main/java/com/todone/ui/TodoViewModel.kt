package com.todone.ui


import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class UiState(
    val todoList: List<String>,
)

class TodoViewModel : ViewModel() {
    val initialState = listOf("Ordered coffee", "Heartworm meds", "Played guitar")
    val uiState: StateFlow<UiState> = MutableStateFlow(UiState(initialState))
}