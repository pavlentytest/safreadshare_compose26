package com.example.myapplication.presentation.state

sealed interface SafUiState {
    data object Idle : SafUiState
    data object Saving : SafUiState
    data object Loading : SafUiState
    data class Success(val message: String) : SafUiState
    data class ReadSuccess(val content: String) : SafUiState
    data class Error(val message: String) : SafUiState
}