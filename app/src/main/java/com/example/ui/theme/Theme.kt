package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CapCutColorScheme = darkColorScheme(
    primary = CapCutCyan,
    onPrimary = Color(0xFF001F24),
    primaryContainer = Color(0xFF004D56),
    onPrimaryContainer = CapCutCyan,
    secondary = CapCutPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF321A6E),
    onSecondaryContainer = Color(0xFFEADBFF),
    tertiary = CapCutPink,
    onTertiary = Color.White,
    background = CapCutBackground,
    onBackground = CapCutTextPrimary,
    surface = CapCutSurface,
    onSurface = CapCutTextPrimary,
    surfaceVariant = CapCutSurfaceVariant,
    onSurfaceVariant = CapCutTextSecondary,
    outline = CapCutBorder,
    error = CapCutRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // CapCut is always a sleek studio dark theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CapCutColorScheme,
        typography = Typography,
        content = content
    )
}
