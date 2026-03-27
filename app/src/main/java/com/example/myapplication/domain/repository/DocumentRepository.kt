package com.example.myapplication.domain.repository

import android.net.Uri

interface DocumentRepository {
    suspend fun writeToUri(uri: Uri, content: String): Boolean
    suspend fun readFromUri(uri: Uri): String?
}