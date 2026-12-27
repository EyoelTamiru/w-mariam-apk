package com.wudase.mariam.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = MdPrimary,
    onPrimary = MdSurface,
    primaryContainer = MdPrimaryContainer,
    surface = MdSurface,
    surfaceContainer = MdSurfaceContainer,
    onSurface = MdOnSurface,
    secondary = Gold,
)

private val DarkColors = darkColorScheme(
    primary = MdPrimaryDark,
    onPrimary = MdPrimaryContainerDark,
    primaryContainer = MdPrimaryContainerDark,
    surface = MdSurfaceDark,
    surfaceContainer = MdSurfaceContainerDark,
    onSurface = MdOnSurfaceDark,
    secondary = Gold,
)

@Composable
fun WudaseMariamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
