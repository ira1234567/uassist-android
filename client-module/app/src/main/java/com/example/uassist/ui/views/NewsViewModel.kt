package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.remote.dto.NewsDto
import com.example.uassist.repo.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NewsUiState())
    val state = _state.asStateFlow()

    init { loadNews() }

    fun loadNews(date: String? = null) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, selectedDate = date) }
            repository.getNews(date).onSuccess { list ->
                _state.update { it.copy(news = list, isLoading = false) }
            }.onFailure { e ->
                _state.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun getNewsById(id: Long): NewsDto? {
        return _state.value.news.find { it.id == id }
    }

    data class NewsUiState(
        val news: List<NewsDto> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val selectedDate: String? = null
    )
}