package com.rofiq.launcherly.features.home.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.home.model.AppInfoModel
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

    private val _allApps = MutableStateFlow<List<AppInfoModel>>(emptyList())
    val allApps: StateFlow<List<AppInfoModel>> = _allApps.asStateFlow()

    private val _hiddenApps = MutableStateFlow<List<AppInfoModel>>(emptyList())
    val hiddenApps: StateFlow<List<AppInfoModel>> = _hiddenApps.asStateFlow()

    private var fetchJob: Job? = null

    init {
        refreshApps()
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
                val allVisible = homeService.fetchInstalledApps()
                _allApps.value = allVisible
                _hiddenApps.value = homeService.fetchHiddenApps()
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
                _allApps.value = apps
                _hiddenApps.value = homeService.fetchHiddenApps()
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

    fun isFavorite(packageName: String): Boolean = homeService.isFavoriteApp(packageName)

    fun moveApp(packageName: String, delta: Int) {
        val currentVisible = (_homeState.value as? HomeLoadedFetchAppState)
            ?.apps
            ?.map { it.packageName }
            ?: _allApps.value.map { it.packageName }
        homeService.moveApp(packageName, currentVisible, delta)
        refreshApps()
    }

    fun toggleFavorite(app: AppInfoModel): Boolean {
        val nowFavorite = homeService.toggleFavoriteApp(app)
        refreshApps()
        return nowFavorite
    }

    fun hideApp(packageName: String) {
        homeService.hideApp(packageName)
        refreshApps()
    }

    fun unhideApp(packageName: String) {
        homeService.unhideApp(packageName)
        refreshApps()
    }

    fun openAppInfo(packageName: String) {
        homeService.openAppInfo(packageName)
    }

    fun uninstallApp(packageName: String) {
        homeService.uninstallApp(packageName)
    }
}
