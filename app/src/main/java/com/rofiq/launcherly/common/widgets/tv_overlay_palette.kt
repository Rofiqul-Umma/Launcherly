package com.rofiq.launcherly.common.widgets

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.features.home.view.component.FireTvObsidian
import com.rofiq.launcherly.features.home.view.component.FireTvSmokedGlass
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

@Immutable
data class TvOverlayPalette(
    val surface: Color,
    val cardSurface: Color,
    val border: Color,
    val focusedContainer: Color,
    val focusedContent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
)

fun tvOverlayPaletteFor(theme: LauncherThemeStyle): TvOverlayPalette = when (theme) {
    LauncherThemeStyle.FIRE_TV -> TvOverlayPalette(
        surface = FireTvSmokedGlass.copy(alpha = 0.94f),
        cardSurface = FireTvObsidian.copy(alpha = 0.78f),
        border = Color.White.copy(alpha = 0.16f),
        focusedContainer = Color.White,
        focusedContent = FireTvObsidian,
        primaryText = Color.White,
        secondaryText = Color.White.copy(alpha = 0.70f),
        accent = Color(0xFF60A5FA)
    )

    LauncherThemeStyle.TIZEN_OS -> TvOverlayPalette(
        surface = Color(0xFF141820).copy(alpha = 0.94f),
        cardSurface = Color(0xFF1E2430).copy(alpha = 0.85f),
        border = Color.White.copy(alpha = 0.16f),
        focusedContainer = Color(0xFFF4F6FA),
        focusedContent = Color(0xFF121418),
        primaryText = TVColors.OnSurface,
        secondaryText = TVColors.OnSurfaceVariant,
        accent = Color(0xFF93C5FD)
    )

    LauncherThemeStyle.ZEN_MODE -> TvOverlayPalette(
        surface = TVColors.ZenWarmStone.copy(alpha = 0.95f),
        cardSurface = TVColors.ZenSumiInk.copy(alpha = 0.72f),
        border = TVColors.ZenWarmIvory.copy(alpha = 0.18f),
        focusedContainer = TVColors.ZenWarmIvory,
        focusedContent = TVColors.ZenSumiInk,
        primaryText = TVColors.ZenWarmIvory,
        secondaryText = TVColors.ZenMutedText,
        accent = TVColors.ZenSoftSage
    )

    LauncherThemeStyle.GLASSMORPHISM -> TvOverlayPalette(
        surface = Color(0xFF121620).copy(alpha = 0.90f),
        cardSurface = Color(0xFF1D2330).copy(alpha = 0.78f),
        border = Color.White.copy(alpha = 0.20f),
        focusedContainer = Color.White,
        focusedContent = Color(0xFF0E1117),
        primaryText = TVColors.OnSurface,
        secondaryText = TVColors.OnSurfaceVariant,
        accent = TVColors.AccentBlue
    )
}
