package com.rofiq.launcherly.features.parental_controls.view

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.parental_controls.view_model.ParentalControlsViewModel

private enum class PinSetupStage {
    NONE,
    ENTER_FIRST,
    CONFIRM_SECOND,
}

@Composable
fun ParentalControlsSettingsPage(
    @Suppress("UNUSED_PARAMETER") navController: NavController,
    parentalVM: ParentalControlsViewModel,
    homeVM: HomeViewModel,
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel,
) {
    val state by parentalVM.state.collectAsState()
    val allApps by homeVM.allApps.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()

    var pinSetupStage by remember { mutableStateOf(PinSetupStage.NONE) }
    var firstEnteredPin by remember { mutableStateOf("") }
    var pinMismatchError by remember { mutableStateOf<String?>(null) }

    val firstFocusRequester = remember { FocusRequester() }
    var firstFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        parentalVM.refreshState()
        homeVM.refreshApps()
        requestFocusSafely(
            focusRequester = firstFocusRequester,
            isAlreadyFocused = { firstFocused }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TvSettingsScreenShell(
            title = "Parental & Kids Mode",
            subtitle = "Protect Settings with a 4-digit PIN and curate apps for Kids Mode",
            launcherTheme = widgetSettings.launcherTheme
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                ) {
                    ParentalControlRow(
                        title = if (state.hasPin) "Change 4-Digit PIN" else "Set 4-Digit PIN",
                        description = if (state.hasPin) "PIN is configured" else "Required to lock Settings",
                        icon = Icons.Default.Pin,
                        focusRequester = firstFocusRequester,
                        onFocusChanged = { firstFocused = it },
                        onConfirm = {
                            firstEnteredPin = ""
                            pinMismatchError = null
                            pinSetupStage = PinSetupStage.ENTER_FIRST
                        }
                    )

                    if (state.hasPin) {
                        ParentalControlRow(
                            title = "Remove PIN",
                            description = "Disable PIN protection",
                            icon = Icons.Default.DeleteOutline,
                            onConfirm = { parentalVM.clearPin() }
                        )
                    }

                    ParentalControlRow(
                        title = "Lock Settings with PIN",
                        description = if (state.hasPin) {
                            "Ask for PIN before opening Settings"
                        } else {
                            "Set a 4-digit PIN first"
                        },
                        icon = Icons.Default.Lock,
                        enabled = state.hasPin,
                        badgeText = if (state.lockSettingsWithPin) "On" else "Off",
                        badgeActive = state.lockSettingsWithPin,
                        onConfirm = { parentalVM.toggleLockSettings() }
                    )

                    ParentalControlRow(
                        title = "Kids Mode",
                        description = "${state.kidsAllowedPackages.size} apps allowed on Home",
                        icon = Icons.Default.ChildCare,
                        badgeText = if (state.kidsModeEnabled) "On" else "Off",
                        badgeActive = state.kidsModeEnabled,
                        onConfirm = {
                            parentalVM.setKidsModeEnabled(!state.kidsModeEnabled)
                            homeVM.refreshApps()
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = "Kids Allowed Apps",
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = allApps,
                            key = { it.packageName }
                        ) { app ->
                            val isAllowed = app.packageName in state.kidsAllowedPackages
                            KidsAllowedAppRow(
                                app = app,
                                isAllowed = isAllowed,
                                onToggle = {
                                    parentalVM.toggleKidsAllowedPackage(app.packageName)
                                    if (state.kidsModeEnabled) {
                                        homeVM.refreshApps()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        when (pinSetupStage) {
            PinSetupStage.NONE -> Unit

            PinSetupStage.ENTER_FIRST -> {
                PinPadOverlay(
                    title = "Enter New 4-Digit PIN",
                    subtitle = "Use your TV remote to choose a PIN",
                    launcherTheme = widgetSettings.launcherTheme,
                    errorMessage = pinMismatchError,
                    onSubmitPin = { entered ->
                        firstEnteredPin = entered
                        pinMismatchError = null
                        pinSetupStage = PinSetupStage.CONFIRM_SECOND
                        true
                    },
                    onDismiss = { pinSetupStage = PinSetupStage.NONE }
                )
            }

            PinSetupStage.CONFIRM_SECOND -> {
                PinPadOverlay(
                    title = "Confirm 4-Digit PIN",
                    subtitle = "Re-enter the same PIN to save",
                    launcherTheme = widgetSettings.launcherTheme,
                    onSubmitPin = { confirmed ->
                        if (confirmed == firstEnteredPin && parentalVM.setPin(confirmed)) {
                            pinSetupStage = PinSetupStage.NONE
                            true
                        } else {
                            pinMismatchError = "PINs did not match. Try again."
                            pinSetupStage = PinSetupStage.ENTER_FIRST
                            false
                        }
                    },
                    onDismiss = { pinSetupStage = PinSetupStage.NONE }
                )
            }
        }
    }
}

@Composable
private fun ParentalControlRow(
    title: String,
    description: String,
    icon: ImageVector,
    enabled: Boolean = true,
    badgeText: String? = null,
    badgeActive: Boolean = false,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ParentalRowScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.50f
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(enabled = enabled, onConfirm = onConfirm)
            .focusable(enabled = enabled)
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) Color(0xFFF4F6FA) else TVColors.Surface.copy(alpha = 0.80f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = if (isFocused) Color(0xFF0E1117) else TVColors.SurfaceVariant,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isFocused) Color.White else TVColors.OnSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = TVTypography.BodyLarge.copy(
                        color = if (isFocused) Color(0xFF0E1117) else TVColors.OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = TVTypography.BodySmall.copy(
                        color = if (isFocused) Color(0xFF474E5A) else TVColors.OnSurfaceVariant,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (badgeText != null) {
            TvSettingsToggleBadge(
                text = badgeText,
                isActive = badgeActive,
                isOnLightSurface = isFocused
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun KidsAllowedAppRow(
    app: AppInfoModel,
    isAllowed: Boolean,
    onToggle: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "KidsAppRowScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onToggle)
            .focusable()
            .clip(RoundedCornerShape(14.dp))
            .background(
                color = if (isFocused) Color(0xFFF4F6FA) else TVColors.Surface.copy(alpha = 0.72f),
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (app.icon != null) {
                GlideImage(
                    model = app.icon,
                    contentDescription = app.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = app.name,
                style = TVTypography.BodyRegular.copy(
                    color = if (isFocused) Color(0xFF0E1117) else TVColors.OnSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        TvSettingsToggleBadge(
            text = if (isAllowed) "Allowed" else "Hidden",
            isActive = isAllowed,
            isOnLightSurface = isFocused
        )
    }
}
