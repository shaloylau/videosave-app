package com.artikos.videosave.ui.screen.add

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.ui.components.ErrorBanner
import com.artikos.videosave.ui.components.platformColor
import com.artikos.videosave.ui.components.platformIconRes
import com.artikos.videosave.ui.theme.CardDark
import com.artikos.videosave.ui.theme.CardDarker
import com.artikos.videosave.ui.theme.DeepNavy
import com.artikos.videosave.ui.theme.DividerDark
import com.artikos.videosave.ui.theme.NeonAmber
import com.artikos.videosave.ui.theme.NeonMint
import com.artikos.videosave.ui.theme.NeonPurple
import com.artikos.videosave.ui.theme.OnDark
import com.artikos.videosave.ui.theme.OnDarkVariant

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
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = {
                    Text("Guardar Video", fontWeight = FontWeight.Bold, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            // Platform detected banner
            AnimatedVisibility(
                visible = viewModel.detectedPlatform != VideoPlatform.UNKNOWN,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                platformColor(viewModel.detectedPlatform).copy(alpha = 0.10f)
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val iconRes = platformIconRes(viewModel.detectedPlatform)
                        if (iconRes != null) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = viewModel.detectedPlatform.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = platformColor(viewModel.detectedPlatform),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "detectado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonMint,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            // URL section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .padding(16.dp)
            ) {
                Text(
                    text = "URL del video",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonPurple,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = viewModel.urlInput,
                    onValueChange = viewModel::onUrlChange,
                    placeholder = { Text("https://www.tiktok.com/…", color = OnDarkVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = darkFieldColors(NeonPurple)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = viewModel.manualTitle,
                    onValueChange = viewModel::onManualTitleChange,
                    placeholder = { Text("Título (opcional — se detecta automáticamente)", color = OnDarkVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = darkFieldColors(NeonPurple)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Video type dropdown section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = NeonAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Tipo de video",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "La IA detecta la categoría automáticamente — o elige una manualmente",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnDarkVariant
                )
                Spacer(Modifier.height(10.dp))
                VideoTypeDropdown(
                    selected = viewModel.selectedVideoType,
                    onSelect = viewModel::onVideoTypeChange
                )
            }

            Spacer(Modifier.height(14.dp))

            // Note section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardDark)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "¿Por qué guardas este video?",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonMint,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "La IA usará tu nota para generar un resumen personalizado",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnDarkVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = viewModel.userNote,
                    onValueChange = viewModel::onNoteChange,
                    placeholder = { Text("Ej: Receta para hacer en casa, truco útil…", color = OnDarkVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = darkFieldColors(NeonMint)
                )
            }

            Spacer(Modifier.height(20.dp))

            when (val state = saveState) {
                is SaveState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardDarker)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = NeonPurple,
                            trackColor = DividerDark
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Analizando video, detectando categoría y generando resumen con IA…",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnDarkVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
                is SaveState.Error -> {
                    ErrorBanner(message = state.message)
                    Spacer(Modifier.height(14.dp))
                }
                else -> {}
            }

            Button(
                onClick = viewModel::onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = saveState !is SaveState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple,
                    disabledContainerColor = CardDark
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Guardar Video", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Video Type Dropdown ────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoTypeDropdown(
    selected: VideoType?,
    onSelect: (VideoType?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val accentColor = if (selected == null) NeonMint else NeonAmber
    val displayText = selected?.displayName ?: "Auto (IA)"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            leadingIcon = if (selected == null) {
                {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            trailingIcon = {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                                  else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = accentColor
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = DividerDark,
                focusedTextColor = accentColor,
                unfocusedTextColor = if (selected == null) NeonMint else OnDark,
                cursorColor = accentColor,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTrailingIconColor = accentColor,
                unfocusedTrailingIconColor = OnDarkVariant
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardDarker)
        ) {
            // "Auto (IA)" — null option
            val isAutoSelected = selected == null
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Auto (IA)",
                        color = if (isAutoSelected) NeonMint else OnDark,
                        fontWeight = if (isAutoSelected) FontWeight.SemiBold else FontWeight.Normal,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = {
                    onSelect(null)
                    expanded = false
                },
                trailingIcon = {
                    if (isAutoSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = NeonMint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                colors = MenuDefaults.itemColors(
                    textColor = OnDark,
                    leadingIconColor = NeonMint,
                    trailingIconColor = NeonMint
                )
            )

            // Manual category options
            VideoType.entries.forEach { type ->
                val isSelected = type == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text = type.displayName,
                            color = if (isSelected) NeonAmber else OnDark,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onSelect(type)
                        expanded = false
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = OnDark,
                        leadingIconColor = OnDarkVariant,
                        trailingIconColor = NeonAmber
                    )
                )
            }
        }
    }
}

// ── Field colors helper ────────────────────────────────────────────────────

@Composable
private fun darkFieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor,
    unfocusedBorderColor = DividerDark,
    focusedTextColor = OnDark,
    unfocusedTextColor = OnDark,
    cursorColor = accentColor,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedLabelColor = accentColor,
    unfocusedLabelColor = OnDarkVariant
)
