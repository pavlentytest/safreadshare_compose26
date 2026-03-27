package com.example.myapplication.presentation.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.repository.DocumentRepositoryImpl
import com.example.myapplication.domain.usecase.ReadDocumentUseCase
import com.example.myapplication.domain.usecase.SaveDocumentUseCase
import com.example.myapplication.domain.usecase.ShareDocumentUseCase
import com.example.myapplication.presentation.state.SafUiState
import com.example.myapplication.presentation.viewmodel.SafViewModel

@Composable
fun SafDocumentScreen() {
    val context = LocalContext.current

    val repository = remember { DocumentRepositoryImpl(context) }
    val saveUseCase = remember { SaveDocumentUseCase(repository) }
    val readUseCase = remember { ReadDocumentUseCase(repository) }
    val shareUseCase = remember { ShareDocumentUseCase(context) }

    val viewModel: SafViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SafViewModel(saveUseCase, readUseCase, shareUseCase) as T
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var fileName by remember { mutableStateOf("my_note.txt") }
    var content by remember { mutableStateOf("Пример текста документа...") }
    var readResult by remember { mutableStateOf("") }
    var currentUri by remember { mutableStateOf<Uri?>(null) }

    val createLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            currentUri = it
            viewModel.saveDocument(it, content)
        }
    }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            currentUri = it
            viewModel.readDocument(it)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text("SAF: Открытие и шаринг документа", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = fileName,
                onValueChange = { fileName = it },
                label = { Text("Имя файла") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = { createLauncher.launch(fileName) }, modifier = Modifier.fillMaxWidth()) {
                Text("Создать новый документ")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Button(
                onClick = { openLauncher.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Открыть существующий документ")
            }

            if (readResult.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Прочитанный документ:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Text(readResult, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (readResult.isNotEmpty() && currentUri != null) {
                    Button(
                        onClick = {
                            currentUri?.let { uri ->
                                viewModel.shareDocument(uri, fileName)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Поделиться документом!")
                    }
                }
            }


            when (val s = state) {
                is SafUiState.Saving, is SafUiState.Loading -> CircularProgressIndicator()
                is SafUiState.Success -> Text(s.message, color = MaterialTheme.colorScheme.primary)
                is SafUiState.ReadSuccess -> {
                    readResult = s.content
                    Text("Документ успешно прочитан", color = MaterialTheme.colorScheme.primary)
                }
                is SafUiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}