package com.artikos.videosave

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.artikos.videosave.ui.navigation.AppNavigation
import com.artikos.videosave.ui.theme.VideoSaveTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedUrl: String? = if (intent?.action == Intent.ACTION_SEND &&
            intent.type == "text/plain"
        ) {
            intent.getStringExtra(Intent.EXTRA_TEXT)
                ?.trim()
                ?.let { extractUrl(it) }
        } else null

        setContent {
            VideoSaveTheme {
                AppNavigation(initialSharedUrl = sharedUrl)
            }
        }
    }

    // Extrae la URL de un texto que puede contener texto adicional (ej: "Mira este video: https://...")
    private fun extractUrl(text: String): String {
        val urlRegex = Regex("""https?://\S+""")
        return urlRegex.find(text)?.value ?: text
    }
}
