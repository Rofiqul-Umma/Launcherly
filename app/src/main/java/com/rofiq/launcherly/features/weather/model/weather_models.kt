package com.rofiq.launcherly.features.weather.model

import androidx.compose.runtime.Immutable

enum class WeatherIconKind {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    STORM,
}

enum class WeatherWidgetStyle(val label: String, val subtitle: String) {
    COMPACT_PILL("Compact Pill", "Frosted single-line badge"),
    MINIMAL_TEXT("Minimal", "Clean floating text & icon"),
    GLASS_CARD("Glass Card", "Two-line frosted weather card"),
    TEMP_ONLY("Temp Only", "Icon & temperature only"),
    DETAILED_BAR("Detailed Bar", "Condition, city, daily High/Low & wind"),
    HOURLY_FORECAST("3-Hour Forecast", "Current weather + next 3 forecast slots");

    fun next(): WeatherWidgetStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): WeatherWidgetStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class WeatherWidgetPosition(val label: String) {
    WITH_CLOCK("With Clock"),
    TOP_LEFT("Top Left"),
    TOP_CENTER("Top Center"),
    TOP_RIGHT("Top Right"),
    BOTTOM_RIGHT("Bottom Right");

    fun next(): WeatherWidgetPosition = entries[(ordinal + 1) % entries.size]
    fun prev(): WeatherWidgetPosition = entries[(ordinal - 1 + entries.size) % entries.size]
}

@Immutable
data class WeatherCityPreset(
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

@Immutable
data class WeatherSettings(
    val enabled: Boolean = true,
    val cityName: String = "Jakarta",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val useFahrenheit: Boolean = false,
    val widgetStyle: WeatherWidgetStyle = WeatherWidgetStyle.COMPACT_PILL,
    val widgetPosition: WeatherWidgetPosition = WeatherWidgetPosition.WITH_CLOCK,
)

/**
 * Ensures missing enum or string fields deserialized from older backups default safely.
 */
@Suppress("USELESS_CAST")
fun WeatherSettings.sanitized(): WeatherSettings {
    val safeCity = (cityName as String?).orEmpty().ifBlank { "Jakarta" }
    val safeStyle = (widgetStyle as WeatherWidgetStyle?) ?: WeatherWidgetStyle.COMPACT_PILL
    val safePosition = (widgetPosition as WeatherWidgetPosition?) ?: WeatherWidgetPosition.WITH_CLOCK
    return copy(cityName = safeCity, widgetStyle = safeStyle, widgetPosition = safePosition)
}

@Immutable
data class HourlyForecastSlot(
    val timeLabel: String,
    val temperatureC: Double,
    val iconKind: WeatherIconKind,
)

@Immutable
data class WeatherData(
    val temperatureC: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val iconKind: WeatherIconKind,
    val cityName: String,
    val fetchedAtMillis: Long,
    val apparentTempC: Double? = null,
    val highTempC: Double? = null,
    val lowTempC: Double? = null,
    val windSpeedKmh: Double? = null,
    val humidityPercent: Int? = null,
    val hourlyForecast: List<HourlyForecastSlot> = emptyList(),
)

@Immutable
data class WeatherUiState(
    val settings: WeatherSettings = WeatherSettings(),
    val data: WeatherData? = null,
    val isLoading: Boolean = false,
)

object WeatherCityPresets {
    val entries: List<WeatherCityPreset> = listOf(
        WeatherCityPreset("Jakarta", -6.2088, 106.8456),
        WeatherCityPreset("Singapore", 1.3521, 103.8198),
        WeatherCityPreset("Tokyo", 35.6762, 139.6503),
        WeatherCityPreset("Seoul", 37.5665, 126.9780),
        WeatherCityPreset("London", 51.5072, -0.1276),
        WeatherCityPreset("New York", 40.7128, -74.0060),
        WeatherCityPreset("Los Angeles", 34.0522, -118.2437),
        WeatherCityPreset("Sydney", -33.8688, 151.2093),
        WeatherCityPreset("Dubai", 25.2048, 55.2708),
        WeatherCityPreset("Berlin", 52.5200, 13.4050)
    )
}
