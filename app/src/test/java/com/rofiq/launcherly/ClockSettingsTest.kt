package com.rofiq.launcherly

import com.rofiq.launcherly.features.clock_settings.model.ClockStyle
import com.rofiq.launcherly.features.clock_settings.model.DateStyle
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClockSettingsTest {

    @Test
    fun `clock style cycles through all entries and wraps around`() {
        var style = ClockStyle.TWELVE_HOUR
        val visited = mutableListOf<ClockStyle>()
        repeat(ClockStyle.entries.size) {
            visited.add(style)
            style = style.next()
        }
        assertEquals(ClockStyle.entries, visited)
        assertEquals(ClockStyle.TWELVE_HOUR, style)
    }

    @Test
    fun `date style cycles through all entries and wraps around`() {
        var style = DateStyle.FULL
        val visited = mutableListOf<DateStyle>()
        repeat(DateStyle.entries.size) {
            visited.add(style)
            style = style.next()
        }
        assertEquals(DateStyle.entries, visited)
        assertEquals(DateStyle.FULL, style)
    }

    @Test
    fun `all clock and date patterns format cleanly`() {
        val now = Date()
        ClockStyle.entries.forEach { style ->
            val formatted = SimpleDateFormat(style.pattern, Locale.US).format(now)
            assert(formatted.isNotBlank())
        }
        DateStyle.entries.forEach { style ->
            val formatted = SimpleDateFormat(style.pattern, Locale.US).format(now)
            assert(formatted.isNotBlank())
        }
    }
}
