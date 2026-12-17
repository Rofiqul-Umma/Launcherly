package com.rofiq.launcherly.features.tv_inputs.view_model

import android.media.tv.TvInputManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.tv_inputs.model.TvInputItem
import com.rofiq.launcherly.features.tv_inputs.model.TvInputsUiState
import com.rofiq.launcherly.features.tv_inputs.service.TvInputService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TvInputsViewModel @Inject constructor(
    private val tvInputService: TvInputService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TvInputsUiState(isLoading = true))
    val uiState: StateFlow<TvInputsUiState> = _uiState.asStateFlow()

    private var tvInputCallback: TvInputManager.TvInputCallback? = null
    private var clearMessageJob: Job? = null

    init {
        refreshInputs()
        tvInputCallback = tvInputService.registerCallback {
            refreshInputs()
        }
    }

    fun refreshInputs() {
        val (inputs, isDemo) = tvInputService.fetchInputs()
        _uiState.update { current ->
            current.copy(
                inputs = inputs,
                isDemoMode = isDemo,
                isLoading = false
            )
        }
    }

    fun selectInput(item: TvInputItem) {
        val message = tvInputService.switchToInput(item).fold(
            onSuccess = { it },
            onFailure = { "Unable to switch to ${item.label}" }
        )
        _uiState.update { it.copy(statusMessage = message) }
        clearMessageJob?.cancel()
        clearMessageJob = viewModelScope.launch {
            delay(3_500L)
            _uiState.update { it.copy(statusMessage = null) }
        }
    }

    override fun onCleared() {
        clearMessageJob?.cancel()
        tvInputService.unregisterCallback(tvInputCallback)
        tvInputCallback = null
        super.onCleared()
    }
}
