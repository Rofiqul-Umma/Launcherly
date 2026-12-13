package com.rofiq.launcherly.features.auth.view

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.R
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.CardNotification
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.auth.service.GoogleCredentialHelper
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthGuest
import com.rofiq.launcherly.features.auth.view_model.AuthLoading
import com.rofiq.launcherly.features.auth.view_model.AuthState
import com.rofiq.launcherly.features.auth.view_model.AuthUnauthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginPage(
    authVM: AuthViewModel = hiltViewModel(),
    navController: NavController,
) {
    val authState by authVM.authState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCredentialBusy by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthAuthenticated || authState is AuthGuest) {
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    val isLoading = isCredentialBusy || authState is AuthLoading
    val onSignInClick: () -> Unit = {
        if (!isLoading) {
            isCredentialBusy = true
            scope.launch {
                val result = GoogleCredentialHelper(context).requestIdToken()
                isCredentialBusy = false
                result.fold(
                    onSuccess = { token -> authVM.signInWithGoogleIdToken(token) },
                    onFailure = { error ->
                        authVM.onGoogleSignInError(error.message ?: "Google sign-in failed")
                    }
                )
            }
        }
    }

    Scaffold(containerColor = TVColors.Background) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .testTag("login_screen")
        ) {
            SplitHeroLogin(
                isLoading = isLoading,
                onSignInClick = onSignInClick,
                onContinueAsGuest = {
                    if (!isLoading) authVM.continueAsGuest()
                }
            )

            AuthErrorNotificationSlot(
                authState = authState,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 48.dp, vertical = 28.dp)
            )
        }
    }
}

@Composable
private fun SplitHeroLogin(
    isLoading: Boolean,
    onSignInClick: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val background = colorResource(R.color.launcherly_auth_background)
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        Box(
            modifier = Modifier
                .weight(AUTH_ARTWORK_FRACTION)
                .fillMaxHeight()
        ) {
            LauncherlyAuthArtwork(Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(56.dp)
            ) {
                LauncherlyBrandLockup()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "A calm, customizable home screen built for Android TV.",
                    style = TVTypography.BodyLarge.copy(
                        color = TVColors.OnSurface.copy(alpha = 0.82f),
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .weight(1f - AUTH_ARTWORK_FRACTION)
                .fillMaxHeight()
                .padding(horizontal = 56.dp)
        ) {
            Text(
                text = "Sign in",
                style = TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Connect your Google account to unlock your personalized TV dock, widgets, and channels.",
                style = TVTypography.BodyRegular.copy(
                    color = TVColors.OnSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            GoogleSignInPillButton(
                isLoading = isLoading,
                onConfirm = onSignInClick,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            GuestContinuePillButton(
                enabled = !isLoading,
                onConfirm = onContinueAsGuest,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Uses the Google account on this TV, or continue offline as guest",
                style = TVTypography.BodySmall.copy(
                    color = TVColors.OnSurfaceSecondary,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
private fun GoogleSignInPillButton(
    isLoading: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = colorResource(R.color.launcherly_auth_background)
    val buttonFocusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = buttonFocusRequester,
            isAlreadyFocused = { isFocused }
        )
    }

    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "GoogleSignInButtonScale"
    )

    // Outer halo ring with a 3dp gap makes focus unmistakable around the solid white pill.
    Box(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(
                if (isFocused) {
                    Modifier.border(2.5.dp, Color(0xFFC8F761), CircleShape)
                } else {
                    Modifier.border(1.dp, Color.Transparent, CircleShape)
                }
            )
            .padding(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("google_sign_in_button")
                .focusRequester(buttonFocusRequester)
                .onFocusChanged { isFocused = it.isFocused }
                .onTvConfirm(enabled = !isLoading, onConfirm = onConfirm)
                .focusable()
                .clip(CircleShape)
                .background(Color.White, CircleShape)
                .padding(horizontal = 24.dp)
        ) {
            if (isLoading) {
                FocusTileProgressIndicator(color = Color(0xFF456117))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Signing in...",
                    style = TVTypography.BodyLarge.copy(
                        color = contentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_google_g),
                    contentDescription = "Google",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Sign in with Google",
                    style = TVTypography.BodyLarge.copy(
                        color = contentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun GuestContinuePillButton(
    enabled: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "GuestContinueScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .testTag("guest_sign_in_button")
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(enabled = enabled, onConfirm = onConfirm)
            .focusable()
            .clip(CircleShape)
            .background(
                color = if (isFocused) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
                shape = CircleShape
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.22f),
                shape = CircleShape
            )
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Continue without signing in",
            style = TVTypography.BodyLarge.copy(
                color = if (isFocused) Color.White else TVColors.OnSurfaceVariant,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        )
    }
}

@Composable
private fun AuthErrorNotificationSlot(
    authState: AuthState,
    modifier: Modifier = Modifier,
) {
    val unauthenticated = authState as? AuthUnauthenticated ?: return
    if (unauthenticated.message == AuthViewModel.INITIAL_SIGN_IN_PROMPT ||
        unauthenticated.message == "Signed out"
    ) {
        return
    }

    CardNotification(
        message = unauthenticated.message,
        icon = Icons.Default.Error,
        eventId = unauthenticated.eventId,
        iconContentDescription = "Sign-in error",
        modifier = modifier
    )
}
