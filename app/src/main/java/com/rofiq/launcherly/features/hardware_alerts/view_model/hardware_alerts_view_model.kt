package com.rofiq.launcherly.features.hardware_alerts.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlert
import com.rofiq.launcherly.features.hardware_alerts.service.HardwareAlertsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HardwareAlertsViewModel @Inject constructor(
    private val service: HardwareAlertsService,
) : ViewModel() {

    private val _activeAlert = MutableStateFlow<HardwareAlert?>(null)
    val activeAlert: StateFlow<HardwareAlert?> = _activeAlert.asStateFlow()

    private var registration: HardwareAlertsService.Registration? = null
    private var dismissJob: Job? = null

    init {
        registration = service.registerListeners { alert ->
            showAlert(alert)
        }
    }

    fun showAlert(alert: HardwareAlert) {
        _activeAlert.value = alert
        dismissJob?.cancel()
        dismissJob = viewModelScope.launch {
            delay(10_000L)
            _activeAlert.value = null
        }
    }

    fun dismiss() {
        dismissJob?.cancel()
        _activeAlert.value = null
    }

    override fun onCleared() {
        dismissJob?.cancel()
        service.unregisterListeners(registration)
        registration = null
        super.onCleared()
    }
}
