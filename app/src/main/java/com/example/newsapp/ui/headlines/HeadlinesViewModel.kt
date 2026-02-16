package com.example.newsapp.ui.headlines

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HeadlinesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NewsRepository(app.applicationContext)

    val cachedItems = repo.observeTopHeadlines()

    private val _state = MutableStateFlow<HeadlinesUiState>(HeadlinesUiState.Loading)
    val state: StateFlow<HeadlinesUiState> = _state

    fun refresh() {
        // loading — но кэш при этом продолжает показываться
        _state.value = HeadlinesUiState.Loading
        viewModelScope.launch {
            try {
                repo.refreshTopHeadlines()
                _state.value = HeadlinesUiState.Data
            } catch (e: Exception) {
                _state.value = HeadlinesUiState.Error(e.message ?: "Network error")
            }
        }
    }
}
