package com.example.myapplication.domain.usecase

import android.net.Uri
import com.example.myapplication.domain.repository.DocumentRepository

class SaveDocumentUseCase(private val repository: DocumentRepository) {
    suspend operator fun invoke(uri: Uri, content: String): Result<Boolean> =
        try {
            val success = repository.writeToUri(uri, content)
            if (success) Result.success(true)
            else Result.failure(Exception("Не удалось записать файл"))
        } catch (e: Exception) {
            Result.failure(e)
        }
}