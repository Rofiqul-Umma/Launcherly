package com.rofiq.launcherly.features.auth.service

import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.auth.model.UserModel
import com.rofiq.launcherly.features.auth.model.toJson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthService @Inject constructor(
    val sharedPrefs: SharedPrefsHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun signIn(user: UserModel): Result<Unit> {
        return withContext(ioDispatcher) {
            try {
                sharedPrefs.saveString("user_data", user.toJson())
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun checkLogin(): Result<Unit> {
        return withContext(ioDispatcher) {
            try {
                val data = sharedPrefs.getString("user_data")
                if (data.isEmpty()) {
                    Result.failure(Exception("User not found"))
                } else {
                    Result.success(Unit)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}