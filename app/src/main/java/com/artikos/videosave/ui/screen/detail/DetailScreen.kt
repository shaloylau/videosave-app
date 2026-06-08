package com.artikos.videosave.ui.screen.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import com.artikos.videosave.domain.model.VideoPlatform
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.artikos.videosave.R
import com.artikos.videosave.core.util.toFormattedDate
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.artikos.videosave.ui.components.ConfirmDeleteDialog
import com.artikos.videosave.ui.components.LoadingOverlay
import com.artikos.videosave.ui.components.PlatformBadge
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
import com.artikos.videosave.ui.theme.OnDarkVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.io.File
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.VideoView
import android.widget.MediaController
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.ui.screen.settings.getRapidApiKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(navController: NavController, videoId: String) {
    val viewModel: DetailViewModel = hiltViewModel()
    val video by viewModel.video.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(videoId) { viewModel.loadVideo(videoId) }

    Scaffold(
        containerColor = DeepNavy,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detalle", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = NeonMint)
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(Color(0x22FF6584), CircleShape)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        val currentVideo = video
        if (currentVideo == null) {
            LoadingOverlay(modifier = Modifier.padding(innerPadding), message = "Cargando video…")
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                Box {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(currentVideo.thumbnailUrl)
                            .crossfade(true)
                            .placeholder(R.drawable.ic_video_placeholder)
                            .error(R.drawable.ic_video_placeholder)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DeepNavy),
                                    startY = 100f
                                )
                            )
                    )
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Platform badge
                        val iconRes = platformIconRes(currentVideo.platform)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    platformColor(currentVideo.platform).copy(alpha = 0.12f)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = currentVideo.platform.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = platformColor(currentVideo.platform),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Video type badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonAmber.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentVideo.videoType.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = currentVideo.savedAt.toFormattedDate(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = currentVideo.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    if (currentVideo.authorName.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = currentVideo.authorName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonPurple,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // URL origin card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardDark)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Link,
                            contentDescription = null,
                            tint = OnDarkVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = currentVideo.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(currentVideo.url))
                                scope.launch { snackbarHostState.showSnackbar("URL copiada") }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copiar URL",
                                tint = NeonMint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(currentVideo.url))
                                )
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.OpenInBrowser,
                                contentDescription = "Abrir en navegador",
                                tint = NeonPurple,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    if (currentVideo.userNote.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(CardDarker)
                                .then(
                                    Modifier.border(
                                        androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            NeonMint.copy(alpha = 0.2f)
                                        ),
                                        RoundedCornerShape(18.dp)
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(NeonMint, CircleShape)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Descripción",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonMint
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = currentVideo.userNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(currentVideo.url))
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Reproducir Video", fontWeight = FontWeight.Bold)
                    }

                    // Botón de descarga solo para TikTok, Instagram y YouTube
                    val isTikTok = currentVideo.platform == VideoPlatform.TIKTOK
                    val isYouTube = currentVideo.platform == VideoPlatform.YOUTUBE
                    val isInstagram = currentVideo.platform == VideoPlatform.INSTAGRAM
                    val isFacebook = currentVideo.platform == VideoPlatform.FACEBOOK
                    if (isTikTok || isYouTube || isInstagram || isFacebook) {
                        val safeTitle = currentVideo.title.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(50)
                        val localFile = File(
                            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                            "$safeTitle.mp4"
                        )
                        var isDownloading by remember { mutableStateOf(false) }
                        var downloadProgress by remember { mutableStateOf(0f) }
                        var isAlreadyDownloaded by remember { mutableStateOf(localFile.exists() && localFile.length() > 0) }
                        var showVideoPlayer by remember { mutableStateOf(false) }

                        // Reproductor local a pantalla completa
                        if (showVideoPlayer) {
                            Dialog(
                                onDismissRequest = { showVideoPlayer = false },
                                properties = DialogProperties(usePlatformDefaultWidth = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black)
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            VideoView(ctx).apply {
                                                val mc = MediaController(ctx)
                                                mc.setAnchorView(this)
                                                setMediaController(mc)
                                                setVideoURI(Uri.fromFile(localFile))
                                                setOnPreparedListener { mp ->
                                                    mp.isLooping = false
                                                    start()
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Botón cerrar
                                    IconButton(
                                        onClick = { showVideoPlayer = false },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Cerrar",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (isAlreadyDownloaded) {
                                    showVideoPlayer = true
                                } else {
                                    isDownloading = true
                                    downloadProgress = 0f
                                    scope.launch {
                                        try {
                                            val downloadUrl = withContext(Dispatchers.IO) {
                                                val rapidApiKey = getRapidApiKey(context).ifBlank { "fd9aed8166msh1ff2aba4a9dd275p1d9b4ajsnffbcee6905e3" }
                                                when {
                                                    isTikTok -> {
                                                        val apiUrl = "https://www.tikwm.com/api/?url=${Uri.encode(currentVideo.url)}"
                                                        val connection = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                                        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                                                        connection.requestMethod = "GET"
                                                        connection.connectTimeout = 10000
                                                        connection.readTimeout = 10000
                                                        connection.connect()
                                                        val response = connection.inputStream.bufferedReader().readText()
                                                        android.util.Log.d("DownloadDebug", "TikTok response: $response")
                                                        Regex("\"play\":\"(.*?)\"").find(response)?.groupValues?.get(1)?.replace("\\/", "/")
                                                    }
                                                    isInstagram -> {
                                                        val apiUrl = "https://instagram-reels-downloader-api.p.rapidapi.com/download?url=${Uri.encode(currentVideo.url)}"
                                                        val connection = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                                        connection.requestMethod = "GET"
                                                        connection.setRequestProperty("x-rapidapi-host", "instagram-reels-downloader-api.p.rapidapi.com")
                                                        connection.setRequestProperty("x-rapidapi-key", rapidApiKey)
                                                        connection.setRequestProperty("Content-Type", "application/json")
                                                        connection.connectTimeout = 15000
                                                        connection.readTimeout = 15000
                                                        connection.connect()
                                                        val code = connection.responseCode
                                                        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                                                        val response = stream.bufferedReader().readText()
                                                        android.util.Log.d("DownloadDebug", "Instagram ReelsAPI ($code): $response")
                                                        Regex("\"(https://[^\"]*(?:fbcdn|cdninstagram)[^\"]*video[^\"]*?)\"").find(response)
                                                            ?.groupValues?.get(1)?.replace("\\/", "/")
                                                            ?: Regex("\"(https://[^\"]*(?:fbcdn|cdninstagram)[^\"]*\\.mp4[^\"]*?)\"").find(response)
                                                                ?.groupValues?.get(1)?.replace("\\/", "/")
                                                    }
                                                    isFacebook -> {
                                                        val apiUrl = "https://social-download-all-in-one.p.rapidapi.com/v1/social/autolink"
                                                        val c = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                                        c.requestMethod = "POST"
                                                        c.doOutput = true
                                                        c.setRequestProperty("x-rapidapi-host", "social-download-all-in-one.p.rapidapi.com")
                                                        c.setRequestProperty("x-rapidapi-key", rapidApiKey)
                                                        c.setRequestProperty("Content-Type", "application/json")
                                                        c.connectTimeout = 20000
                                                        c.readTimeout = 20000
                                                        c.connect()
                                                        c.outputStream.bufferedWriter().use { it.write("{\"url\":\"${currentVideo.url}\"}") }
                                                        val code = c.responseCode
                                                        val response = (if (code in 200..299) c.inputStream else c.errorStream).bufferedReader().readText()
                                                        android.util.Log.d("DownloadDebug", "Facebook SocialAll ($code): ${response.take(800)}")
                                                        val clean = response.replace("\\/", "/")
                                                        Regex("\"url\":\"(https://[^\"]*fbcdn[^\"]+)\"").find(clean)?.groupValues?.get(1)
                                                            ?: Regex("\"hd\":\"(https://[^\"]+)\"").find(clean)?.groupValues?.get(1)
                                                            ?: Regex("\"sd\":\"(https://[^\"]+)\"").find(clean)?.groupValues?.get(1)
                                                            ?: Regex("\"(https://[^\"]*\\.mp4[^\"]*?)\"").find(clean)?.groupValues?.get(1)
                                                    }
                                                    else -> {
                                                        val vidId = Regex("(?:v=|youtu\\.be/)([\\w-]{11})").find(currentVideo.url)?.groupValues?.get(1) ?: ""
                                                        val apiUrl = "https://ytstream-download-youtube-videos.p.rapidapi.com/dl?id=$vidId"
                                                        val connection = java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection
                                                        connection.requestMethod = "GET"
                                                        connection.setRequestProperty("x-rapidapi-host", "ytstream-download-youtube-videos.p.rapidapi.com")
                                                        connection.setRequestProperty("x-rapidapi-key", rapidApiKey)
                                                        connection.connectTimeout = 15000
                                                        connection.readTimeout = 15000
                                                        connection.connect()
                                                        val code = connection.responseCode
                                                        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                                                        val response = stream.bufferedReader().readText()
                                                        android.util.Log.d("DownloadDebug", "YouTube YTStream ($code): ${response.take(800)}")
                                                        val cleanResponse = response.replace("\\/", "/")
                                                        Regex("\"url\":\"(https://[^\"]*googlevideo[^\"]+)\"").find(cleanResponse)?.groupValues?.get(1)
                                                    }
                                                }
                                            }
                                            if (!downloadUrl.isNullOrBlank()) {
                                                // Descarga manual con progreso
                                                withContext(Dispatchers.IO) {
                                                    val conn = java.net.URL(downloadUrl).openConnection() as java.net.HttpURLConnection
                                                    conn.connect()
                                                    val total = conn.contentLengthLong
                                                    val input = conn.inputStream
                                                    val output = localFile.outputStream()
                                                    val buffer = ByteArray(8192)
                                                    var downloaded = 0L
                                                    var read: Int
                                                    while (input.read(buffer).also { read = it } != -1) {
                                                        output.write(buffer, 0, read)
                                                        downloaded += read
                                                        if (total > 0) {
                                                            val progress = downloaded.toFloat() / total.toFloat()
                                                            withContext(Dispatchers.Main) { downloadProgress = progress }
                                                        }
                                                    }
                                                    output.flush()
                                                    output.close()
                                                    input.close()
                                                }
                                                isAlreadyDownloaded = true
                                                snackbarHostState.showSnackbar("✅ Descarga completada")
                                            } else {
                                                snackbarHostState.showSnackbar("❌ No se pudo obtener el video")
                                            }
                                        } catch (e: Exception) {
                                            localFile.delete()
                                            val msg = "${e.javaClass.simpleName}: ${e.message}"
                                            android.util.Log.e("DownloadDebug", "FULL ERROR: $msg", e)
                                            snackbarHostState.showSnackbar("❌ $msg")
                                        } finally {
                                            isDownloading = false
                                            downloadProgress = 0f
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !isDownloading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAlreadyDownloaded) NeonPurple else NeonMint.copy(alpha = 0.85f)
                            )
                        ) {
                            if (isDownloading) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Descargando...", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { downloadProgress },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.3f)
                                    )
                                }
                            } else {
                                Icon(
                                    if (isAlreadyDownloaded) Icons.Default.PlayArrow else Icons.Default.Download,
                                    contentDescription = null,
                                    tint = if (isAlreadyDownloaded) Color.White else Color.Black
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (isAlreadyDownloaded) "Reproducir Video Local" else "Descargar Video",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAlreadyDownloaded) Color.White else Color.Black
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(32.dp))
                }
            } // Column
            } // AnimatedVisibility
        }
    }

    if (showEditDialog && video != null) {
        val v = video!!
        var editTitle by remember { mutableStateOf(v.title) }
        var editNote by remember { mutableStateOf(v.userNote) }
        var editType by remember { mutableStateOf(v.videoType) }
        var typeMenuExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CardDarker,
            title = { Text("Editar video", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Título", color = OnDarkVariant) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editNote,
                        onValueChange = { editNote = it },
                        label = { Text("Descripción", color = OnDarkVariant) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box {
                        OutlinedTextField(
                            value = editType.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría", color = OnDarkVariant) },
                            trailingIcon = {
                                IconButton(onClick = { typeMenuExpanded = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = NeonMint, modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = typeMenuExpanded,
                            onDismissRequest = { typeMenuExpanded = false }
                        ) {
                            VideoType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName) },
                                    onClick = { editType = type; typeMenuExpanded = false }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateVideo(editTitle, editNote, editType)
                    showEditDialog = false
                }) {
                    Text("Guardar", color = NeonMint, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar", color = OnDarkVariant)
                }
            }
        )
    }

    if (showDeleteDialog && video != null) {
        ConfirmDeleteDialog(
            videoTitle = video!!.title,
            onConfirm = {
                viewModel.deleteVideo(videoId) { navController.popBackStack() }
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
