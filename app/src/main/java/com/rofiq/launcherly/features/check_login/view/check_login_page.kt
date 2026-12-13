package com.rofiq.launcherly.features.check_login.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.R
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.auth.view.AUTH_ARTWORK_FRACTION
import com.rofiq.launcherly.features.auth.view.LauncherlyAuthArtwork
import com.rofiq.launcherly.features.auth.view.LauncherlyBrandLockup
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthGuest
import com.rofiq.launcherly.features.auth.view_model.AuthLoading
import com.rofiq.launcherly.features.auth.view_model.AuthUnauthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel

@Composable
fun CheckLoginPage(
    navController: NavController,
    authVM: AuthViewModel = hiltViewModel()
) {
    val authState by authVM.authState.collectAsState()

    LaunchedEffect(Unit) {
        authVM.checkLogin()
    }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthLoading -> {
                // Still checking authentication status
            }
            is AuthAuthenticated, is AuthGuest -> {
                // User is authenticated or in guest mode, navigate to home
                navController.navigate("home") {
                    popUpTo("check_login") { inclusive = true }
                }
            }
            is AuthUnauthenticated -> {
                // User is not authenticated, navigate to login
                navController.navigate("login") {
                    popUpTo("check_login") { inclusive = true }
                }
            }
        }
    }

    LauncherlySplash()
}

@Composable
private fun LauncherlySplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.launcherly_auth_background)),
        contentAlignment = Alignment.Center
    ) {
        LauncherlyAuthArtwork(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(AUTH_ARTWORK_FRACTION)
                .fillMaxHeight()
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LauncherlyBrandLockup()
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FocusTileProgressIndicator()
                Text(
                    text = stringResource(R.string.launcherly_startup_status),
                    style = TVTypography.BodyRegular,
                    color = TVColors.OnSurfaceVariant
                )
            }
        }
    }
}
