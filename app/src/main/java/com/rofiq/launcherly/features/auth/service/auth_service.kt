package com.rofiq.launcherly.features.auth.service

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.auth.model.AuthUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthService @Inject constructor(
    private val auth: FirebaseAuth,
    private val sharedPrefs: SharedPrefsHelper,
) : AuthGateway {

    override fun currentUser(): AuthUser? = auth.currentUser?.toAuthUser()

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user?.toAuthUser()
                ?: return Result.failure(IllegalStateException("Firebase sign-in returned no user"))
            sharedPrefs.saveBoolean(KEY_AUTH_GUEST_MODE, false)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun signOut() {
        sharedPrefs.saveBoolean(KEY_AUTH_GUEST_MODE, false)
        auth.signOut()
    }

    override fun isGuestMode(): Boolean = sharedPrefs.getBoolean(KEY_AUTH_GUEST_MODE, false)

    override fun enterGuestMode() {
        sharedPrefs.saveBoolean(KEY_AUTH_GUEST_MODE, true)
    }

    override fun exitGuestMode() {
        sharedPrefs.saveBoolean(KEY_AUTH_GUEST_MODE, false)
    }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(
        uid = uid,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl?.toString(),
    )

    private companion object {
        const val KEY_AUTH_GUEST_MODE = "auth_guest_mode"
    }
}
