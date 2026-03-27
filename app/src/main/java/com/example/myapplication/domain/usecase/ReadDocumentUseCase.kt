package com.example.myapplication.domain.usecase

import android.net.Uri
import com.example.myapplication.domain.repository.DocumentRepository

class ReadDocumentUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(uri: Uri): Result<String> =
        try {
            val content = repository.readFromUri(uri)
            if (content != null) Result.success(content)
            else Result.failure(Exception("Не удалось прочитать файл"))
        } catch (e: Exception) {
            Result.failure(e)
        }
}