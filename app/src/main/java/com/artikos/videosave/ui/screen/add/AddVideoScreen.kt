package com.artikos.videosave.ui.screen.add

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.artikos.videosave.ui.components.ErrorBanner
import com.artikos.videosave.ui.components.PlatformBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVideoScreen(navController: NavController) {
    val viewModel: AddVideoViewModel = hiltViewModel()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()

    LaunchedEffect(saveState) {
        if (saveState is SaveState.Success) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Guardar Video") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.urlInput,
                onValueChange = viewModel::onUrlChange,
                label = { Text("URL del video") },
                placeholder = { Text("https://www.tiktok.com/…") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    PlatformBadge(
                        platform = viewModel.detectedPlatform,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = viewModel.manualTitle,
                onValueChange = viewModel::onManualTitleChange,
                label = { Text("Título (opcional — se detecta automáticamente)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = viewModel.userNote,
                onValueChange = viewModel::onNoteChange,
                label = { Text("¿Por qué guardas este video?") },
                placeholder = { Text("Ej: Receta para hacer en casa, truco útil…") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            Spacer(Modifier.height(12.dp))

            Row {
                SuggestionChip(
                    onClick = {},
                    label = { Text("La IA generará un resumen automáticamente") },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            when (val state = saveState) {
                is SaveState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Obteniendo metadatos y generando resumen con IA…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                }
                is SaveState.Error -> {
                    ErrorBanner(message = state.message)
                    Spacer(Modifier.height(12.dp))
                }
                else -> {}
            }

            Button(
                onClick = viewModel::onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = saveState !is SaveState.Loading
            ) {
                Text("Guardar Video")
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
