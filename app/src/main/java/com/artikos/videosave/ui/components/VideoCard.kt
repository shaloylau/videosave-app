package com.artikos.videosave.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.artikos.videosave.R
import com.artikos.videosave.core.util.toFormattedDate
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.ui.theme.CardDark
import com.artikos.videosave.ui.theme.DividerDark
import com.artikos.videosave.ui.theme.NeonAmber
import com.artikos.videosave.ui.theme.NeonMint
import com.artikos.videosave.ui.theme.NeonPink
import com.artikos.videosave.ui.theme.NeonPurple
import com.artikos.videosave.ui.theme.OnDark
import com.artikos.videosave.ui.theme.OnDarkVariant
import java.net.URI

@Composable
fun VideoCard(
    video: VideoEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale",
        finishedListener = { isPressed = false }
    )

    val platformColor = platformColor(video.platform)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            platformColor.copy(alpha = 0.7f),
            platformColor.copy(alpha = 0.2f),
            platformColor.copy(alpha = 0.0f)
        )
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = borderBrush
        )
    ) {
        // ── Thumbnail ──────────────────────────────────────────────────────
        Box {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(video.thumbnailUrl)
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

            // Gradient overlay — richer glassmorphism multi-stop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.35f to Color(0x1A0A0A12),
                                0.65f to Color(0x660A0A1E),
                                1.0f to Color(0xF50A0A16)
                            )
                        )
                    )
            )

            // Play button — frosted glass with glow ring
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(52.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0x99000000),
                                Color(0x55000000)
                            )
                        ),
                        CircleShape
                    )
                    .then(
                        Modifier.background(
                            Color.Transparent,
                            CircleShape
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow ring
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.Transparent, CircleShape)
                        .then(
                            Modifier.background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        NeonPurple.copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                        )
                )
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Platform brand icon — top-left pill
            val iconRes = platformIconRes(video.platform)
            if (iconRes != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xDD000000),
                                    Color(0xBB000000)
                                )
                            ),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = video.platform.displayName,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Platform label — bottom-right with platform color accent
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xCC000000),
                                Color(0xAA000000)
                            )
                        ),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = video.platform.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = platformColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        // ── Text area ──────────────────────────────────────────────────────
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = OnDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 20.sp
                    )
                    if (video.authorName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = video.authorName,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonPurple,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Video type badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonAmber.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = video.videoType.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAmber,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .background(OnDarkVariant.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                        )
                        Text(
                            text = video.savedAt.toFormattedDate(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkVariant
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkVariant
                        )
                        Text(
                            text = video.url.toShortHost(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkVariant.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Delete button — 44dp touch target with icon centered in 34dp visual area
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(44.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(NeonPink.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = NeonPink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // AI summary preview badge — shown when summary is available
            if (video.aiSummary.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonMint.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier
                            .size(13.dp)
                            .padding(top = 1.dp)
                    )
                    Text(
                        text = video.aiSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonMint.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// ── Helpers ────────────────────────────────────────────────────────────────

fun platformColor(platform: VideoPlatform): Color = when (platform) {
    VideoPlatform.INSTAGRAM -> Color(0xFFE1306C)
    VideoPlatform.FACEBOOK  -> Color(0xFF1877F2)
    VideoPlatform.TIKTOK    -> Color(0xFFDDDDDD)
    VideoPlatform.YOUTUBE   -> Color(0xFFFF0000)
    VideoPlatform.UNKNOWN   -> Color(0xFF8888B0)
}

@DrawableRes
fun platformIconRes(platform: VideoPlatform): Int? = when (platform) {
    VideoPlatform.INSTAGRAM -> R.drawable.ic_instagram
    VideoPlatform.FACEBOOK  -> R.drawable.ic_facebook
    VideoPlatform.TIKTOK    -> R.drawable.ic_tiktok
    VideoPlatform.YOUTUBE   -> R.drawable.ic_youtube
    VideoPlatform.UNKNOWN   -> null
}

private fun String.toShortHost(): String = try {
    val host = URI(this).host ?: this
    host.removePrefix("www.")
} catch (_: Exception) {
    this
}
