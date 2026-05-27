package com.example.sqlite.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    secondary = Violet,
    onSecondary = Color.White,
    tertiary = Magenta,
    background = Cloud,
    onBackground = Ink,
    surface = SurfaceLight,
    onSurface = Ink,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF5A5A72),
    error = Danger,
    outline = Color(0xFFD2D2E4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DA0FF),
    onPrimary = Ink,
    secondary = Violet,
    tertiary = Magenta,
    background = Ink,
    onBackground = Cloud,
    surface = InkSoft,
    onSurface = Cloud,
    surfaceVariant = Color(0xFF2A2945),
    onSurfaceVariant = Color(0xFFB7B7CE),
    error = Danger
)

@Composable
fun SQLiteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Identidad de marca propia (sin dynamic color).
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
