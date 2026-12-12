package com.rofiq.launcherly

import android.content.ContextWrapper
import android.content.SharedPreferences
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.auth.service.AuthService
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthInitial
import com.rofiq.launcherly.features.auth.view_model.AuthUnauthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val fakeContext = object : ContextWrapper(null) {
            private val prefs = InMemorySharedPreferences()
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
        }
        val prefsHelper = SharedPrefsHelper(fakeContext)
        viewModel = AuthViewModel(AuthService(prefsHelper, testDispatcher))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state does not auto-run checkLogin`() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertEquals(AuthInitial, viewModel.authState.value)
    }

    @Test
    fun `signIn with empty or whitespace code emits empty code error`() = runTest(testDispatcher) {
        viewModel.signIn("   ")
        advanceUntilIdle()
        val state = viewModel.authState.value
        assertTrue(state is AuthUnauthenticated)
        assertEquals("Access code cannot be empty", (state as AuthUnauthenticated).message)
    }

    @Test
    fun `signIn with invalid code emits invalid error with unique eventId`() = runTest(testDispatcher) {
        viewModel.signIn("WRONG")
        advanceUntilIdle()
        val first = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Invalid Access code", first.message)

        viewModel.signIn("WRONG")
        advanceUntilIdle()
        val second = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Invalid Access code", second.message)
        assertNotEquals(first.eventId, second.eventId)
    }

    @Test
    fun `signIn with valid code authenticates and checkLogin succeeds`() = runTest(testDispatcher) {
        viewModel.signIn(" KURA1234 ")
        advanceUntilIdle()
        assertEquals(AuthAuthenticated, viewModel.authState.value)

        viewModel.checkLogin()
        advanceUntilIdle()
        assertEquals(AuthAuthenticated, viewModel.authState.value)
    }
}

private class InMemorySharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? =
        (map[key] as? String) ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        (map[key] as? MutableSet<String>) ?: defValues

    override fun getInt(key: String?, defValue: Int): Int = (map[key] as? Int) ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = (map[key] as? Long) ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = (map[key] as? Float) ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
        (map[key] as? Boolean) ?: defValue

    override fun contains(key: String?): Boolean = map.containsKey(key)

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clearAll = false

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putStringSet(
            key: String?,
            values: MutableSet<String>?
        ): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = values
        }

        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = value
        }

        override fun remove(key: String?): SharedPreferences.Editor = apply {
            if (key != null) pending[key] = null
        }

        override fun clear(): SharedPreferences.Editor = apply { clearAll = true }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun apply() {
            if (clearAll) map.clear()
            for ((k, v) in pending) {
                if (v == null) map.remove(k) else map[k] = v
            }
        }
    }

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) {}

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) {}
}
