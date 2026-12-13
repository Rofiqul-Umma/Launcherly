package com.rofiq.launcherly

import com.rofiq.launcherly.features.auth.model.AuthUser
import com.rofiq.launcherly.features.auth.service.AuthGateway
import com.rofiq.launcherly.features.auth.service.createHashedNonce
import com.rofiq.launcherly.features.auth.service.formatFirebaseAuthError
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthGuest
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeGateway: FakeAuthGateway
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeGateway = FakeAuthGateway()
        viewModel = AuthViewModel(fakeGateway)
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
    fun `checkLogin emits unauthenticated when no user is signed in`() = runTest(testDispatcher) {
        fakeGateway.storedUser = null
        viewModel.checkLogin()
        val state = viewModel.authState.value
        assertTrue(state is AuthUnauthenticated)
        assertEquals(AuthViewModel.INITIAL_SIGN_IN_PROMPT, (state as AuthUnauthenticated).message)
    }

    @Test
    fun `checkLogin emits authenticated when user exists`() = runTest(testDispatcher) {
        val user = AuthUser(
            uid = "uid-1",
            displayName = "Rofiq",
            email = "rofiqulumma@gmail.com",
            photoUrl = null
        )
        fakeGateway.storedUser = user
        viewModel.checkLogin()
        assertEquals(AuthAuthenticated(user), viewModel.authState.value)
    }

    @Test
    fun `signInWithGoogleIdToken with blank token emits error without calling gateway`() = runTest(testDispatcher) {
        viewModel.signInWithGoogleIdToken("   ")
        advanceUntilIdle()
        val state = viewModel.authState.value
        assertTrue(state is AuthUnauthenticated)
        assertEquals("Google ID token cannot be empty", (state as AuthUnauthenticated).message)
        assertEquals(0, fakeGateway.signInCalls)
    }

    @Test
    fun `signInWithGoogleIdToken success emits authenticated user`() = runTest(testDispatcher) {
        val user = AuthUser(
            uid = "uid-2",
            displayName = "TV User",
            email = "rofiqulumma@gmail.com",
            photoUrl = "https://example.com/avatar.png"
        )
        fakeGateway.nextSignInResult = Result.success(user)

        viewModel.signInWithGoogleIdToken("valid-token")
        advanceUntilIdle()

        assertEquals(1, fakeGateway.signInCalls)
        assertEquals(AuthAuthenticated(user), viewModel.authState.value)
    }

    @Test
    fun `gateway failure twice emits unauthenticated with distinct eventIds`() = runTest(testDispatcher) {
        fakeGateway.nextSignInResult = Result.failure(IllegalStateException("Network error"))

        viewModel.signInWithGoogleIdToken("token-1")
        advanceUntilIdle()
        val first = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Network error", first.message)

        viewModel.signInWithGoogleIdToken("token-2")
        advanceUntilIdle()
        val second = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Network error", second.message)
        assertNotEquals(first.eventId, second.eventId)
    }

    @Test
    fun `onGoogleSignInError emits error message`() = runTest(testDispatcher) {
        viewModel.onGoogleSignInError("Sign-in cancelled")
        val state = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Sign-in cancelled", state.message)
    }

    @Test
    fun `signOut clears user and emits unauthenticated`() = runTest(testDispatcher) {
        val user = AuthUser("uid-3", "TV", "tv@example.com", null)
        fakeGateway.storedUser = user

        viewModel.signOut()

        assertNull(fakeGateway.currentUser())
        val state = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Signed out", state.message)
    }

    @Test
    fun `continueAsGuest enters guest mode and checkLogin restores AuthGuest`() = runTest(testDispatcher) {
        viewModel.continueAsGuest()
        assertEquals(AuthGuest, viewModel.authState.value)
        assertTrue(fakeGateway.isGuestMode())

        val restoredVm = AuthViewModel(fakeGateway)
        restoredVm.checkLogin()
        assertEquals(AuthGuest, restoredVm.authState.value)
    }

    @Test
    fun `signOut exits guest mode and emits unauthenticated`() = runTest(testDispatcher) {
        viewModel.continueAsGuest()
        viewModel.signOut()

        assertTrue(!fakeGateway.isGuestMode())
        val state = viewModel.authState.value as AuthUnauthenticated
        assertEquals("Signed out", state.message)
    }

    @Test
    fun `createHashedNonce returns 64-char hex sha256 and varies per invocation`() {
        val known = createHashedNonce("abc")
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", known)
        assertEquals(64, known.length)

        val first = createHashedNonce()
        val second = createHashedNonce()
        assertEquals(64, first.length)
        assertEquals(64, second.length)
        assertNotEquals(first, second)
    }

    @Test
    fun `formatFirebaseAuthError rewrites stale token errors and preserves normal errors`() {
        val staleError = IllegalStateException(
            "The supplied auth credential is incorrect, malformed or has expired. [ ID Token issued at 1797153550 is stale to sign-in. ]"
        )
        assertEquals(
            "Google sign-in token expired. Make sure your TV's Date & Time is set to Automatic, then try signing in again.",
            formatFirebaseAuthError(staleError)
        )

        assertEquals("Network error", formatFirebaseAuthError(IllegalStateException("Network error")))
        assertEquals("Google sign-in failed", formatFirebaseAuthError(IllegalStateException("   ")))
        assertEquals("Google sign-in failed", formatFirebaseAuthError(RuntimeException()))
    }
}

private class FakeAuthGateway : AuthGateway {
    var storedUser: AuthUser? = null
    var guestMode: Boolean = false
    var nextSignInResult: Result<AuthUser> = Result.failure(IllegalStateException("Not configured"))
    var signInCalls: Int = 0

    override fun currentUser(): AuthUser? = storedUser

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<AuthUser> {
        signInCalls++
        if (nextSignInResult.isSuccess) {
            storedUser = nextSignInResult.getOrNull()
            guestMode = false
        }
        return nextSignInResult
    }

    override fun signOut() {
        storedUser = null
        guestMode = false
    }

    override fun isGuestMode(): Boolean = guestMode

    override fun enterGuestMode() {
        guestMode = true
    }

    override fun exitGuestMode() {
        guestMode = false
    }
}
