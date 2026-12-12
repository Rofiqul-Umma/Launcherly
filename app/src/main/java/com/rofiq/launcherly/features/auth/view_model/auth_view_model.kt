package com.rofiq.launcherly.features.auth.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.auth.model.UserModel
import com.rofiq.launcherly.features.auth.service.AuthService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(val service: AuthService) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthInitial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    private val errorCounter = AtomicLong(0L)

    fun checkLogin() {
        viewModelScope.launch {
            _authState.value = AuthLoading
            val response = service.checkLogin()
            _authState.value = if (response.isSuccess) {
                AuthAuthenticated
            } else {
                AuthUnauthenticated(
                    message = "Device unauthenticated, please register first to continue",
                    eventId = errorCounter.incrementAndGet()
                )
            }
        }
    }

    fun signIn(username: String) {
        viewModelScope.launch {
            try {
                val trimmed = username.trim()
                if (trimmed.isEmpty()) {
                    _authState.value = AuthUnauthenticated(
                        message = "Access code cannot be empty",
                        eventId = errorCounter.incrementAndGet()
                    )
                    return@launch
                }

                if (trimmed != "KURA1234") {
                    _authState.value = AuthUnauthenticated(
                        message = "Invalid Access code",
                        eventId = errorCounter.incrementAndGet()
                    )
                    return@launch
                }

                _authState.value = AuthLoading
                val user = UserModel(trimmed)
                val response = service.signIn(user)
                _authState.value = if (response.isSuccess) {
                    AuthAuthenticated
                } else {
                    AuthUnauthenticated(
                        message = "Device unauthenticated, please register first to continue",
                        eventId = errorCounter.incrementAndGet()
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthUnauthenticated(
                    message = e.message ?: "Error Sign In: Something went wrong",
                    eventId = errorCounter.incrementAndGet()
                )
            }
        }
    }
}