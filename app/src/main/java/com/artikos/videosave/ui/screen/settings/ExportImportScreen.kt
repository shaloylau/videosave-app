package com.artikos.videosave.ui.screen.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.ui.components.platformColor
import com.artikos.videosave.ui.components.platformIconRes
import com.artikos.videosave.ui.theme.CardDark
import com.artikos.videosave.ui.theme.CardDarker
import com.artikos.videosave.ui.theme.DeepNavy
import com.artikos.videosave.ui.theme.DividerDark
import com.artikos.videosave.ui.theme.NeonAmber
import com.artikos.videosave.ui.theme.NeonMint
import com.artikos.videosave.ui.theme.NeonPink
import com.artikos.videosave.ui.theme.NeonPurple
import com.artikos.videosave.ui.theme.OnDark
import com.artikos.videosave.ui.theme.OnDarkVariant

// Custom tri-state checkbox — avoids ToggleableState import issues
@Composable
private fun TreeCheckbox(state: NodeCheck, color: Color, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                when (state) {
                    NodeCheck.CHECKED       -> color
                    NodeCheck.INDETERMINATE -> color.copy(alpha = 0.45f)
                    NodeCheck.UNCHECKED     -> Color.Transparent
                }
            )
            .border(
                1.5.dp,
                if (state == NodeCheck.UNCHECKED) DividerDark else color,
                RoundedCornerShape(4.dp)
            )
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            NodeCheck.CHECKED -> Icon(
                Icons.Default.Check, contentDescription = null,
                tint = Color.White, modifier = Modifier.size(13.dp)
            )
            NodeCheck.INDETERMINATE -> Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(2.dp)
                    .background(Color.White, RoundedCornerShape(1.dp))
            )
            NodeCheck.UNCHECKED -> {}
        }
    }
}

private val PLATFORM_ORDER = listOf(
    VideoPlatform.INSTAGRAM, VideoPlatform.FACEBOOK,
    VideoPlatform.TIKTOK, VideoPlatform.YOUTUBE, VideoPlatform.UNKNOWN
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportImportScreen(navController: NavController) {
    val viewModel: ExportImportViewModel = hiltViewModel()
    val context = LocalContext.current
    val status = viewModel.status
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportJson(context, it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            pendingImportUri = it
            showImportDialog = true
        }
    }

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = { Text("Exportar / Cargar lista", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            ExportSection(
                viewModel = viewModel,
                onExport = {
                    viewModel.clearStatus()
                    exportLauncher.launch("videosave_backup.json")
                }
            )

            ImportCard(
                onImport = {
                    viewModel.clearStatus()
                    importLauncher.launch(arrayOf("application/json", "*/*"))
                }
            )

            when (val s = status) {
                is ExportImportStatus.Loading ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonPurple, modifier = Modifier.size(36.dp))
                    }
                is ExportImportStatus.Success -> StatusMessage(s.message, NeonMint)
                is ExportImportStatus.Error   -> StatusMessage(s.message, NeonPink)
                ExportImportStatus.Idle -> {}
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showImportDialog && pendingImportUri != null) {
        ImportModeDialog(
            onAddToExisting = {
                showImportDialog = false
                viewModel.importJson(context, pendingImportUri!!, replace = false)
                pendingImportUri = null
            },
            onReplaceAll = {
                showImportDialog = false
                viewModel.importJson(context, pendingImportUri!!, replace = true)
                pendingImportUri = null
            },
            onDismiss = { showImportDialog = false; pendingImportUri = null }
        )
    }
}

// ── Export section ─────────────────────────────────────────────────────────

