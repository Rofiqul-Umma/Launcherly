package com.rofiq.launcherly

import com.rofiq.launcherly.features.weather.model.WeatherIconKind
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.model.sanitized
import com.rofiq.launcherly.features.weather.service.formatShortTemperature
import com.rofiq.launcherly.features.weather.service.formatTemperature
import com.rofiq.launcherly.features.weather.service.formatWindSpeed
import com.rofiq.launcherly.features.weather.service.mapWmoWeatherCode
import com.rofiq.launcherly.features.weather.service.parseOpenMeteoCurrentJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        assertEquals("28°", formatShortTemperature(28.2, useFahrenheit = false))
        assertEquals("82°", formatShortTemperature(28.0, useFahrenheit = true))
        assertEquals("11 km/h", formatWindSpeed(11.2, useFahrenheit = false))
        assertEquals("7 mph", formatWindSpeed(11.2, useFahrenheit = true))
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
    fun `parseOpenMeteoCurrentJson parses enriched daily and hourly payload cleanly`() {
        val sampleJson = """
            {
              "current": {
                "time": "2026-12-18T12:00",
                "temperature_2m": 28.4,
                "apparent_temperature": 30.2,
                "relative_humidity_2m": 68,
                "wind_speed_10m": 11.4,
                "weather_code": 2
              },
              "daily": {
                "temperature_2m_max": [31.2],
                "temperature_2m_min": [24.1]
              },
              "hourly": {
                "time": [
                  "2026-12-18T12:00", "2026-12-18T13:00", "2026-12-18T14:00",
                  "2026-12-18T15:00", "2026-12-18T16:00", "2026-12-18T17:00",
                  "2026-12-18T18:00", "2026-12-18T19:00", "2026-12-18T20:00",
                  "2026-12-18T21:00"
                ],
                "temperature_2m": [28.4, 28.8, 29.0, 29.3, 28.5, 27.2, 26.4, 25.8, 25.4, 25.0],
                "weather_code": [2, 2, 1, 0, 1, 2, 2, 3, 51, 51]
              }
            }
        """.trimIndent()

        val parsed = parseOpenMeteoCurrentJson(sampleJson, "Jakarta", 999L)
        assertNotNull(parsed)
        assertEquals(30.2, parsed!!.apparentTempC!!, 0.01)
        assertEquals(68, parsed.humidityPercent)
        assertEquals(11.4, parsed.windSpeedKmh!!, 0.01)
        assertEquals(31.2, parsed.highTempC!!, 0.01)
        assertEquals(24.1, parsed.lowTempC!!, 0.01)
        assertEquals(3, parsed.hourlyForecast.size)
        assertEquals("15:00", parsed.hourlyForecast[0].timeLabel)
        assertEquals(WeatherIconKind.CLEAR, parsed.hourlyForecast[0].iconKind)
        assertEquals("18:00", parsed.hourlyForecast[1].timeLabel)
        assertEquals("21:00", parsed.hourlyForecast[2].timeLabel)
        assertEquals(WeatherIconKind.DRIZZLE, parsed.hourlyForecast[2].iconKind)
    }

    @Test
    fun `WeatherWidgetStyle and WeatherWidgetPosition cycle cleanly and wrap`() {
        assertTrue(WeatherWidgetStyle.entries.contains(WeatherWidgetStyle.HOURLY_FORECAST))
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
