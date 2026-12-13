package com.rofiq.launcherly.features.tv_channels.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.model.TvChannelsSettings
import com.rofiq.launcherly.features.tv_channels.model.filterVisibleChannels
import com.rofiq.launcherly.features.tv_channels.service.TvChannelsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class TvChannelsUiState(
    val hasPermission: Boolean = false,
    val isLoading: Boolean = false,
    val allChannels: List<TvChannelRow> = emptyList(),
    val visibleChannels: List<TvChannelRow> = emptyList(),
    val settings: TvChannelsSettings = TvChannelsSettings(),
)

@HiltViewModel
class TvChannelsViewModel @Inject constructor(
    private val service: TvChannelsService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TvChannelsUiState())
    val uiState: StateFlow<TvChannelsUiState> = _uiState.asStateFlow()

    init {
        refreshChannels()
    }

    fun refreshChannels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val updated = withContext(Dispatchers.IO) {
                val settings = service.loadSettings()
                val hasPermission = service.hasTvListingsPermission()
                val allChannels = if (hasPermission) service.fetchChannels() else emptyList()
                val visibleChannels = filterVisibleChannels(allChannels, settings)
                TvChannelsUiState(
                    hasPermission = hasPermission,
                    isLoading = false,
                    allChannels = allChannels,
                    visibleChannels = visibleChannels,
                    settings = settings
                )
            }
            _uiState.value = updated
        }
    }

    fun toggleShowChannelsOnHome() {
        val current = _uiState.value
        val nextSettings = current.settings.copy(
            showChannelsOnHome = !current.settings.showChannelsOnHome
        )
        service.saveSettings(nextSettings)
        _uiState.value = current.copy(
            settings = nextSettings,
            visibleChannels = filterVisibleChannels(current.allChannels, nextSettings)
        )
    }

    fun toggleChannelVisibility(channelKey: String) {
        val current = _uiState.value
        val nextHidden = current.settings.hiddenChannelKeys.toMutableSet().apply {
            if (!add(channelKey)) {
                remove(channelKey)
            }
        }.toSet()
        val nextSettings = current.settings.copy(hiddenChannelKeys = nextHidden)
        service.saveSettings(nextSettings)
        _uiState.value = current.copy(
            settings = nextSettings,
            visibleChannels = filterVisibleChannels(current.allChannels, nextSettings)
        )
    }

    fun openProgram(program: TvChannelProgram) {
        service.launchProgram(program)
    }
}
