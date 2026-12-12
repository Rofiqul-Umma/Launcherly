package com.rofiq.launcherly.features.auth.view_model

interface AuthState

// initial state
object AuthInitial : AuthState

// loading state
object AuthLoading : AuthState

// authenticated state
object AuthAuthenticated : AuthState

// unauthenticated state
data class AuthUnauthenticated(
    val message: String,
    val eventId: Long = System.nanoTime()
) : AuthState
