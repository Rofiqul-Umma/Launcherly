package com.rofiq.launcherly.features.parental_controls.service

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.parental_controls.model.ParentalControlsState
import java.security.MessageDigest

fun isValidPin(pin: String): Boolean =
    pin.length == 4 && pin.all { it in '0'..'9' }

fun hashPin(pin: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

fun verifyPin(pin: String, storedHash: String): Boolean {
    if (!isValidPin(pin) || storedHash.isBlank()) return false
    return hashPin(pin) == storedHash
}

/**
 * Manages the optional 4-digit parental PIN, Settings lock, and Kids Mode allowed-app whitelist.
 */
class ParentalControlsService(
    private val sharedPrefs: SharedPrefsHelper,
) {
    private val gson = Gson()
    private val setType = object : TypeToken<List<String>>() {}.type

    fun loadState(): ParentalControlsState {
        val hasPin = sharedPrefs.getString(KEY_PIN_HASH, "").isNotBlank()
        val lockSettings = hasPin && sharedPrefs.getBoolean(KEY_LOCK_SETTINGS, false)
        val kidsMode = sharedPrefs.getBoolean(KEY_KIDS_MODE, false)
        val rawAllowed = sharedPrefs.getString(KEY_KIDS_ALLOWED_PACKAGES, "[]")
        val allowed = runCatching {
            gson.fromJson<List<String>>(rawAllowed, setType).orEmpty().toSet()
        }.getOrDefault(emptySet())
        return ParentalControlsState(
            hasPin = hasPin,
            lockSettingsWithPin = lockSettings,
            kidsModeEnabled = kidsMode,
            kidsAllowedPackages = allowed
        )
    }

    fun setPin(pin: String): Boolean {
        if (!isValidPin(pin)) return false
        sharedPrefs.saveString(KEY_PIN_HASH, hashPin(pin))
        return true
    }

    fun clearPin() {
        sharedPrefs.saveString(KEY_PIN_HASH, "")
        sharedPrefs.saveBoolean(KEY_LOCK_SETTINGS, false)
    }

    fun verify(pin: String): Boolean {
        val stored = sharedPrefs.getString(KEY_PIN_HASH, "")
        return verifyPin(pin, stored)
    }

    fun setLockSettingsWithPin(enabled: Boolean) {
        val hasPin = sharedPrefs.getString(KEY_PIN_HASH, "").isNotBlank()
        sharedPrefs.saveBoolean(KEY_LOCK_SETTINGS, enabled && hasPin)
    }

    fun setKidsModeEnabled(enabled: Boolean) {
        sharedPrefs.saveBoolean(KEY_KIDS_MODE, enabled)
    }

    fun setKidsAllowedPackages(packages: Set<String>) {
        sharedPrefs.saveString(KEY_KIDS_ALLOWED_PACKAGES, gson.toJson(packages.sorted()))
    }

    fun toggleKidsAllowedPackage(packageName: String): Set<String> {
        val updated = loadState().kidsAllowedPackages.toMutableSet().apply {
            if (!add(packageName)) remove(packageName)
        }.toSet()
        setKidsAllowedPackages(updated)
        return updated
    }

    private companion object {
        const val KEY_PIN_HASH = "parental_pin_sha256"
        const val KEY_LOCK_SETTINGS = "parental_lock_settings"
        const val KEY_KIDS_MODE = "parental_kids_mode"
        const val KEY_KIDS_ALLOWED_PACKAGES = "parental_kids_allowed_packages"
    }
}
