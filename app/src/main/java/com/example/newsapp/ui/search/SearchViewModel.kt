package com.example.newsapp.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.ui.model.ArticleUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SearchUiState {
    data object Idle : SearchUiState()
    data object Loading : SearchUiState()
    data class Data(val items: List<ArticleUi>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

class SearchViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NewsRepository(app.applicationContext)

    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state

    private var searchJob: Job? = null
    private var lastQuery: String = ""

    fun onQueryChanged(query: String) {
        val q = query.trim()
        lastQuery = q

        searchJob?.cancel()
        if (q.isEmpty()) {
            _state.value = SearchUiState.Idle
            return
        }

        // debounce 400мс чтобы не спамить API при наборе текста
        searchJob = viewModelScope.launch {
            delay(400)
            runSearch(q)
        }
    }

    fun retry() {
        val q = lastQuery.trim()
        if (q.isNotEmpty()) {
            viewModelScope.launch { runSearch(q) }
        }
    }

    private suspend fun runSearch(q: String) {
        _state.value = SearchUiState.Loading
        try {
            val items = repo.search(q)
            _state.value = SearchUiState.Data(items)
        } catch (e: Exception) {
            _state.value = SearchUiState.Error(e.message ?: "Search error")
        }
    }
}
