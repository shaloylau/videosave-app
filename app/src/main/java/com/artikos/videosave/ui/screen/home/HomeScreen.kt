package com.artikos.videosave.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.artikos.videosave.R
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.ui.components.ConfirmDeleteDialog
import com.artikos.videosave.ui.components.VideoCard
import com.artikos.videosave.ui.components.VideoCardSkeleton
import com.artikos.videosave.ui.components.platformColor
import com.artikos.videosave.ui.components.platformIconRes
import com.artikos.videosave.ui.navigation.Screen
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.ui.theme.CardDark
import com.artikos.videosave.ui.theme.CardDarker
import com.artikos.videosave.ui.theme.DeepNavy
import com.artikos.videosave.ui.theme.DividerDark
import com.artikos.videosave.ui.theme.GradientEnd
import com.artikos.videosave.ui.theme.GradientMid
import com.artikos.videosave.ui.theme.GradientStart
import com.artikos.videosave.ui.theme.NeonAmber
import com.artikos.videosave.ui.theme.NeonMint
import com.artikos.videosave.ui.theme.NeonPurple
import com.artikos.videosave.ui.theme.OnDark
import com.artikos.videosave.ui.theme.OnDarkVariant

@OptIn(ExperimentalTextApi::class)
@Composable
fun HomeScreen(navController: NavController) {
    val viewModel: HomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedPlatform by viewModel.selectedPlatform.collectAsStateWithLifecycle()
    val selectedVideoType by viewModel.selectedVideoType.collectAsStateWithLifecycle()
    val platformCounts by viewModel.platformCounts.collectAsStateWithLifecycle()
    val videoTypeCounts by viewModel.videoTypeCounts.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<VideoEntry?>(null) }

    val totalCount = platformCounts.values.sum()

    Scaffold(
        containerColor = DeepNavy,
        floatingActionButton = {
            val isEmpty = uiState is HomeUiState.Success && (uiState as HomeUiState.Success).videos.isEmpty()
            val fabGradient = Brush.linearGradient(listOf(Color(0xFFA78BFA), NeonPurple, Color(0xFF6D28D9)))

            if (isEmpty) {
                Box(
                    modifier = Modifier
                        .shadow(20.dp, RoundedCornerShape(50.dp), clip = false,
                            ambientColor = NeonPurple.copy(alpha = 0.4f),
                            spotColor = NeonPurple.copy(alpha = 0.55f))
                        .clip(RoundedCornerShape(50.dp))
                        .background(fabGradient)
                        .clickable { navController.navigate(Screen.Add.createRoute()) }
                        .padding(horizontal = 26.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(22.dp))
                        Text("Guardar video", color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .shadow(20.dp, CircleShape, clip = false,
                            ambientColor = NeonPurple.copy(alpha = 0.4f),
                            spotColor = NeonPurple.copy(alpha = 0.55f))
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(fabGradient)
                        .clickable { navController.navigate(Screen.Add.createRoute()) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar",
                        tint = Color.White, modifier = Modifier.size(29.dp))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Header(
                videoCount = totalCount,
                onSettingsClick = { navController.navigate("settings") },
                onExportImportClick = { navController.navigate(Screen.ExportImport.route) }
            )

            SearchInput(query = searchQuery, onQueryChange = viewModel::onSearchChange)

            PlatformFilterRow(
                platformCounts = platformCounts,
                totalCount = totalCount,
                selectedPlatform = selectedPlatform,
                onSelect = viewModel::onPlatformSelect
            )

            VideoTypeFilterRow(
                videoTypeCounts = videoTypeCounts,
                selectedType = selectedVideoType,
                onSelect = viewModel::onVideoTypeSelect
            )

            when (val state = uiState) {
                is HomeUiState.Loading -> SkeletonList()

                is HomeUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is HomeUiState.Success -> {
                    AnimatedVisibility(
                        visible = state.videos.isEmpty(),
                        enter = fadeIn() + slideInVertically { it / 4 },
                        exit = fadeOut()
                    ) {
                        EmptyStateContent(
                            isSearching = searchQuery.isNotBlank(),
                            selectedPlatform = selectedPlatform
                        )
                    }
                    AnimatedVisibility(
                        visible = state.videos.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        VideoCarousel(
                            videos = state.videos,
                            onVideoClick = { navController.navigate(Screen.Detail.createRoute(it.id)) },
                            onVideoDelete = { deleteTarget = it }
                        )
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            videoTitle = target.title,
            onConfirm = {
                viewModel.deleteVideo(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

// ── Skeleton loading list ──────────────────────────────────────────────────

@Composable
private fun SkeletonList() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        repeat(3) {
            VideoCardSkeleton()
        }
    }
}

// ── Carousel ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VideoCarousel(
    videos: List<VideoEntry>,
    onVideoClick: (VideoEntry) -> Unit,
    onVideoDelete: (VideoEntry) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { videos.size })

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) { page ->
            VideoCard(
                video = videos[page],
                onClick = { onVideoClick(videos[page]) },
                onDelete = { onVideoDelete(videos[page]) }
            )
        }

        // ── Animated pill indicators ──────────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 6.dp, bottom = 100.dp)
        ) {
            if (videos.size <= 12) {
                repeat(videos.size) { idx ->
                    val active = pagerState.currentPage == idx
                    val pillWidth by animateDpAsState(
                        targetValue = if (active) 22.dp else 5.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pill_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(pillWidth)
                            .clip(CircleShape)
                            .background(
                                if (active) NeonPurple else OnDarkVariant.copy(alpha = 0.3f)
                            )
                    )
                }
            } else {
                Text(
                    text = "${pagerState.currentPage + 1} / ${videos.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnDarkVariant
                )
            }
        }
    }
}

// ── Header ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalTextApi::class)
@Composable
private fun Header(
    videoCount: Int,
    onSettingsClick: () -> Unit = {},
    onExportImportClick: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val titleGradient = Brush.linearGradient(colors = listOf(Color.White, Color.White.copy(alpha = 0.85f)))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(colors = listOf(GradientStart, GradientMid, GradientEnd))
            )
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        // ── Centered main content ──────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icono),
                contentDescription = "Save Video",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(130.dp)
            )

            Text(
                text = "Save Video",
                style = TextStyle(
                    brush = titleGradient,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp
                )
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    R.drawable.ic_tiktok,
                    R.drawable.ic_facebook,
                    R.drawable.ic_instagram,
                    R.drawable.ic_youtube
                ).forEach { iconRes ->
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = if (videoCount == 0) "Guarda tus videos favoritos"
                       else "$videoCount ${if (videoCount == 1) "video guardado" else "videos guardados"}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnDarkVariant,
                textAlign = TextAlign.Center
            )
        }

        // ── Settings button — top right ────────────────────────────────────
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Menú",
                    tint = if (menuExpanded) NeonPurple else NeonMint,
                    modifier = Modifier.size(26.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                offset = DpOffset(x = (-156).dp, y = 6.dp),
                shape = RoundedCornerShape(20.dp),
                containerColor = CardDark,
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.22f)),
                shadowElevation = 20.dp,
                modifier = Modifier.width(230.dp)
            ) {
                Spacer(Modifier.height(6.dp))
                MenuOption(
                    icon = Icons.Default.Handyman,
                    iconColor = NeonMint,
                    title = "Configuración",
                    subtitle = "APIs y ajustes",
                    onClick = { menuExpanded = false; onSettingsClick() }
                )
                Box(
                    Modifier
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DividerDark)
                )
                MenuOption(
                    icon = Icons.Default.ImportExport,
                    iconColor = NeonPurple,
                    title = "Exportar / Cargar",
                    subtitle = "Respaldar tu lista",
                    onClick = { menuExpanded = false; onExportImportClick() }
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

// ── Platform filter chips ──────────────────────────────────────────────────

@Composable
private fun PlatformFilterRow(
    platformCounts: Map<VideoPlatform, Int>,
    totalCount: Int,
    selectedPlatform: VideoPlatform?,
    onSelect: (VideoPlatform?) -> Unit
) {
    if (totalCount == 0) return

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        item {
            PlatformChip(
                label = "Todos",
                count = totalCount,
                isSelected = selectedPlatform == null,
                color = NeonPurple,
                iconRes = null,
                onClick = { onSelect(null) }
            )
        }
        val platformOrder = listOf(
            VideoPlatform.INSTAGRAM, VideoPlatform.FACEBOOK,
            VideoPlatform.TIKTOK, VideoPlatform.YOUTUBE, VideoPlatform.UNKNOWN
        )
        items(platformOrder.filter { platformCounts.containsKey(it) }) { platform ->
            PlatformChip(
                label = if (platform == VideoPlatform.UNKNOWN) "Otro" else platform.displayName,
                count = platformCounts[platform] ?: 0,
                isSelected = selectedPlatform == platform,
                color = platformColor(platform),
                iconRes = platformIconRes(platform),
                onClick = { onSelect(platform) }
            )
        }
    }
}

