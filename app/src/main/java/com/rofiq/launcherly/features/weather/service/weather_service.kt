package com.rofiq.launcherly.features.weather.service

import com.google.gson.JsonParser
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.weather.model.WeatherData
import com.rofiq.launcherly.features.weather.model.WeatherIconKind
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.model.sanitized
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

fun mapWmoWeatherCode(code: Int): Pair<String, WeatherIconKind> = when (code) {
    0 -> "Clear" to WeatherIconKind.CLEAR
    1, 2 -> "Partly Cloudy" to WeatherIconKind.PARTLY_CLOUDY
    3 -> "Cloudy" to WeatherIconKind.CLOUDY
    45, 48 -> "Fog" to WeatherIconKind.FOG
    51, 53, 55, 56, 57 -> "Drizzle" to WeatherIconKind.DRIZZLE
    61, 63, 65, 66, 67, 80, 81, 82 -> "Rain" to WeatherIconKind.RAIN
    71, 73, 75, 77, 85, 86 -> "Snow" to WeatherIconKind.SNOW
    95, 96, 99 -> "Storm" to WeatherIconKind.STORM
    else -> "Clear" to WeatherIconKind.CLEAR
}

fun formatTemperature(tempC: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return "${value.roundToInt()}$unit"
}

fun parseOpenMeteoCurrentJson(
    json: String,
    cityName: String,
    nowMillis: Long,
): WeatherData? {
    return runCatching {
        val root = JsonParser.parseString(json).asJsonObject
        val current = root.getAsJsonObject("current") ?: return null
        val tempEl = current.get("temperature_2m") ?: return null
        val codeEl = current.get("weather_code") ?: return null
        val tempC = tempEl.asDouble
        val code = codeEl.asInt
        val (label, iconKind) = mapWmoWeatherCode(code)
        WeatherData(
            temperatureC = tempC,
            weatherCode = code,
            conditionLabel = label,
            iconKind = iconKind,
            cityName = cityName,
            fetchedAtMillis = nowMillis
        )
    }.getOrNull()
}

/**
 * Fetches live current weather from Open-Meteo (no API key required) and caches it in SharedPrefs.
 */
class WeatherService(private val sharedPrefs: SharedPrefsHelper) {

    fun loadSettings(): WeatherSettings {
        val enabled = sharedPrefs.getBoolean(KEY_WEATHER_ENABLED, true)
        val city = sharedPrefs.getString(KEY_WEATHER_CITY, "Jakarta").ifBlank { "Jakarta" }
        val lat = sharedPrefs.getString(KEY_WEATHER_LAT, "-6.2088").toDoubleOrNull() ?: -6.2088
        val lon = sharedPrefs.getString(KEY_WEATHER_LON, "106.8456").toDoubleOrNull() ?: 106.8456
        val useF = sharedPrefs.getBoolean(KEY_WEATHER_FAHRENHEIT, false)
        val styleRaw = sharedPrefs.getString(KEY_WEATHER_STYLE, WeatherWidgetStyle.COMPACT_PILL.name)
        val widgetStyle = WeatherWidgetStyle.entries.firstOrNull { it.name == styleRaw }
            ?: WeatherWidgetStyle.COMPACT_PILL
        val positionRaw = sharedPrefs.getString(KEY_WEATHER_POSITION, WeatherWidgetPosition.WITH_CLOCK.name)
        val widgetPosition = WeatherWidgetPosition.entries.firstOrNull { it.name == positionRaw }
            ?: WeatherWidgetPosition.WITH_CLOCK
        return WeatherSettings(
            enabled = enabled,
            cityName = city,
            latitude = lat,
            longitude = lon,
            useFahrenheit = useF,
            widgetStyle = widgetStyle,
            widgetPosition = widgetPosition
        )
    }

    fun saveSettings(settings: WeatherSettings) {
        val safe = settings.sanitized()
        sharedPrefs.saveBoolean(KEY_WEATHER_ENABLED, safe.enabled)
        sharedPrefs.saveString(KEY_WEATHER_CITY, safe.cityName)
        sharedPrefs.saveString(KEY_WEATHER_LAT, safe.latitude.toString())
        sharedPrefs.saveString(KEY_WEATHER_LON, safe.longitude.toString())
        sharedPrefs.saveBoolean(KEY_WEATHER_FAHRENHEIT, safe.useFahrenheit)
        sharedPrefs.saveString(KEY_WEATHER_STYLE, safe.widgetStyle.name)
        sharedPrefs.saveString(KEY_WEATHER_POSITION, safe.widgetPosition.name)
    }

    fun getCachedWeather(cityName: String): WeatherData? {
        val cachedCity = sharedPrefs.getString(KEY_CACHED_CITY, "")
        if (!cachedCity.equals(cityName, ignoreCase = true)) return null
        val tempC = sharedPrefs.getString(KEY_CACHED_TEMP_C, "").toDoubleOrNull() ?: return null
        val code = sharedPrefs.getInt(KEY_CACHED_CODE, 0)
        val fetchedAt = sharedPrefs.getString(KEY_CACHED_FETCHED_AT, "0").toLongOrNull() ?: 0L
        val (label, iconKind) = mapWmoWeatherCode(code)
        return WeatherData(
            temperatureC = tempC,
            weatherCode = code,
            conditionLabel = label,
            iconKind = iconKind,
            cityName = cachedCity,
            fetchedAtMillis = fetchedAt
        )
    }

    suspend fun fetchCurrentWeather(
        settings: WeatherSettings,
        forceRefresh: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
    ): WeatherData? = withContext(Dispatchers.IO) {
        val cached = getCachedWeather(settings.cityName)
        if (!forceRefresh && cached != null && (nowMillis - cached.fetchedAtMillis) < CACHE_TTL_MS) {
            return@withContext cached
        }

        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${settings.latitude}&longitude=${settings.longitude}" +
            "&current=temperature_2m,weather_code"

        val fresh = runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 5_000
                requestMethod = "GET"
            }
            try {
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseOpenMeteoCurrentJson(body, settings.cityName, nowMillis)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()

        if (fresh != null) {
            saveCachedWeather(fresh)
            fresh
        } else {
            cached
        }
    }

    private fun saveCachedWeather(data: WeatherData) {
        sharedPrefs.saveString(KEY_CACHED_CITY, data.cityName)
        sharedPrefs.saveString(KEY_CACHED_TEMP_C, data.temperatureC.toString())
        sharedPrefs.saveInt(KEY_CACHED_CODE, data.weatherCode)
        sharedPrefs.saveString(KEY_CACHED_FETCHED_AT, data.fetchedAtMillis.toString())
    }

    companion object {
        private const val CACHE_TTL_MS = 30L * 60L * 1000L
        private const val KEY_WEATHER_ENABLED = "weather_enabled"
        private const val KEY_WEATHER_CITY = "weather_city"
        private const val KEY_WEATHER_LAT = "weather_lat"
        private const val KEY_WEATHER_LON = "weather_lon"
        private const val KEY_WEATHER_FAHRENHEIT = "weather_fahrenheit"
        private const val KEY_WEATHER_STYLE = "weather_widget_style"
        private const val KEY_WEATHER_POSITION = "weather_widget_position"
        private const val KEY_CACHED_CITY = "weather_cached_city"
        private const val KEY_CACHED_TEMP_C = "weather_cached_temp_c"
        private const val KEY_CACHED_CODE = "weather_cached_code"
        private const val KEY_CACHED_FETCHED_AT = "weather_cached_fetched_at"
    }
}
