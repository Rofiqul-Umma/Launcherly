package com.rofiq.launcherly.features.auth.view_model

import com.rofiq.launcherly.features.auth.model.AuthUser

interface AuthState

// initial state
object AuthInitial : AuthState

// loading state
object AuthLoading : AuthState

// authenticated state
data class AuthAuthenticated(val user: AuthUser) : AuthState

// guest mode state (device without Google sign-in)
object AuthGuest : AuthState

// unauthenticated state
data class AuthUnauthenticated(
    val message: String,
    val eventId: Long = System.nanoTime()
) : AuthState