@Composable
private fun PlatformChip(
    label: String,
    count: Int,
    isSelected: Boolean,
    color: Color,
    iconRes: Int?,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) color.copy(alpha = 0.16f) else CardDark
    val borderColor = if (isSelected) color else DividerDark
    val textColor = if (isSelected) color else OnDarkVariant

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                colorFilter = if (isSelected) null else ColorFilter.tint(OnDarkVariant)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) color.copy(alpha = 0.22f) else DividerDark)
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) color else OnDarkVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ── Video type filter row ──────────────────────────────────────────────────

@Composable
private fun VideoTypeFilterRow(
    videoTypeCounts: Map<VideoType, Int>,
    selectedType: VideoType?,
    onSelect: (VideoType?) -> Unit
) {
    // Only show if there are at least 2 distinct types
    val visible = videoTypeCounts.size >= 2

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Column {
            // Divider label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(12.dp)
                        .background(NeonAmber, RoundedCornerShape(2.dp))
                )
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonAmber,
                    fontWeight = FontWeight.SemiBold
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                // "Todas" chip
                item {
                    VideoTypeChip(
                        label = "Todas",
                        count = videoTypeCounts.values.sum(),
                        isSelected = selectedType == null,
                        onClick = { onSelect(null) }
                    )
                }

                // One chip per type present, in the order defined in the enum
                val orderedTypes = VideoType.entries.filter { videoTypeCounts.containsKey(it) }
                items(orderedTypes) { type ->
                    VideoTypeChip(
                        label = type.displayName,
                        count = videoTypeCounts[type] ?: 0,
                        isSelected = selectedType == type,
                        onClick = { onSelect(type) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoTypeChip(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor     = if (isSelected) NeonAmber.copy(alpha = 0.16f) else CardDarker
    val borderColor = if (isSelected) NeonAmber else DividerDark
    val textColor   = if (isSelected) NeonAmber else OnDarkVariant

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) NeonAmber.copy(alpha = 0.22f) else DividerDark)
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) NeonAmber else OnDarkVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ── Search ─────────────────────────────────────────────────────────────────

@Composable
private fun SearchInput(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Buscar videos…", color = OnDarkVariant) },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null, tint = OnDarkVariant, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = OnDarkVariant, modifier = Modifier.size(18.dp))
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonPurple,
            unfocusedBorderColor = DividerDark,
            focusedTextColor = OnDark,
            unfocusedTextColor = OnDark,
            cursorColor = NeonPurple,
            focusedContainerColor = CardDark,
            unfocusedContainerColor = CardDark
        )
    )
}

