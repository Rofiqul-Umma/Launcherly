package com.rofiq.launcherly.features.fetch_date_time.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.clock_settings.service.ClockSettingsService
import com.rofiq.launcherly.features.fetch_date_time.model.FetchDateTimeModel
import com.rofiq.launcherly.features.fetch_date_time.service.FetchDateTimeService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FetchDateTimeViewModel @Inject constructor(
    val service: FetchDateTimeService,
    private val clockSettingsService: ClockSettingsService
) : ViewModel() {

    private val _fetchDateTimeState = MutableStateFlow<FetchDateTimeState>(FetchDateTimeInitial)
    val fetchDateTimeState: StateFlow<FetchDateTimeState> = _fetchDateTimeState.asStateFlow()

    init {
        startDateTimeTicker()
    }

    fun fetchCurrentDateTime() {
        updateCurrentDateTime()
    }

    private fun startDateTimeTicker() {
        viewModelScope.launch {
            clockSettingsService.settings.collectLatest { settings ->
                if (settings.hideDateTime) return@collectLatest
                val showSeconds = settings.clockStyle.pattern.contains("s")
                while (true) {
                    updateCurrentDateTime()
                    val now = System.currentTimeMillis()
                    val delayMs = if (showSeconds) {
                        1_000L - (now % 1_000L)
                    } else {
                        60_000L - (now % 60_000L)
                    }
                    delay(delayMs.milliseconds)
                }
            }
        }
    }

    private fun updateCurrentDateTime() {
        try {
            val date = service.getCurrentDate()
            val time = service.getCurrentTime()
            _fetchDateTimeState.value = FetchDateTimeSuccess(FetchDateTimeModel(date, time))
        } catch (e: Exception) {
            _fetchDateTimeState.value =
                FetchDateTimeFailed(e.message ?: "Error fetching date and time")
        }
    }
}
