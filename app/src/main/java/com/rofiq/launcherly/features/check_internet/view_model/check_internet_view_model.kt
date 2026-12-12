package com.rofiq.launcherly.features.check_internet.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.check_internet.service.CheckInternetService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class CheckInternetViewModel @Inject constructor(
    val service: CheckInternetService
) : ViewModel() {

    private val _checkInternetState = MutableStateFlow<CheckInternetState>(CheckInternetInitial)
    val checkInternetState: StateFlow<CheckInternetState> = _checkInternetState.asStateFlow()

    private var unregisterCallback: (() -> Unit)? = null

    init {
        checkInternet()
    }

    fun checkInternet() {
        unregisterCallback?.invoke()
        try {
            _checkInternetState.value = CheckInternetLoading
            unregisterCallback = service.registerInternetCallback { isConnected ->
                _checkInternetState.value =
                    if (isConnected) CheckInternetIsConnected else CheckInternetIsNotConnected
            }
        } catch (e: Exception) {
            _checkInternetState.value =
                CheckInternetError(e.message ?: "Failed to check internet connection")
        }
    }

    override fun onCleared() {
        unregisterCallback?.invoke()
        unregisterCallback = null
        super.onCleared()
    }
}