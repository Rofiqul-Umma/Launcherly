package com.rofiq.launcherly.features.auth.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rofiq.launcherly.features.auth.service.AuthGateway
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val gateway: AuthGateway,
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthInitial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    private val errorCounter = AtomicLong(0L)

    fun checkLogin() {
        val current = gateway.currentUser()
        _authState.value = when {
            current != null -> AuthAuthenticated(current)
            gateway.isGuestMode() -> AuthGuest
            else -> AuthUnauthenticated(
                message = INITIAL_SIGN_IN_PROMPT,
                eventId = errorCounter.incrementAndGet()
            )
        }
    }

    fun continueAsGuest() {
        gateway.enterGuestMode()
        _authState.value = AuthGuest
    }

    fun signInWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            val trimmed = idToken.trim()
            if (trimmed.isEmpty()) {
                _authState.value = AuthUnauthenticated(
                    message = "Google ID token cannot be empty",
                    eventId = errorCounter.incrementAndGet()
                )
                return@launch
            }

            _authState.value = AuthLoading
            val result = gateway.signInWithGoogleIdToken(trimmed)
            _authState.value = result.fold(
                onSuccess = { user -> AuthAuthenticated(user) },
                onFailure = { error ->
                    AuthUnauthenticated(
                        message = error.message ?: "Google sign-in failed",
                        eventId = errorCounter.incrementAndGet()
                    )
                }
            )
        }
    }

    fun onGoogleSignInError(message: String) {
        _authState.value = AuthUnauthenticated(
            message = message.ifBlank { "Google sign-in failed" },
            eventId = errorCounter.incrementAndGet()
        )
    }

    fun signOut() {
        gateway.exitGuestMode()
        gateway.signOut()
        _authState.value = AuthUnauthenticated(
            message = "Signed out",
            eventId = errorCounter.incrementAndGet()
        )
    }

    companion object {
        const val INITIAL_SIGN_IN_PROMPT = "Sign in with Google to continue"
    }
}
