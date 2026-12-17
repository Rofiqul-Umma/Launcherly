package com.rofiq.launcherly.features.parental_controls.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.parental_controls.model.ParentalControlsState
import com.rofiq.launcherly.features.parental_controls.service.ParentalControlsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ParentalControlsViewModel @Inject constructor(
    private val service: ParentalControlsService,
) : ViewModel() {

    private val _state = MutableStateFlow(service.loadState())
    val state: StateFlow<ParentalControlsState> = _state.asStateFlow()

    fun refreshState() {
        _state.value = service.loadState()
    }

    fun setPin(pin: String): Boolean {
        val ok = service.setPin(pin)
        if (ok) {
            _state.value = service.loadState()
        }
        return ok
    }

    fun clearPin() {
        service.clearPin()
        _state.value = service.loadState()
    }

    fun verifyPin(pin: String): Boolean = service.verify(pin)

    fun toggleLockSettings() {
        val current = _state.value
        if (!current.hasPin) return
        service.setLockSettingsWithPin(!current.lockSettingsWithPin)
        _state.value = service.loadState()
    }

    fun setKidsModeEnabled(enabled: Boolean) {
        service.setKidsModeEnabled(enabled)
        _state.value = service.loadState()
    }

    fun toggleKidsAllowedPackage(packageName: String) {
        service.toggleKidsAllowedPackage(packageName)
        _state.value = service.loadState()
    }
}
