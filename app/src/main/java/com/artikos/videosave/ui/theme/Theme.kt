package com.artikos.videosave.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = VideoSavePrimary,
    onPrimary = VideoSaveOnPrimary,
    primaryContainer = VideoSavePrimaryContainer,
    onPrimaryContainer = VideoSaveOnPrimaryContainer,
    secondary = VideoSaveSecondary,
    onSecondary = VideoSaveOnSecondary,
    secondaryContainer = VideoSaveSecondaryContainer,
    background = VideoSaveBackground,
    onBackground = VideoSaveOnBackground,
    surface = VideoSaveSurface,
    onSurface = VideoSaveOnSurface,
    surfaceVariant = VideoSaveSurfaceVariant,
    onSurfaceVariant = VideoSaveOnSurfaceVariant,
    error = VideoSaveError
)

private val DarkColorScheme = darkColorScheme(
    primary = VideoSavePrimaryDark,
    onPrimary = VideoSaveOnPrimaryDark,
    primaryContainer = VideoSavePrimaryContainerDark,
    onPrimaryContainer = VideoSaveOnPrimaryContainerDark,
    secondary = VideoSaveSecondaryDark,
    background = VideoSaveBackgroundDark,
    onBackground = VideoSaveOnBackgroundDark,
    surface = VideoSaveSurfaceDark,
    onSurface = VideoSaveOnSurfaceDark,
    surfaceVariant = VideoSaveSurfaceVariantDark,
    onSurfaceVariant = VideoSaveOnSurfaceVariantDark,
    error = VideoSaveErrorDark
)

@Composable
fun VideoSaveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
