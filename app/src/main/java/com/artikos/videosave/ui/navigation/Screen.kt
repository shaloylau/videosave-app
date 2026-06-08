package com.artikos.videosave.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {

    object Splash : Screen("splash")

    object Home : Screen("home")

    object Add : Screen("add?sharedUrl={sharedUrl}") {
        const val ARG_SHARED_URL = "sharedUrl"
        fun createRoute(sharedUrl: String? = null) =
            if (sharedUrl != null) "add?sharedUrl=${Uri.encode(sharedUrl)}" else "add"
    }

    object Detail : Screen("detail/{videoId}") {
        const val ARG_VIDEO_ID = "videoId"
        fun createRoute(videoId: String) = "detail/$videoId"
    }

    object Player : Screen("player/{encodedUrl}") {
        const val ARG_ENCODED_URL = "encodedUrl"
        fun createRoute(url: String) = "player/${Uri.encode(url)}"
    }

    object ExportImport : Screen("export_import")
}