@Composable
private fun ExportSection(viewModel: ExportImportViewModel, onExport: () -> Unit) {
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val selectedIds = viewModel.selectedIds
    val selectedCount = selectedIds.size
    val totalCount = videos.size

    val platformGroups = remember(videos) {
        PLATFORM_ORDER
            .filter { p -> videos.any { it.platform == p } }
            .associateWith { platform ->
                videos.filter { it.platform == platform }
                    .groupBy { it.videoType }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, NeonMint.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(NeonMint.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, tint = NeonMint, modifier = Modifier.size(24.dp))
                }
                Text("Exportar lista", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
            }

            Text(
                "Selecciona qué videos exportar. Puedes elegir por plataforma, categoría o de forma individual.",
                color = OnDarkVariant, fontSize = 13.sp, lineHeight = 19.sp
            )

            if (videos.isEmpty()) {
                Text("No hay videos para exportar.", color = OnDarkVariant, fontSize = 13.sp)
            } else {
                // Selection count + Todos / Ninguno
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "$selectedCount / $totalCount seleccionados",
                        color = if (selectedCount > 0) NeonMint else OnDarkVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row {
                        TextButton(onClick = viewModel::selectAll) {
                            Text("Todos", color = NeonPurple, fontSize = 12.sp)
                        }
                        TextButton(onClick = viewModel::deselectAll) {
                            Text("Ninguno", color = OnDarkVariant, fontSize = 12.sp)
                        }
                    }
                }

                HorizontalDivider(color = DividerDark)

                // Tree
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    platformGroups.forEach { (platform, categoryMap) ->
                        PlatformNode(
                            platform        = platform,
                            categoryMap     = categoryMap,
                            selectedIds     = selectedIds,
                            isExpanded      = platform in viewModel.expandedPlatforms,
                            checkState      = viewModel.platformCheckState(platform),
                            onCheckToggle   = { viewModel.togglePlatform(platform) },
                            onExpandToggle  = { viewModel.togglePlatformExpand(platform) },
                            categoryCheckState      = { type -> viewModel.categoryCheckState(platform, type) },
                            isCategoryExpanded      = { type -> viewModel.isCategoryExpanded(platform, type) },
                            onCategoryCheckToggle   = { type -> viewModel.toggleCategory(platform, type) },
                            onCategoryExpandToggle  = { type -> viewModel.toggleCategoryExpand(platform, type) },
                            onVideoCheckToggle      = viewModel::toggleVideo
                        )
                    }
                }

                HorizontalDivider(color = DividerDark)
            }

            // Export button
            Button(
                onClick = onExport,
                enabled = selectedCount > 0,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonMint,
                    disabledContainerColor = DividerDark
                )
            ) {
                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (selectedCount > 0) "Exportar $selectedCount ${if (selectedCount == 1) "video" else "videos"}"
                           else "Selecciona al menos un video",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ── Tree nodes ─────────────────────────────────────────────────────────────

@Composable
private fun PlatformNode(
    platform: VideoPlatform,
    categoryMap: Map<VideoType, List<VideoEntry>>,
    selectedIds: Set<String>,
    isExpanded: Boolean,
    checkState: NodeCheck,
    onCheckToggle: () -> Unit,
    onExpandToggle: () -> Unit,
    categoryCheckState: (VideoType) -> NodeCheck,
    isCategoryExpanded: (VideoType) -> Boolean,
    onCategoryCheckToggle: (VideoType) -> Unit,
    onCategoryExpandToggle: (VideoType) -> Unit,
    onVideoCheckToggle: (String) -> Unit
) {
    val color = platformColor(platform)
    val iconRes = platformIconRes(platform)
    val totalCount = categoryMap.values.sumOf { it.size }
    val selectedCount = categoryMap.values.flatten().count { it.id in selectedIds }
    val chevron by animateFloatAsState(if (isExpanded) 90f else 0f, label = "p_${platform.name}")

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isExpanded) CardDarker else Color.Transparent)
                .clickable { onExpandToggle() }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = OnDarkVariant,
                modifier = Modifier.size(18.dp).rotate(chevron)
            )
            TreeCheckbox(state = checkState, color = color, onToggle = onCheckToggle)
            if (iconRes != null) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (platform == VideoPlatform.UNKNOWN) "Otro" else platform.displayName,
                color = OnDark,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$selectedCount/$totalCount",
                color = color.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                categoryMap.entries
                    .sortedBy { it.key.ordinal }
                    .forEach { (type, videos) ->
                        CategoryNode(
                            type = type,
                            videos = videos,
                            selectedIds = selectedIds,
                            isExpanded = isCategoryExpanded(type),
                            checkState = categoryCheckState(type),
                            onCheckToggle = { onCategoryCheckToggle(type) },
                            onExpandToggle = { onCategoryExpandToggle(type) },
                            onVideoCheckToggle = onVideoCheckToggle
                        )
                    }
            }
        }
    }
}

@Composable
private fun CategoryNode(
    type: VideoType,
    videos: List<VideoEntry>,
    selectedIds: Set<String>,
    isExpanded: Boolean,
    checkState: NodeCheck,
    onCheckToggle: () -> Unit,
    onExpandToggle: () -> Unit,
    onVideoCheckToggle: (String) -> Unit
) {
    val selectedCount = videos.count { it.id in selectedIds }
    val chevron by animateFloatAsState(if (isExpanded) 90f else 0f, label = "c_${type.name}")

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onExpandToggle() }
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = OnDarkVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(15.dp).rotate(chevron)
            )
            TreeCheckbox(state = checkState, color = NeonAmber, onToggle = onCheckToggle)
            Text(
                text = type.displayName,
                color = OnDarkVariant,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$selectedCount/${videos.size}",
                color = NeonAmber.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.padding(start = 28.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                videos.forEach { video ->
                    VideoNode(
                        video = video,
                        isChecked = video.id in selectedIds,
                        onCheckToggle = { onVideoCheckToggle(video.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoNode(
    video: VideoEntry,
    isChecked: Boolean,
    onCheckToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable { onCheckToggle() }
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { onCheckToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = NeonPurple,
                uncheckedColor = DividerDark,
                checkmarkColor = Color.White
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title.ifBlank { "Sin título" },
                color = OnDark,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (video.authorName.isNotBlank()) {
                Text(
                    text = video.authorName,
                    color = OnDarkVariant,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ── Import card ────────────────────────────────────────────────────────────

@Composable
private fun ImportCard(onImport: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardDark)
            .border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(NeonPurple.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(24.dp))
                }
                Text("Cargar lista", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
            }
            Text(
                "Importa videos desde un archivo JSON exportado previamente. Puedes añadirlos a tu lista actual o reemplazarla.",
                color = OnDarkVariant, fontSize = 13.sp, lineHeight = 19.sp
            )
            Button(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cargar desde archivo", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── Shared UI helpers ──────────────────────────────────────────────────────

@Composable
private fun StatusMessage(text: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(text, color = color, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ImportModeDialog(
    onAddToExisting: () -> Unit,
    onReplaceAll: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        titleContentColor = OnDark,
        textContentColor = OnDarkVariant,
        title = { Text("¿Cómo quieres importar?", fontWeight = FontWeight.Bold) },
        text = { Text("Elige si quieres añadir los videos a tu lista actual o reemplazarla por completo.") },
        confirmButton = {
            Button(
                onClick = onAddToExisting,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(10.dp)
            ) { Text("Añadir a la lista") }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onReplaceAll,
                border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp)
            ) { Text("Reemplazar todo", color = NeonPink) }
        }
    )
}
