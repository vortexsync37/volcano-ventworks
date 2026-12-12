package com.honxesi0.rizbag.core.theme

import androidx.compose.ui.graphics.Color

val Obsidian = Color(0xFF0A0A0F)
val Basalt = Color(0xFF12121F)
val ChamberSurface = Color(0xFF1A1A2E)
val PanelDeep = Color(0xFF16213E)

val Magma = Color(0xFFFF4D1C)
val MagmaLight = Color(0xFFFF8A3D)
val Coolant = Color(0xFF00F5FF)
val Mint = Color(0xFF7FE8C5)
val AmberWarn = Color(0xFFFFB020)
val CriticalRed = Color(0xFFFF1744)

val TextPrimary = Color(0xFFF2F6FF)
val TextSecondary = Color(0xFFA7B0C8)
val TextTertiary = Color(0xFF6B7392)

fun heatRamp(ratio: Float): Color = when {
    ratio < 0.35f -> Coolant
    ratio < 0.60f -> Mint
    ratio < 0.80f -> AmberWarn
    ratio < 0.95f -> Magma
    else -> CriticalRed
}
