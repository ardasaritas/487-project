package com.example.paper_tracker_project_487.ui.common

// What a screen is showing right now
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data object Empty : UiState<Nothing>
    data object Error : UiState<Nothing>
}
