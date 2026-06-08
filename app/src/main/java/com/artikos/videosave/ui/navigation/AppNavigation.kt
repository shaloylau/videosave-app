package com.artikos.videosave.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.artikos.videosave.ui.screen.add.AddVideoScreen
import com.artikos.videosave.ui.screen.detail.DetailScreen
import com.artikos.videosave.ui.screen.home.HomeScreen
import com.artikos.videosave.ui.screen.player.PlayerScreen
import com.artikos.videosave.ui.screen.settings.ExportImportScreen
import com.artikos.videosave.ui.screen.settings.SettingsScreen
import com.artikos.videosave.ui.screen.splash.SplashScreen

@Composable
fun AppNavigation(initialSharedUrl: String? = null) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                navController = navController,
                initialSharedUrl = initialSharedUrl
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(
            route = Screen.Add.route,
            arguments = listOf(
                navArgument(Screen.Add.ARG_SHARED_URL) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            AddVideoScreen(navController = navController)
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument(Screen.Detail.ARG_VIDEO_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            DetailScreen(
                navController = navController,
                videoId = backStackEntry.arguments?.getString(Screen.Detail.ARG_VIDEO_ID) ?: ""
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument(Screen.Player.ARG_ENCODED_URL) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            PlayerScreen(
                encodedUrl = backStackEntry.arguments?.getString(Screen.Player.ARG_ENCODED_URL) ?: ""
            )
        }

        composable("settings") {
            SettingsScreen(navController = navController)
        }

        composable(Screen.ExportImport.route) {
            ExportImportScreen(navController = navController)
        }
    }
}
