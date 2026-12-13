package com.mnsportstv.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MnColors {
    val Background = Color(0xFF090E1A)
    val Surface = Color(0xFF131C31)
    val SurfaceFocused = Color(0xFF1B2947)
    val SurfaceMuted = Color(0xFF0E1525)
    val BorderSubtle = Color(0xFF243352)
    val FocusGold = Color(0xFFFFC62F)
    val LiveRed = Color(0xFFEF4444)
    val LiveRedBg = Color(0xFF3F1218)
    val TvBadgeBg = Color(0xFF16324F)
    val TvBadgeBorder = Color(0xFF38BDF8)
    val TvBadgeText = Color(0xFFBAE6FD)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val SuccessGreen = Color(0xFF4ADE80)
}

private val MnDarkColorScheme = darkColorScheme(
    primary = MnColors.FocusGold,
    onPrimary = Color(0xFF090E1A),
    secondary = MnColors.TvBadgeBorder,
    onSecondary = Color(0xFF090E1A),
    background = MnColors.Background,
    onBackground = MnColors.TextPrimary,
    surface = MnColors.Surface,
    onSurface = MnColors.TextPrimary,
    surfaceVariant = MnColors.SurfaceMuted,
    onSurfaceVariant = MnColors.TextSecondary,
    error = MnColors.LiveRed
)

@Composable
fun MnSportsTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MnDarkColorScheme,
        content = content
    )
}
