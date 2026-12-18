package com.rofiq.launcherly

import com.rofiq.launcherly.features.fetch_date_time.service.normalizeTimeCase
import com.rofiq.launcherly.features.home.view.component.splitTimeForFlipTiles
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.FloatingCorner
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.WeatherRenderSlot
import com.rofiq.launcherly.features.home_layout.model.resolveBottomOverlayStartPaddingDp
import com.rofiq.launcherly.features.home_layout.model.resolveHardwareBannerPlacement
import com.rofiq.launcherly.features.home_layout.model.resolveNowPlayingPlacement
import com.rofiq.launcherly.features.home_layout.model.resolveWeatherRenderSlot
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLayoutPlacementTest {

    @Test
    fun `weather disabled resolves to NONE across all themes`() {
        for (theme in LauncherThemeStyle.entries) {
            assertEquals(
                WeatherRenderSlot.NONE,
                resolveWeatherRenderSlot(
                    launcherTheme = theme,
                    clockPosition = ClockWidgetPosition.TOP_LEFT,
                    clockVisible = true,
                    menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                    weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                    weatherEnabled = false
                )
            )
        }
    }

    @Test
    fun `weather sharing visible clock corner collapses inline with clock`() {
        assertEquals(
            WeatherRenderSlot.INLINE_WITH_CLOCK,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_RIGHT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                weatherEnabled = true
            )
        )

        // When clock is hidden, TOP_RIGHT renders independently below command bar on non-Tizen
        assertEquals(
            WeatherRenderSlot.HEADER_END_BELOW_BAR,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_RIGHT,
                clockVisible = false,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                weatherEnabled = true
            )
        )
    }

    @Test
    fun `independent weather stacks below command bar when sharing command bar corner`() {
        assertEquals(
            WeatherRenderSlot.HEADER_END_BELOW_BAR,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_LEFT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                weatherEnabled = true
            )
        )

        assertEquals(
            WeatherRenderSlot.HEADER_CENTER_BELOW_BAR,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.FIRE_TV,
                clockPosition = ClockWidgetPosition.CENTER,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_CENTER,
                weatherEnabled = true
            )
        )

        // Tizen has left rail instead of top bar, so TOP_RIGHT sits directly at HEADER_END
        assertEquals(
            WeatherRenderSlot.HEADER_END,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.TIZEN_OS,
                clockPosition = ClockWidgetPosition.TOP_LEFT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                weatherEnabled = true
            )
        )
    }

    @Test
    fun `bottom right weather lifts above bottom app dock when needed`() {
        assertEquals(
            WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_LEFT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_CENTER,
                weatherPosition = WeatherWidgetPosition.BOTTOM_RIGHT,
                weatherEnabled = true
            )
        )

        assertEquals(
            WeatherRenderSlot.BODY_BOTTOM_END,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_LEFT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.TOP_BELOW_BAR,
                weatherPosition = WeatherWidgetPosition.BOTTOM_RIGHT,
                weatherEnabled = true
            )
        )
    }

    @Test
    fun `now playing pill avoids clock, weather, and top shelf and respects Tizen rail inset`() {
        val topRightOccupied = resolveNowPlayingPlacement(
            launcherTheme = LauncherThemeStyle.TIZEN_OS,
            clockPosition = ClockWidgetPosition.TOP_RIGHT,
            clockVisible = true,
            menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
            weatherSlot = WeatherRenderSlot.INLINE_WITH_CLOCK
        )
        assertEquals(FloatingCorner.TOP_START, topRightOccupied.corner)
        assertEquals(136, topRightOccupied.startDp)

        val bothTopOccupied = resolveNowPlayingPlacement(
            launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
            clockPosition = ClockWidgetPosition.TOP_LEFT,
            clockVisible = true,
            menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
            weatherSlot = WeatherRenderSlot.HEADER_END_BELOW_BAR
        )
        assertEquals(FloatingCorner.BOTTOM_END, bothTopOccupied.corner)
        assertEquals(152, bothTopOccupied.bottomDp)

        val topAndBottomRightOccupied = resolveNowPlayingPlacement(
            launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
            clockPosition = ClockWidgetPosition.TOP_CENTER,
            clockVisible = true,
            menuRowPosition = MenuRowPosition.TOP_BELOW_BAR,
            weatherSlot = WeatherRenderSlot.BODY_BOTTOM_END
        )
        assertEquals(FloatingCorner.BOTTOM_START, topAndBottomRightOccupied.corner)
    }

    @Test
    fun `hardware banner moves to bottom when top center is occupied and clears Tizen rail`() {
        val clearTop = resolveHardwareBannerPlacement(
            launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
            clockPosition = ClockWidgetPosition.TOP_LEFT,
            clockVisible = true,
            weatherSlot = WeatherRenderSlot.INLINE_WITH_CLOCK
        )
        assertFalse(clearTop.atBottom)
        assertEquals(0, clearTop.startOffsetDp)

        val topCenterClock = resolveHardwareBannerPlacement(
            launcherTheme = LauncherThemeStyle.TIZEN_OS,
            clockPosition = ClockWidgetPosition.TOP_CENTER,
            clockVisible = true,
            weatherSlot = WeatherRenderSlot.INLINE_WITH_CLOCK
        )
        assertTrue(topCenterClock.atBottom)
        assertEquals(104, topCenterClock.startOffsetDp)

        val fireTvCenterBar = resolveHardwareBannerPlacement(
            launcherTheme = LauncherThemeStyle.FIRE_TV,
            clockPosition = ClockWidgetPosition.CENTER,
            clockVisible = true,
            weatherSlot = WeatherRenderSlot.INLINE_WITH_CLOCK
        )
        assertTrue(fireTvCenterBar.atBottom)
    }

    @Test
    fun `bottom overlay start padding clears Tizen rail`() {
        assertEquals(124, resolveBottomOverlayStartPaddingDp(LauncherThemeStyle.TIZEN_OS))
        assertEquals(48, resolveBottomOverlayStartPaddingDp(LauncherThemeStyle.GLASSMORPHISM))
        assertEquals(48, resolveBottomOverlayStartPaddingDp(LauncherThemeStyle.FIRE_TV))
        assertEquals(48, resolveBottomOverlayStartPaddingDp(LauncherThemeStyle.ZEN_MODE))
    }

    @Test
    fun `combined hero mode suppresses duplicate standalone weather slot`() {
        assertEquals(
            WeatherRenderSlot.NONE,
            resolveWeatherRenderSlot(
                launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                clockPosition = ClockWidgetPosition.TOP_LEFT,
                clockVisible = true,
                menuRowPosition = MenuRowPosition.BOTTOM_LEFT,
                weatherPosition = WeatherWidgetPosition.TOP_RIGHT,
                weatherEnabled = true,
                combinedHeroStyle = CombinedHeroStyle.UNIFIED_GLASS_HUB
            )
        )
    }

    @Test
    fun `splitTimeForFlipTiles and normalizeTimeCase format clean lowercase meridiem`() {
        assertEquals("10:42 pm", normalizeTimeCase("10:42 PM"))
        assertEquals(Triple("10", "42", "pm"), splitTimeForFlipTiles("10:42 PM"))
        assertEquals(Triple("22", "05", ""), splitTimeForFlipTiles("22:05"))
    }
}
