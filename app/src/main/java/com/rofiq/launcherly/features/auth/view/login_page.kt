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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.rofiq.launcherly.common.widgets.LoadingIndicator
import com.rofiq.launcherly.features.auth.service.GoogleCredentialHelper
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthLoading
import com.rofiq.launcherly.features.auth.view_model.AuthState
import com.rofiq.launcherly.features.auth.view_model.AuthUnauthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel
import kotlinx.coroutines.launch

private val LoginObsidian = Color(0xFF0B0E14)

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
        if (authState is AuthAuthenticated) {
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
                authState = authState,
                isLoading = isLoading,
                onSignInClick = onSignInClick
            )
        }
    }
}

@Composable
private fun SplitHeroLogin(
    authState: AuthState,
    isLoading: Boolean,
    onSignInClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginObsidian)
    ) {
        Box(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight()
        ) {
            Image(
                painter = painterResource(id = R.raw.default_background_image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                LoginObsidian.copy(alpha = 0.30f),
                                LoginObsidian.copy(alpha = 0.55f),
                                LoginObsidian
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                LoginObsidian.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(56.dp)
            ) {
                LauncherlyLogoBadge()
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Launcherly",
                    style = TVTypography.HeaderLarge.copy(
                        color = TVColors.OnSurface,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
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
                .weight(0.45f)
                .fillMaxHeight()
                .background(LoginObsidian)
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

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Uses the Google account on this TV",
                style = TVTypography.BodySmall.copy(
                    color = TVColors.OnSurfaceSecondary,
                    fontSize = 13.sp
                )
            )

            AuthErrorNotificationSlot(authState = authState)
        }
    }
}

@Composable
private fun LauncherlyLogoBadge() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.launcherly_icon),
            contentDescription = "Launcherly Logo",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GoogleSignInPillButton(
    isLoading: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val buttonFocusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = buttonFocusRequester,
            isAlreadyFocused = { isFocused }
        )
    }

    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "GoogleSignInButtonScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(54.dp)
            .testTag("google_sign_in_button")
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .focusRequester(buttonFocusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(enabled = !isLoading, onConfirm = onConfirm)
            .focusable()
            .clip(CircleShape)
            .background(Color.White, CircleShape)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .padding(horizontal = 24.dp)
    ) {
        if (isLoading) {
            LoadingIndicator(size = 24)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Signing in...",
                style = TVTypography.BodyLarge.copy(
                    color = LoginObsidian,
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
                    color = LoginObsidian,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

@Composable
private fun AuthErrorNotificationSlot(authState: AuthState) {
    val unauthenticated = authState as? AuthUnauthenticated ?: return
    if (unauthenticated.message == AuthViewModel.INITIAL_SIGN_IN_PROMPT ||
        unauthenticated.message == "Signed out"
    ) {
        return
    }

    Spacer(modifier = Modifier.height(20.dp))
    CardNotification(
        message = unauthenticated.message,
        icon = Icons.Default.Error,
        eventId = unauthenticated.eventId
    )
}
