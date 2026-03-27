package com.example.myapplication.domain.usecase

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class ShareDocumentUseCase(private val context: Context) {

    suspend operator fun invoke(uri: Uri, fileName: String): Result<String> = withContext(
        Dispatchers.Main) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                putExtra(Intent.EXTRA_TITLE, fileName)


                val clipData = ClipData.newUri(
                    context.contentResolver,
                    fileName,
                    uri
                )
                setClipData(clipData)

                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Поделиться документом"))
            Result.success("Открыто меню шаринга")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}