package com.artikos.videosave.ui.screen.splash

import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.artikos.videosave.ui.navigation.Screen

@Composable
fun SplashScreen(
    navController: NavController,
    initialSharedUrl: String? = null
) {
    val context = LocalContext.current

    fun navigateAway() {
        val route = if (initialSharedUrl != null) {
            Screen.Add.createRoute(initialSharedUrl)
        } else {
            Screen.Home.route
        }
        navController.navigate(route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    val videoUri = android.net.Uri.parse(
                        "android.resource://${ctx.packageName}/raw/intro"
                    )
                    setVideoURI(videoUri)
                    setMediaController(null)
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        mp.setVideoScalingMode(
                            android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                        )
                        start()
                    }
                    setOnCompletionListener { navigateAway() }
                    setOnErrorListener { _, _, _ -> navigateAway(); true }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Botón Saltar — esquina inferior derecha, estilo moderno
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 110.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(Color.Black.copy(alpha = 0.40f))
                .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(50.dp))
                .clickable { navigateAway() }
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = "Saltar",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.8.sp
            )
            Icon(
                imageVector = Icons.Default.FastForward,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
