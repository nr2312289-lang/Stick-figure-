package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StickBrawlColorScheme = darkColorScheme(
    primary = P1Blue,
    onPrimary = TextPrimary,
    secondary = P2Red,
    onSecondary = TextPrimary,
    tertiary = ArcadeGold,
    onTertiary = ArenaDeepNight,
    background = ArenaDeepNight,
    onBackground = TextPrimary,
    surface = ArenaSurface,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = ArenaBorder
)

@Composable
fun StickBrawlTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StickBrawlColorScheme,
        typography = Typography,
        content = content
    )
}
