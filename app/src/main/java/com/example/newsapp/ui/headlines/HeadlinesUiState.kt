package com.example.newsapp.ui.headlines

sealed class HeadlinesUiState {
    data object Loading : HeadlinesUiState()
    data object Data : HeadlinesUiState()
    data class Error(val message: String) : HeadlinesUiState()
}
