package com.rofiq.launcherly.features.auth.service

import com.rofiq.launcherly.features.auth.model.AuthUser

interface AuthGateway {
    fun currentUser(): AuthUser?
    suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthUser>
    fun signOut()
    fun isGuestMode(): Boolean = false
    fun enterGuestMode() {}
    fun exitGuestMode() {}
}
