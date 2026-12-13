package com.rofiq.launcherly.features.launch_app.view_model

import android.util.Log
import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.launch_app.service.LaunchAppService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class LaunchAppViewModel @Inject constructor(private val service: LaunchAppService) : ViewModel() {

    private val _launchAppState = MutableStateFlow<LaunchAppState>(LaunchAppInitial)
    val launchAppState: StateFlow<LaunchAppState> = _launchAppState.asStateFlow()
    private var launchJob: Job? = null

    @MainThread
    fun launchApp(packageName: String) {
        if (_launchAppState.value is LaunchAppLoading) return

        launchJob?.cancel()
        _launchAppState.value = LaunchAppLoading(packageName)
        launchJob = viewModelScope.launch {
            val resetAfter = try {
                // Give the selected tile time to draw its launch indicator before handing off.
                delay(160.milliseconds)
                service.launchApp(packageName)
                _launchAppState.value = LaunchAppSuccess
                1.seconds
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LAUNCH_APP", "Error launching $packageName", e)
                _launchAppState.value = LaunchAppError(e.message ?: "Error launching app")
                3.seconds
            }
            delay(resetAfter)
            _launchAppState.value = LaunchAppInitial
        }
    }

    @MainThread
    fun cancelPendingLaunch() {
        if (_launchAppState.value !is LaunchAppLoading) return

        launchJob?.cancel()
        _launchAppState.value = LaunchAppInitial
    }
}
