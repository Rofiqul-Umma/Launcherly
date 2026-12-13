package com.rofiq.launcherly.features.auth.service

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.rofiq.launcherly.R
import java.security.MessageDigest
import java.util.UUID

internal fun createHashedNonce(rawNonce: String = UUID.randomUUID().toString()): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray())
    return digest.joinToString(separator = "") { "%02x".format(it) }
}

class GoogleCredentialHelper(private val context: Context) {

    suspend fun clearCredentialState() {
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    suspend fun requestIdToken(): Result<String> {
        return try {
            val credentialManager = CredentialManager.create(context)
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
            val googleOption = GetSignInWithGoogleOption.Builder(
                context.getString(R.string.default_web_client_id)
            )
                .setNonce(createHashedNonce())
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val response = credentialManager.getCredential(context, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleIdTokenCredential.idToken)
            } else {
                Result.failure(IllegalStateException("Unexpected credential type returned"))
            }
        } catch (_: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("Sign-in cancelled"))
        } catch (_: NoCredentialException) {
            Result.failure(
                IllegalStateException(
                    "No Google account on this TV. Add one in Settings → Accounts & Sign In."
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Google sign-in failed: ${e.message ?: "Unknown error"}")
            )
        }
    }
}
