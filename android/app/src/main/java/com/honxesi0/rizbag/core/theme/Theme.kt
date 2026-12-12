package com.honxesi0.rizbag.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VentworksColorScheme = darkColorScheme(
    primary = Magma,
    onPrimary = TextPrimary,
    primaryContainer = MagmaLight,
    onPrimaryContainer = Obsidian,
    secondary = Coolant,
    onSecondary = Obsidian,
    secondaryContainer = PanelDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = Mint,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = TextPrimary,
    surface = Basalt,
    onSurface = TextPrimary,
    surfaceVariant = ChamberSurface,
    onSurfaceVariant = TextSecondary,
    error = CriticalRed,
    onError = TextPrimary,
    outline = TextTertiary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VentworksColorScheme,
        typography = AppTypography,
        content = content
    )
}
