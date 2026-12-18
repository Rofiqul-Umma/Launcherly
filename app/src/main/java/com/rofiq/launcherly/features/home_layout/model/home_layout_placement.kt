package com.rofiq.launcherly.features.home_layout.model

import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition

/**
 * Resolved Home slot where the Weather widget renders without overlapping the Clock,
 * Command Bar, Tizen Navigation Rail, or App Shelf.
 */
enum class WeatherRenderSlot {
    NONE,
    INLINE_WITH_CLOCK,
    HEADER_START,
    HEADER_START_BELOW_BAR,
    HEADER_CENTER,
    HEADER_CENTER_BELOW_BAR,
    HEADER_END,
    HEADER_END_BELOW_BAR,
    BODY_BOTTOM_END,
    BODY_BOTTOM_END_ABOVE_DOCK,
}

enum class FloatingCorner {
    TOP_START,
    TOP_END,
    BOTTOM_START,
    BOTTOM_END,
}

data class NowPlayingPlacement(
    val corner: FloatingCorner,
    val topDp: Int,
    val bottomDp: Int,
    val startDp: Int,
    val endDp: Int,
)

data class HardwareBannerPlacement(
    val atBottom: Boolean,
    val startOffsetDp: Int,
    val verticalPaddingDp: Int,
)

fun resolveWeatherRenderSlot(
    launcherTheme: LauncherThemeStyle,
    clockPosition: ClockWidgetPosition,
    clockVisible: Boolean,
    menuRowPosition: MenuRowPosition,
    weatherPosition: WeatherWidgetPosition,
    weatherEnabled: Boolean,
    combinedHeroStyle: CombinedHeroStyle = CombinedHeroStyle.SEPARATE,
): WeatherRenderSlot {
    if (!weatherEnabled || combinedHeroStyle != CombinedHeroStyle.SEPARATE) {
        return WeatherRenderSlot.NONE
    }

    val isTizen = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTvCenteredBar = launcherTheme == LauncherThemeStyle.FIRE_TV &&
        clockPosition == ClockWidgetPosition.CENTER

    return when (weatherPosition) {
        WeatherWidgetPosition.WITH_CLOCK -> WeatherRenderSlot.INLINE_WITH_CLOCK

        WeatherWidgetPosition.TOP_LEFT -> when {
            clockVisible && clockPosition == ClockWidgetPosition.TOP_LEFT ->
                WeatherRenderSlot.INLINE_WITH_CLOCK
            !isTizen && clockPosition == ClockWidgetPosition.TOP_RIGHT ->
                WeatherRenderSlot.HEADER_START_BELOW_BAR
            else -> WeatherRenderSlot.HEADER_START
        }

        WeatherWidgetPosition.TOP_CENTER -> when {
            clockVisible && clockPosition == ClockWidgetPosition.TOP_CENTER ->
                WeatherRenderSlot.INLINE_WITH_CLOCK
            isFireTvCenteredBar -> WeatherRenderSlot.HEADER_CENTER_BELOW_BAR
            else -> WeatherRenderSlot.HEADER_CENTER
        }

        WeatherWidgetPosition.TOP_RIGHT -> when {
            clockVisible && clockPosition == ClockWidgetPosition.TOP_RIGHT ->
                WeatherRenderSlot.INLINE_WITH_CLOCK
            !isTizen && !isFireTvCenteredBar ->
                WeatherRenderSlot.HEADER_END_BELOW_BAR
            else -> WeatherRenderSlot.HEADER_END
        }

        WeatherWidgetPosition.BOTTOM_RIGHT ->
            if (menuRowPosition == MenuRowPosition.BOTTOM_LEFT ||
                menuRowPosition == MenuRowPosition.BOTTOM_CENTER
            ) {
                WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK
            } else {
                WeatherRenderSlot.BODY_BOTTOM_END
            }
    }
}

