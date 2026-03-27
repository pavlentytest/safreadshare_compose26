package com.example.myapplication.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.usecase.ReadDocumentUseCase
import com.example.myapplication.domain.usecase.SaveDocumentUseCase
import com.example.myapplication.domain.usecase.ShareDocumentUseCase
import com.example.myapplication.presentation.state.SafUiState
import com.example.myapplication.presentation.state.ShareUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SafViewModel(
    private val saveUseCase: SaveDocumentUseCase,
    private val readUseCase: ReadDocumentUseCase,
    private val shareUseCase: ShareDocumentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SafUiState>(SafUiState.Idle)
    val uiState: StateFlow<SafUiState> = _uiState.asStateFlow()

    private val _shareuiState = MutableStateFlow<ShareUiState>(ShareUiState.Idle)
    val shareuiState: StateFlow<ShareUiState> = _shareuiState.asStateFlow()


    fun saveDocument(uri: Uri, content: String) {
        viewModelScope.launch {
            _uiState.value = SafUiState.Saving
            val result = saveUseCase(uri, content)
            _uiState.value = if (result.isSuccess) {
                SafUiState.Success("Документ успешно сохранён")
            } else {
                SafUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка сохранения")
            }
        }
    }

    fun readDocument(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = SafUiState.Loading
            val result = readUseCase(uri)
            _uiState.value = if (result.isSuccess) {
                SafUiState.ReadSuccess(result.getOrNull() ?: "")
            } else {
                SafUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка чтения")
            }
        }
    }
    fun shareDocument(uri: Uri, fileName: String) {
        viewModelScope.launch {
            _shareuiState.value = ShareUiState.Sharing
            val result = shareUseCase(uri, fileName)

            _shareuiState.value = if (result.isSuccess) {
                ShareUiState.Success("Документ отправлен")
            } else {
                ShareUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка шаринга")
            }
        }
    }
}