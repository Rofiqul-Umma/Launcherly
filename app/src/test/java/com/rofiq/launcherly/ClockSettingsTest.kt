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
    fun `clock and date styles step backwards cleanly and wrap around`() {
        var clock = ClockStyle.TWELVE_HOUR
        val visitedClock = mutableListOf<ClockStyle>()
        repeat(ClockStyle.entries.size) {
            visitedClock.add(clock)
            clock = clock.prev()
        }
        assertEquals(
            listOf(
                ClockStyle.TWELVE_HOUR,
                ClockStyle.TWELVE_HOUR_COMPACT,
                ClockStyle.TWENTY_FOUR_HOUR_SECONDS,
                ClockStyle.TWENTY_FOUR_HOUR,
                ClockStyle.TWELVE_HOUR_SECONDS
            ),
            visitedClock
        )
        assertEquals(ClockStyle.TWELVE_HOUR, clock)

        var date = DateStyle.FULL
        assertEquals(DateStyle.NUMERIC, date.prev())
        assertEquals(DateStyle.FULL, date.prev().prev())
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
