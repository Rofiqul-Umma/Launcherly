package com.rofiq.launcherly.features.weather.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.weather.model.WeatherCityPresets
import com.rofiq.launcherly.features.weather.model.WeatherUiState
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.service.WeatherService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherService: WeatherService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WeatherUiState(settings = weatherService.loadSettings())
    )
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                if (_uiState.value.settings.enabled) {
                    refresh(forceRefresh = false)
                }
                delay(30L * 60L * 1000L)
            }
        }
    }

    fun refresh(forceRefresh: Boolean = false) {
        val settings = _uiState.value.settings
        if (!settings.enabled) return
        viewModelScope.launch {
            val cached = weatherService.getCachedWeather(settings.cityName)
            _uiState.update { it.copy(data = it.data ?: cached, isLoading = true) }
            val fresh = weatherService.fetchCurrentWeather(settings, forceRefresh = forceRefresh)
            _uiState.update { it.copy(data = fresh ?: it.data, isLoading = false) }
        }
    }

    fun setEnabled(enabled: Boolean) {
        val next = _uiState.value.settings.copy(enabled = enabled)
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
        if (enabled) {
            refresh(forceRefresh = false)
        }
    }

    fun toggleUnit() {
        val next = _uiState.value.settings.copy(
            useFahrenheit = !_uiState.value.settings.useFahrenheit
        )
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun cycleCity(delta: Int = 1) {
        val presets = WeatherCityPresets.entries
        val currentIdx = presets.indexOfFirst {
            it.name.equals(_uiState.value.settings.cityName, ignoreCase = true)
        }.coerceAtLeast(0)
        val nextPreset = presets[(currentIdx + delta + presets.size) % presets.size]
        val next = _uiState.value.settings.copy(
            cityName = nextPreset.name,
            latitude = nextPreset.latitude,
            longitude = nextPreset.longitude
        )
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next, data = null) }
        refresh(forceRefresh = true)
    }

    fun cycleWidgetStyle(delta: Int = 1) {
        val current = _uiState.value.settings.widgetStyle
        val nextStyle = if (delta >= 0) current.next() else current.prev()
        val next = _uiState.value.settings.copy(widgetStyle = nextStyle)
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun cycleWidgetPosition(delta: Int = 1) {
        val current = _uiState.value.settings.widgetPosition
        val nextPosition = if (delta >= 0) current.next() else current.prev()
        val next = _uiState.value.settings.copy(widgetPosition = nextPosition)
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun resetLayoutDefaults() {
        val next = _uiState.value.settings.copy(
            widgetStyle = WeatherWidgetStyle.COMPACT_PILL,
            widgetPosition = WeatherWidgetPosition.WITH_CLOCK
        )
        weatherService.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun reloadFromPrefs() {
        val settings = weatherService.loadSettings()
        _uiState.value = WeatherUiState(
            settings = settings,
            data = weatherService.getCachedWeather(settings.cityName)
        )
        if (settings.enabled) {
            refresh(forceRefresh = false)
        }
    }
}
