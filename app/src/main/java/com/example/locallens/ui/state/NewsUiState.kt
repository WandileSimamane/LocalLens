package com.example.locallens.ui.state
import com.example.locallens.data.model.Article

sealed class NewsUiState {
    object Loading : NewsUiState()
    data class Success(val articles: List<Article>, val isPaginating: Boolean = false) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}