package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandRed,
    secondary = BrandAccentBlue,
    tertiary = BrandAccentPurple,
    background = Color(0xFF121214),
    surface = Color(0xFF1B1B1F),
    onPrimary = Color.White,
    onSecondary = Color(0xFF1B1B1F),
    onTertiary = Color(0xFF1B1B1F),
    onBackground = Color(0xFFFDFCFB),
    onSurface = Color(0xFFFDFCFB),
    surfaceVariant = Color(0xFF2C2C30),
    onSurfaceVariant = Color(0xFFE0E0E2)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandRed,
    secondary = BrandAccentBlue,
    tertiary = BrandAccentPurple,
    background = BrandPaperBg,
    surface = BrandWhite,
    onPrimary = Color.White,
    onSecondary = BrandDarkNeutral,
    onTertiary = BrandDarkNeutral,
    onBackground = BrandDarkNeutral,
    onSurface = BrandDarkNeutral,
    surfaceVariant = BrandLightMuted,
    onSurfaceVariant = BrandDarkNeutral
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic coloring to enforce strict brand design consistency
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
