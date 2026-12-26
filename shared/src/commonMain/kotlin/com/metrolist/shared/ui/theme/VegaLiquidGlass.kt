/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared iOS 26/27 Vega Liquid Glass surface tokens ported from vega-app
 * (`LiquidGlassSurface.tsx`) and vega-desktop (`liquid-glass.css`).
 */
@Immutable
data class VegaLiquidGlassTokens(
    val surface: Color,
    val surfaceBottom: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,
    val rimTop: Color,
    val selection: Color,
    val selectionBorder: Color,
    val shadowOpacity: Float,
)

private val VegaLiquidGlassDarkTokens =
    VegaLiquidGlassTokens(
        surface = Color(0x8522242C), // rgba(34, 36, 44, 0.52)
        surfaceBottom = Color(0x9412141A), // rgba(18, 20, 26, 0.58)
        surfaceElevated = Color(0xB81E2028), // rgba(30, 32, 40, 0.72)
        border = Color(0x2EFFFFFF), // rgba(255, 255, 255, 0.18)
        borderSubtle = Color(0x1CFFFFFF), // rgba(255, 255, 255, 0.11)
        rimTop = Color(0x4DFFFFFF), // rgba(255, 255, 255, 0.30)
        selection = Color(0x2EFFFFFF), // rgba(255, 255, 255, 0.18)
        selectionBorder = Color(0x47FFFFFF), // rgba(255, 255, 255, 0.28)
        shadowOpacity = 0.48f,
    )

private val VegaLiquidGlassLightTokens =
    VegaLiquidGlassTokens(
        surface = Color(0xB8FFFFFF), // rgba(255, 255, 255, 0.72)
        surfaceBottom = Color(0x9EF2F4FA), // rgba(242, 244, 250, 0.62)
        surfaceElevated = Color(0xCCFFFFFF), // rgba(255, 255, 255, 0.80)
        border = Color(0xBFFFFFFF), // rgba(255, 255, 255, 0.75)
        borderSubtle = Color(0x1A14141C), // rgba(20, 20, 28, 0.10)
        rimTop = Color(0xE6FFFFFF), // rgba(255, 255, 255, 0.90)
        selection = Color(0x94FFFFFF), // rgba(255, 255, 255, 0.58)
        selectionBorder = Color(0xEBFFFFFF), // rgba(255, 255, 255, 0.92)
        shadowOpacity = 0.14f,
    )

fun vegaLiquidGlassTokens(isDark: Boolean): VegaLiquidGlassTokens =
    if (isDark) VegaLiquidGlassDarkTokens else VegaLiquidGlassLightTokens

val LocalVegaLiquidGlassEnabled = staticCompositionLocalOf { false }

/**
 * Applies Vega Liquid Glass translucent gradient fill, hairline border, and
 * overhead specular rim highlight ([0, -1] light direction).
 */
fun Modifier.vegaLiquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    isDark: Boolean = true,
    elevated: Boolean = false,
    borderWidth: Dp = 1.dp,
): Modifier {
    val tokens = vegaLiquidGlassTokens(isDark)
    val topColor = if (elevated) tokens.surfaceElevated else tokens.surface
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(listOf(topColor, tokens.surfaceBottom)),
            shape = shape,
        ).border(
            width = borderWidth,
            color = tokens.border,
            shape = shape,
        ).drawWithContent {
            drawContent()
            drawLine(
                color = tokens.rimTop,
                start = Offset(0f, 0.5f),
                end = Offset(size.width, 0.5f),
                strokeWidth = 1.5f,
            )
        }
}

/**
 * Applies the Vega Liquid Glass tonal surface palette over a Material 3 [ColorScheme].
 */
fun ColorScheme.withVegaLiquidGlass(isDark: Boolean): ColorScheme =
    if (isDark) {
        copy(
            background = Color(0xFF0C0E14),
            onBackground = Color(0xFFFFFFFF),
            surface = Color(0xFF12141A),
            onSurface = Color(0xFFFFFFFF),
            surfaceDim = Color(0xFF090B10),
            surfaceBright = Color(0xFF282B36),
            surfaceContainerLowest = Color(0xFF06070B),
            surfaceContainerLow = Color(0xFF12141A),
            surfaceContainer = Color(0xFF1C1E26),
            surfaceContainerHigh = Color(0xFF22242C),
            surfaceContainerHighest = Color(0xFF2A2D38),
            surfaceVariant = Color(0xFF262934),
            onSurfaceVariant = Color(0xFFC5C9D6),
            outline = Color(0x47FFFFFF),
            outlineVariant = Color(0x1CFFFFFF),
        )
    } else {
        copy(
            background = Color(0xFFF2F4FA),
            onBackground = Color(0xFF14141C),
            surface = Color(0xFFF7F8FC),
            onSurface = Color(0xFF14141C),
            surfaceDim = Color(0xFFE4E7F0),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F8FC),
            surfaceContainer = Color(0xFFF0F2F8),
            surfaceContainerHigh = Color(0xFFE8ECF5),
            surfaceContainerHighest = Color(0xFFE0E5F0),
            surfaceVariant = Color(0xFFE6EAF3),
            onSurfaceVariant = Color(0xFF4A4E5E),
            outline = Color(0x3314141C),
            outlineVariant = Color(0x1A14141C),
        )
    }