// ── Empty state ────────────────────────────────────────────────────────────

@Composable
private fun EmptyStateContent(isSearching: Boolean, selectedPlatform: VideoPlatform?) {
    val iconRes: Int? = when {
        isSearching -> null
        selectedPlatform == VideoPlatform.INSTAGRAM -> R.drawable.ic_instagram
        selectedPlatform == VideoPlatform.FACEBOOK  -> R.drawable.ic_facebook
        selectedPlatform == VideoPlatform.TIKTOK    -> R.drawable.ic_tiktok
        selectedPlatform == VideoPlatform.YOUTUBE   -> R.drawable.ic_youtube
        else -> null
    }
    val title = when {
        isSearching -> "Sin resultados"
        selectedPlatform != null ->
            "Sin videos de ${if (selectedPlatform == VideoPlatform.UNKNOWN) "otras plataformas" else selectedPlatform.displayName}"
        else -> "Sin videos guardados"
    }
    val subtitle = when {
        isSearching -> "No hay videos que coincidan con tu búsqueda"
        selectedPlatform != null -> "Guarda un video de esta plataforma tocando +"
        else -> "Toca + para guardar tu primer video de Facebook, Instagram, TikTok o YouTube"
    }
    val accentColor = when (selectedPlatform) {
        null -> NeonPurple
        else -> platformColor(selectedPlatform)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Icon in colored circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(accentColor.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (iconRes != null) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Search else Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnDark
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = OnDarkVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Menu option item ───────────────────────────────────────────────────────

@Composable
private fun MenuOption(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconColor.copy(alpha = 0.13f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, color = OnDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = OnDarkVariant, fontSize = 11.sp)
        }
    }
}
