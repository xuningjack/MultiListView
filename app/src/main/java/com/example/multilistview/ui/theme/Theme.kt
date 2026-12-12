package com.example.multilistview.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object LinkageColors {
    val accent = Color(0xFF3399FF)
    private val selectedLight = Color(0xFFE7DDDE)
    private val selectedDark = Color(0xFF3A3436)
    private val sidebarLight = Color(0xFF635952)
    private val sidebarDark = Color(0xFFD6D3D1)

    @Composable
    fun selected(): Color = if (isSystemInDarkTheme()) selectedDark else selectedLight

    @Composable
    fun sidebar(): Color = if (isSystemInDarkTheme()) sidebarDark else sidebarLight
}

private val LightColors = lightColorScheme(
    primary = LinkageColors.accent,
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFEEF1F4),
    onSurfaceVariant = Color(0xFF635952),
    outlineVariant = Color(0xFFE4E0DC),
)

private val DarkColors = darkColorScheme(
    primary = LinkageColors.accent,
    onPrimary = Color.White,
    background = Color(0xFF121417),
    surface = Color(0xFF121417),
    onSurface = Color(0xFFF5F5F4),
    surfaceVariant = Color(0xFF2A2E33),
    onSurfaceVariant = Color(0xFFD6D3D1),
    outlineVariant = Color(0xFF3A3F44),
)

@Composable
fun MultiListViewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = Typography(),
        content = content,
    )
}
