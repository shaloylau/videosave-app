package com.artikos.videosave.ui.screen.splash

import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
                    setOnCompletionListener {
                        navigateAway()
                    }
                    setOnErrorListener { _, _, _ ->
                        navigateAway()
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
