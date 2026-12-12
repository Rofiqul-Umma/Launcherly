package com.rofiq.launcherly.features.home.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.home.service.HomeService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeService: HomeService,
) : ViewModel() {

    private val _homeState = MutableStateFlow<HomeState>(HomeInitialState)
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()

    private val _showAllApps = MutableStateFlow(false)
    val showAllApps: StateFlow<Boolean> = _showAllApps.asStateFlow()

    private var fetchJob: Job? = null

    init {
        fetchFavoriteApps()
    }

    fun setShowAllApps(showAll: Boolean) {
        if (_showAllApps.value == showAll && _homeState.value is HomeLoadedFetchAppState) return
        _showAllApps.value = showAll
        if (showAll) {
            fetchAllApps()
        } else {
            fetchFavoriteApps()
        }
    }

    fun toggleShowAllApps() {
        setShowAllApps(!_showAllApps.value)
    }

    fun refreshApps() {
        if (_showAllApps.value) {
            fetchAllApps()
        } else {
            fetchFavoriteApps()
        }
    }

    fun fetchFavoriteApps() {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                val apps = homeService.fetchFavoriteApps()
                _homeState.value =
                    if (apps.isEmpty()) HomeEmptyFetchAppsState
                    else HomeLoadedFetchAppState(apps)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _homeState.value = HomeErrorFetchAppsState(e.message ?: "Error fetching apps")
            }
        }
    }

    fun fetchAllApps() {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                val apps = homeService.fetchAllApps()
                _homeState.value =
                    if (apps.isEmpty()) HomeEmptyFetchAppsState
                    else HomeLoadedFetchAppState(apps)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _homeState.value = HomeErrorFetchAppsState(e.message ?: "Error fetching apps")
            }
        }
    }
}
