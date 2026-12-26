/*
 * Pulse / Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Theme color tokens ported from Spotui (https://github.com/Spotui/Spotui).
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

object SpotuiThemeTokens {
    val AppBackground = Color(0xFF0B0B0F)
    val GridBackground = Color(0xFF2A2A2A)
    val AccentBlue = Color(0xFF618DFF)
    val Purple80 = Color(0xFFD0BCFF)
    val PurpleGrey80 = Color(0xFFCCC2DC)
    val Pink80 = Color(0xFFEFB8C8)
    val Purple40 = Color(0xFF6650A4)
    val PurpleGrey40 = Color(0xFF625B71)
    val Pink40 = Color(0xFF7D5260)
}

/**
 * Applies Spotui's dark obsidian palette (`#0B0B0F` background, `#2A2A2A` cards,
 * `#618DFF` accent blue) over a Material 3 [ColorScheme].
 */
fun ColorScheme.withSpotuiDarkPalette(): ColorScheme =
    copy(
        primary = SpotuiThemeTokens.AccentBlue,
        onPrimary = Color(0xFF000000),
        secondary = SpotuiThemeTokens.Purple80,
        onSecondary = Color(0xFF000000),
        tertiary = SpotuiThemeTokens.Pink80,
        onTertiary = Color(0xFF000000),
        background = SpotuiThemeTokens.AppBackground,
        onBackground = Color(0xFFFFFFFF),
        surface = SpotuiThemeTokens.AppBackground,
        onSurface = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFF050508),
        surfaceContainerLow = Color(0xFF0E0E13),
        surfaceContainer = Color(0xFF16161D),
        surfaceContainerHigh = Color(0xFF202028),
        surfaceContainerHighest = SpotuiThemeTokens.GridBackground,
        surfaceVariant = SpotuiThemeTokens.GridBackground,
        onSurfaceVariant = Color(0xFFB8BCC8),
    )
