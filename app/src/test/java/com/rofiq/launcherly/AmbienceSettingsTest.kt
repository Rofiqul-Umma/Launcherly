package com.rofiq.launcherly

import com.rofiq.launcherly.features.background_settings.model.BackgroundSetting
import com.rofiq.launcherly.features.background_settings.model.BackgroundSourceType
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.model.NightDimmingMode
import com.rofiq.launcherly.features.background_settings.model.computeNightScrimExtraAlpha
import com.rofiq.launcherly.features.background_settings.model.pickNextRotatedBackground
import org.junit.Assert.assertEquals
import org.junit.Test

class AmbienceSettingsTest {

    @Test
    fun `computeNightScrimExtraAlpha applies dimming at night for AUTO and always for ALWAYS_ON`() {
        assertEquals(0f, computeNightScrimExtraAlpha(NightDimmingMode.OFF, 22), 0.001f)
        assertEquals(0.26f, computeNightScrimExtraAlpha(NightDimmingMode.ALWAYS_ON, 12), 0.001f)
        assertEquals(0f, computeNightScrimExtraAlpha(NightDimmingMode.AUTO, 14), 0.001f)
        assertEquals(0.26f, computeNightScrimExtraAlpha(NightDimmingMode.AUTO, 21), 0.001f)
        assertEquals(0.26f, computeNightScrimExtraAlpha(NightDimmingMode.AUTO, 3), 0.001f)
    }

    @Test
    fun `pickNextRotatedBackground cycles cleanly and wraps around`() {
        val bg1 = BackgroundSetting(BackgroundType.IMAGE, BackgroundSourceType.URL, "url1", "One")
        val bg2 = BackgroundSetting(BackgroundType.IMAGE, BackgroundSourceType.URL, "url2", "Two")
        val bg3 = BackgroundSetting(BackgroundType.VIDEO, BackgroundSourceType.URL, "url3", "Three")
        val pool = listOf(bg1, bg2, bg3)

        assertEquals(bg2, pickNextRotatedBackground(bg1, pool))
        assertEquals(bg1, pickNextRotatedBackground(bg3, pool))
    }
}
