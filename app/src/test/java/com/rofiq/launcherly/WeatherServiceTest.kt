package com.rofiq.launcherly

import com.rofiq.launcherly.features.weather.model.WeatherIconKind
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.model.sanitized
import com.rofiq.launcherly.features.weather.service.formatTemperature
import com.rofiq.launcherly.features.weather.service.mapWmoWeatherCode
import com.rofiq.launcherly.features.weather.service.parseOpenMeteoCurrentJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherServiceTest {

    @Test
    fun `mapWmoWeatherCode maps WMO codes to readable labels and icons`() {
        assertEquals("Clear" to WeatherIconKind.CLEAR, mapWmoWeatherCode(0))
        assertEquals("Partly Cloudy" to WeatherIconKind.PARTLY_CLOUDY, mapWmoWeatherCode(2))
        assertEquals("Rain" to WeatherIconKind.RAIN, mapWmoWeatherCode(63))
        assertEquals("Storm" to WeatherIconKind.STORM, mapWmoWeatherCode(95))
    }

    @Test
    fun `formatTemperature renders Celsius and Fahrenheit accurately`() {
        assertEquals("28°C", formatTemperature(28.2, useFahrenheit = false))
        assertEquals("82°F", formatTemperature(28.0, useFahrenheit = true))
    }

    @Test
    fun `parseOpenMeteoCurrentJson parses valid payload and rejects malformed input`() {
        val sampleJson = """{"current":{"temperature_2m":29.4,"weather_code":2}}"""
        val parsed = parseOpenMeteoCurrentJson(sampleJson, "Jakarta", 12345L)
        assertNotNull(parsed)
        assertEquals(29.4, parsed!!.temperatureC, 0.01)
        assertEquals("Partly Cloudy", parsed.conditionLabel)
        assertEquals(WeatherIconKind.PARTLY_CLOUDY, parsed.iconKind)
        assertEquals("Jakarta", parsed.cityName)

        assertNull(parseOpenMeteoCurrentJson("not json", "Jakarta", 12345L))
    }

    @Test
    fun `WeatherWidgetStyle and WeatherWidgetPosition cycle cleanly and wrap`() {
        var style = WeatherWidgetStyle.entries.first()
        val visitedStyles = mutableListOf<WeatherWidgetStyle>()
        repeat(WeatherWidgetStyle.entries.size) {
            visitedStyles.add(style)
            style = style.next()
        }
        assertEquals(WeatherWidgetStyle.entries, visitedStyles)
        assertEquals(WeatherWidgetStyle.entries.first(), style)
        assertEquals(WeatherWidgetStyle.entries.last(), style.prev())

        var pos = WeatherWidgetPosition.entries.first()
        val visitedPositions = mutableListOf<WeatherWidgetPosition>()
        repeat(WeatherWidgetPosition.entries.size) {
            visitedPositions.add(pos)
            pos = pos.next()
        }
        assertEquals(WeatherWidgetPosition.entries, visitedPositions)
        assertEquals(WeatherWidgetPosition.entries.first(), pos)
        assertEquals(WeatherWidgetPosition.entries.last(), pos.prev())
    }

    @Test
    fun `sanitized normalizes blank city name cleanly`() {
        val cleaned = WeatherSettings(cityName = "   ").sanitized()
        assertEquals("Jakarta", cleaned.cityName)
        assertEquals(WeatherWidgetStyle.COMPACT_PILL, cleaned.widgetStyle)
        assertEquals(WeatherWidgetPosition.WITH_CLOCK, cleaned.widgetPosition)
    }
}
