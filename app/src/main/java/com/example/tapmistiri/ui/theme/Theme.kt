package com.example.tapmistiri.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceWhite,
    secondary = SecondaryGray,
    onSecondary = SurfaceWhite,
    background = SurfaceWhite,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    outline = BorderGray,
    surfaceVariant = SurfaceWhite,
    onSurfaceVariant = TextDark
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceWhite,
    secondary = SecondaryGray,
    onSecondary = SurfaceWhite,
    background = SurfaceWhite,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    outline = BorderGray
)

@Composable
fun TapMistiriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled as requested
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
