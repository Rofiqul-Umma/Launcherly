package com.rofiq.launcherly

import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeWidgetSettingsTest {

    @Test
    fun `default widget settings match expected defaults`() {
        val defaults = HomeWidgetSettings()
        assertEquals(LauncherThemeStyle.GLASSMORPHISM, defaults.launcherTheme)
        assertEquals(CombinedHeroStyle.SEPARATE, defaults.combinedHeroStyle)
        assertEquals(ClockWidgetStyle.MINIMAL, defaults.clockWidgetStyle)
        assertEquals(DateWidgetStyle.SUBTITLE, defaults.dateWidgetStyle)
        assertEquals(ClockWidgetPosition.TOP_LEFT, defaults.clockPosition)
        assertEquals(MenuRowStyle.GLASS_RECT, defaults.menuRowStyle)
        assertEquals(MenuRowPosition.BOTTOM_LEFT, defaults.menuRowPosition)
    }

    @Test
    fun `all widget style and position enums cycle cleanly and wrap around`() {
        assertCycleWraps(LauncherThemeStyle.entries) { it.next() }
        assertCycleWraps(CombinedHeroStyle.entries) { it.next() }
        assertCycleWraps(ClockWidgetStyle.entries) { it.next() }
        assertCycleWraps(DateWidgetStyle.entries) { it.next() }
        assertCycleWraps(ClockWidgetPosition.entries) { it.next() }
        assertCycleWraps(MenuRowStyle.entries) { it.next() }
        assertCycleWraps(MenuRowPosition.entries) { it.next() }

        assertCycleWraps(LauncherThemeStyle.entries.reversed()) { it.prev() }
        assertCycleWraps(CombinedHeroStyle.entries.reversed()) { it.prev() }
        assertCycleWraps(ClockWidgetStyle.entries.reversed()) { it.prev() }
        assertCycleWraps(DateWidgetStyle.entries.reversed()) { it.prev() }
        assertCycleWraps(ClockWidgetPosition.entries.reversed()) { it.prev() }
        assertCycleWraps(MenuRowStyle.entries.reversed()) { it.prev() }
        assertCycleWraps(MenuRowPosition.entries.reversed()) { it.prev() }
        assertTrue(LauncherThemeStyle.entries.contains(LauncherThemeStyle.FIRE_TV))
        assertTrue(LauncherThemeStyle.entries.contains(LauncherThemeStyle.ZEN_MODE))
        assertTrue(ClockWidgetStyle.entries.contains(ClockWidgetStyle.AMBIENT_ACCENT))
        assertTrue(ClockWidgetStyle.entries.contains(ClockWidgetStyle.ZEN_SERENE))
        assertTrue(ClockWidgetStyle.entries.contains(ClockWidgetStyle.INLINE_HORIZON))
        assertTrue(ClockWidgetStyle.entries.contains(ClockWidgetStyle.SPLIT_FLIP_TILES))
        assertTrue(CombinedHeroStyle.entries.contains(CombinedHeroStyle.UNIFIED_GLASS_HUB))
        assertTrue(CombinedHeroStyle.entries.contains(CombinedHeroStyle.FORECAST_PANORAMA))
        assertTrue(MenuRowStyle.entries.contains(MenuRowStyle.TIZEN_SQUIRCLE))
        assertTrue(MenuRowStyle.entries.contains(MenuRowStyle.FIRE_TV_BANNER))
        assertTrue(MenuRowStyle.entries.contains(MenuRowStyle.ZEN_STONE))
    }

    private fun <T> assertCycleWraps(entries: List<T>, next: (T) -> T) {
        var current = entries.first()
        val visited = mutableListOf<T>()
        repeat(entries.size) {
            visited.add(current)
            current = next(current)
        }
        assertEquals(entries, visited)
        assertEquals(entries.first(), current)
    }
}