fun resolveNowPlayingPlacement(
    launcherTheme: LauncherThemeStyle,
    clockPosition: ClockWidgetPosition,
    clockVisible: Boolean,
    menuRowPosition: MenuRowPosition,
    weatherSlot: WeatherRenderSlot,
): NowPlayingPlacement {
    val isTizen = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val safeStart = if (isTizen) 136 else 48
    val safeEnd = 48

    val commandBarAtTopEnd = !isTizen &&
        clockPosition != ClockWidgetPosition.TOP_RIGHT &&
        !(launcherTheme == LauncherThemeStyle.FIRE_TV && clockPosition == ClockWidgetPosition.CENTER)
    val commandBarAtTopStart = !isTizen && clockPosition == ClockWidgetPosition.TOP_RIGHT

    val topEndBlocked = (clockVisible && clockPosition == ClockWidgetPosition.TOP_RIGHT) ||
        weatherSlot == WeatherRenderSlot.HEADER_END ||
        weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR ||
        menuRowPosition == MenuRowPosition.TOP_BELOW_BAR

    val topStartBlocked = (clockVisible && clockPosition == ClockWidgetPosition.TOP_LEFT) ||
        weatherSlot == WeatherRenderSlot.HEADER_START ||
        weatherSlot == WeatherRenderSlot.HEADER_START_BELOW_BAR ||
        menuRowPosition == MenuRowPosition.TOP_BELOW_BAR

    val bottomDockPresent = menuRowPosition == MenuRowPosition.BOTTOM_LEFT ||
        menuRowPosition == MenuRowPosition.BOTTOM_CENTER
    val bottomY = if (bottomDockPresent) 152 else 28

    return when {
        !topEndBlocked -> NowPlayingPlacement(
            corner = FloatingCorner.TOP_END,
            topDp = if (commandBarAtTopEnd) 82 else 28,
            bottomDp = 0,
            startDp = 0,
            endDp = safeEnd
        )

        !topStartBlocked -> NowPlayingPlacement(
            corner = FloatingCorner.TOP_START,
            topDp = if (commandBarAtTopStart) 82 else 28,
            bottomDp = 0,
            startDp = safeStart,
            endDp = 0
        )

        weatherSlot != WeatherRenderSlot.BODY_BOTTOM_END &&
            weatherSlot != WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK -> NowPlayingPlacement(
            corner = FloatingCorner.BOTTOM_END,
            topDp = 0,
            bottomDp = bottomY,
            startDp = 0,
            endDp = safeEnd
        )

        else -> NowPlayingPlacement(
            corner = FloatingCorner.BOTTOM_START,
            topDp = 0,
            bottomDp = bottomY,
            startDp = safeStart,
            endDp = 0
        )
    }
}

fun resolveHardwareBannerPlacement(
    launcherTheme: LauncherThemeStyle,
    clockPosition: ClockWidgetPosition,
    clockVisible: Boolean,
    weatherSlot: WeatherRenderSlot,
): HardwareBannerPlacement {
    val topCenterBlocked = (clockVisible && clockPosition == ClockWidgetPosition.TOP_CENTER) ||
        weatherSlot == WeatherRenderSlot.HEADER_CENTER ||
        weatherSlot == WeatherRenderSlot.HEADER_CENTER_BELOW_BAR ||
        (launcherTheme == LauncherThemeStyle.FIRE_TV && clockPosition == ClockWidgetPosition.CENTER)

    val startOffsetDp = if (launcherTheme == LauncherThemeStyle.TIZEN_OS) 104 else 0
    return HardwareBannerPlacement(
        atBottom = topCenterBlocked,
        startOffsetDp = startOffsetDp,
        verticalPaddingDp = if (topCenterBlocked) 28 else 24
    )
}

fun resolveBottomOverlayStartPaddingDp(launcherTheme: LauncherThemeStyle): Int =
    if (launcherTheme == LauncherThemeStyle.TIZEN_OS) 124 else 48
