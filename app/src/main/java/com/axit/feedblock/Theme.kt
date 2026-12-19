package com.axit.feedblock

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object FbColors {
    val Background = Color(0xFF0F1124)
    val Surface = Color(0xFF181B34)
    val SurfaceHigh = Color(0xFF22264A)
    val Coral = Color(0xFFFF6B4A)
    val CoralSoft = Color(0xFF3A2230)
    val Periwinkle = Color(0xFF8D94E6)
    val Text = Color(0xFFE9ECFF)
    val TextMuted = Color(0xFFA3A8CF)
    val Good = Color(0xFF3DDC97)
    val GoodBg = Color(0xFF143128)
    val BadBg = Color(0xFF3A1E1C)
}

private val scheme = darkColorScheme(
    primary = FbColors.Coral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A2418),
    onPrimaryContainer = Color(0xFFFFDBD2),
    secondary = FbColors.Periwinkle,
    onSecondary = Color(0xFF0F1124),
    background = FbColors.Background,
    onBackground = FbColors.Text,
    surface = FbColors.Surface,
    onSurface = FbColors.Text,
    surfaceVariant = FbColors.SurfaceHigh,
    onSurfaceVariant = FbColors.TextMuted,
    outline = Color(0xFF3B4070),
    outlineVariant = Color(0xFF2A2E55),
    surfaceContainerLowest = FbColors.Background,
    surfaceContainerLow = FbColors.Surface,
    surfaceContainer = FbColors.Surface,
    surfaceContainerHigh = FbColors.SurfaceHigh,
    surfaceContainerHighest = Color(0xFF2C3160),
)

@Composable
fun FeedBlockTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}
