package com.sednuzo8.qedcun.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PalaceColorScheme = darkColorScheme(
    primary = PrimaryGold,
    onPrimary = OnGold,
    primaryContainer = PalaceSurfaceWarm,
    onPrimaryContainer = SecondaryGold,
    secondary = SecondaryGold,
    onSecondary = OnGold,
    secondaryContainer = PalaceSurfaceAlt,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentJade,
    onTertiary = OnGold,
    background = PalaceBlack,
    onBackground = TextPrimary,
    surface = PalaceSurface,
    onSurface = TextPrimary,
    surfaceVariant = PalaceSurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = Brass,
    outlineVariant = BrassEdge,
    error = AccentCrimson,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PalaceColorScheme,
        typography = AppTypography,
        content = content
    )
}
