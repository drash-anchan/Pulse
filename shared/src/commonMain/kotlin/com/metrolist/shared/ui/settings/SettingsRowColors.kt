package com.metrolist.shared.ui.settings

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.vegaLiquidGlassTokens

fun ColorScheme.settingsRowContainerColor(pressed: Boolean = false): Color {
    if (Settings.shared.vegaLiquidGlass) {
        val isDark = (surface.red * 0.299f + surface.green * 0.587f + surface.blue * 0.114f) < 0.5f
        val tokens = vegaLiquidGlassTokens(isDark)
        return if (pressed) tokens.surfaceElevated else tokens.surface
    }
    val container = if (pressed) surfaceContainerHighest else surfaceContainerHigh
    // Pure black collapses container tokens; tonal elevation retains the theme's surface tint.
    return if (container == background) surfaceColorAtElevation(if (pressed) 12.dp else 6.dp) else container
}
