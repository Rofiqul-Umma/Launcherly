package com.rofiq.launcherly.features.guided_settings.view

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvConfirmDialog
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.common.widgets.tvSettingsBackgroundColor
import com.rofiq.launcherly.features.auth.service.GoogleCredentialHelper
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthGuest
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.device_manager.view_model.DeviceManagerViewModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import kotlinx.coroutines.launch

data class SettingsItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val action: () -> Unit,
)

@Composable
fun GuidedSettingsStep(
    deviceManagerVM: DeviceManagerViewModel = hiltViewModel(),
    @Suppress("UNUSED_PARAMETER") clockSettingsVM: ClockSettingsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
    tvChannelsVM: TvChannelsViewModel = hiltViewModel(),
    authVM: AuthViewModel = hiltViewModel(),
    navController: NavController,
) {
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val channelsState by tvChannelsVM.uiState.collectAsState()
    val authState by authVM.authState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSignOutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        authVM.checkLogin()
    }

    val isSignedIn = authState is AuthAuthenticated
    val accountDescription = when (val state = authState) {
        is AuthAuthenticated -> state.user.email ?: "Signed in with Google"
        is AuthGuest -> "Guest mode · Sign in with Google"
        else -> "Sign in with Google"
    }

    val channelsDescription = when {
        !channelsState.hasPermission -> "Permission required · Show SmartTube & TV app rows"
        !channelsState.settings.showChannelsOnHome -> "Off · Hidden from Home screen"
        channelsState.allChannels.isEmpty() -> "No active channels found yet"
        else -> "${channelsState.visibleChannels.size} of ${channelsState.allChannels.size} channels active"
    }

    val settingsItems = listOf(
        SettingsItem(
            title = "System Settings",
            description = "Open device system settings",
            icon = Icons.Default.Settings,
            action = { deviceManagerVM.openSystemSettings() }
        ),
        SettingsItem(
            title = "Background Settings",
            description = "Change wallpaper and background",
            icon = Icons.Default.Wallpaper,
            action = { navController.navigate("background_settings") }
        ),
        SettingsItem(
            title = "Favorite Apps",
            description = "Select apps to display on home screen",
            icon = Icons.Default.Apps,
            action = { navController.navigate("favorite_apps_settings") }
        ),
        SettingsItem(
            title = "Home Widgets & Layout",
            description = "Theme, clock, date & app dock layout",
            icon = Icons.Default.Tune,
            action = { navController.navigate("home_widget_settings") }
        ),
        SettingsItem(
            title = "Home Channels",
            description = channelsDescription,
            icon = Icons.Default.LiveTv,
            action = { navController.navigate("tv_channels_settings") }
        ),
        SettingsItem(
            title = "Hidden Apps",
            description = "Restore apps hidden from Home & All Apps",
            icon = Icons.Default.VisibilityOff,
            action = { navController.navigate("hidden_apps_settings") }
        ),
        SettingsItem(
            title = "Parental & Kids Mode",
            description = "4-digit PIN lock & Kids Mode app filter",
            icon = Icons.Default.Lock,
            action = { navController.navigate("parental_controls_settings") }
        ),
        SettingsItem(
            title = "Backup & Restore",
            description = "Export or restore layout, favorites & settings",
            icon = Icons.Default.CloudUpload,
            action = { navController.navigate("backup_sync_settings") }
        ),
        SettingsItem(
            title = "Account",
            description = accountDescription,
            icon = Icons.Default.AccountCircle,
            action = {
                if (isSignedIn) {
                    showSignOutConfirm = true
                } else {
                    authVM.signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TwoPaneSettingsContent(
            settingsItems = settingsItems,
            showClockAndDate = true,
            isSignedIn = isSignedIn,
            launcherTheme = widgetSettings.launcherTheme
        )

        if (showSignOutConfirm) {
            TvConfirmDialog(
                title = "Sign out?",
                message = "You will return to the sign-in screen on this TV. Your layout and favorite apps stay saved.",
                confirmLabel = "Sign Out",
                cancelLabel = "Cancel",
                isDestructive = true,
                launcherTheme = widgetSettings.launcherTheme,
                onConfirm = {
                    showSignOutConfirm = false
                    scope.launch {
                        GoogleCredentialHelper(context).clearCredentialState()
                        authVM.signOut()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onDismiss = { showSignOutConfirm = false }
            )
        }
    }
}

@Composable
fun TwoPaneSettingsContent(
    settingsItems: List<SettingsItem>,
    showClockAndDate: Boolean,
    modifier: Modifier = Modifier,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    isSignedIn: Boolean = true,
) {
    var focusedIndex by rememberSaveable { mutableIntStateOf(0) }
    val rowFocusRequesters = remember(settingsItems.size) {
        List(settingsItems.size) { FocusRequester() }
    }
    var focusedRowIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(settingsItems.size) {
        if (settingsItems.isEmpty()) return@LaunchedEffect
        val targetIndex = focusedIndex.coerceIn(0, settingsItems.lastIndex)
        requestFocusSafely(
            focusRequester = rowFocusRequesters[targetIndex],
            isAlreadyFocused = { focusedRowIndex == targetIndex }
        )
    }

    val safeIndex = focusedIndex.coerceIn(0, (settingsItems.size - 1).coerceAtLeast(0))
    val activeItem = settingsItems.getOrNull(safeIndex) ?: return
    val helperHint = when (activeItem.title) {
        "System Settings" -> "Configure Android TV network, display, accounts, and system preferences."
        "Background Settings" -> "Pick a curated image, video wallpaper, or local media file for your Home screen."
        "Favorite Apps" -> "Choose which installed apps appear directly on your Home dock."
        "Home Widgets & Layout" -> "Choose Glassmorphism, Tizen TV OS, Fire TV, or Zen Mode, plus clock, date, and app dock layout."
        "Home Channels" -> "Manage Android TV content rows from SmartTube, YouTube, Plex, Kodi, and Watch Next below your app dock."
        "Hidden Apps" -> "View and unhide apps you previously hid from the Home dock or All Apps drawer."
        "Parental & Kids Mode" -> "Set a 4-digit PIN to lock Settings and curate which apps appear in Kids Mode."
        "Backup & Restore" -> "Export or restore your theme, widgets, favorites, custom app order, weather, and ambience settings."
        "Clock Format" -> "Press OK to cycle through 12-hour, 24-hour, and seconds formats."
        "Date Format" -> "Press OK to switch between full weekday and numeric date formats."
        "Account" -> if (isSignedIn) {
            "Signed in with your Google account. Press OK to sign out."
        } else {
            "Currently browsing in Guest mode. Press OK to sign in with Google."
        }
        else -> "Press OK to show or hide the clock and date overlay on Home."
    }
    val actionCue = when {
        activeItem.title == "Show Clock & Date" -> "Press OK to toggle"
        activeItem.title == "Account" && isSignedIn -> "Press OK to sign out"
        activeItem.title == "Account" -> "Press OK to sign in"
        else -> "Press OK to open"
    }

    val isTizenTheme = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTvTheme = launcherTheme == LauncherThemeStyle.FIRE_TV
    val isZenTheme = launcherTheme == LauncherThemeStyle.ZEN_MODE

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_panel")
            .background(tvSettingsBackgroundColor(launcherTheme))
            .padding(horizontal = 48.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            // Left Pane (38%): Editorial header + Live Focused Setting Detail card
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Settings",
                        style = TVTypography.HeaderLarge.copy(
                            color = TVColors.OnSurface,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Customize Launcherly for your TV",
                        style = TVTypography.BodyRegular.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 15.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_detail_card")
                        .background(
                            color = TVColors.Surface,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        color = TVColors.SurfaceVariant,
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = activeItem.icon,
                                    contentDescription = activeItem.title,
                                    tint = TVColors.OnSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = activeItem.title,
                                style = TVTypography.HeaderLarge.copy(
                                    color = TVColors.OnSurface,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = helperHint,
                            style = TVTypography.BodyRegular.copy(
                                color = TVColors.OnSurfaceVariant,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = TVColors.AccentBlue.copy(alpha = 0.14f),
                                    shape = CircleShape
                                )
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = actionCue,
                                style = TVTypography.BodySmall.copy(
                                    color = TVColors.AccentBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            // Right Pane (62%): Material 3 TV Two-Line Settings List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight()
            ) {
                itemsIndexed(
                    items = settingsItems,
                    key = { _, item -> item.title }
                ) { index, item ->
                    TwoPaneSettingsRow(
                        item = item,
                        isToggle = item.title == "Show Clock & Date",
                        toggleOn = showClockAndDate,
                        isTizenTheme = isTizenTheme,
                        isFireTvTheme = isFireTvTheme,
                        isZenTheme = isZenTheme,
                        focusRequester = rowFocusRequesters[index],
                        onFocused = { focused ->
                            if (focused) {
                                focusedIndex = index
                                focusedRowIndex = index
                            } else if (focusedRowIndex == index) {
                                focusedRowIndex = -1
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TwoPaneSettingsRow(
    item: SettingsItem,
    isToggle: Boolean,
    toggleOn: Boolean,
    focusRequester: FocusRequester?,
    onFocused: (Boolean) -> Unit,
    isTizenTheme: Boolean = false,
    isFireTvTheme: Boolean = false,
    isZenTheme: Boolean = false,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SettingsRowScale"
    )
    val borderAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "SettingsRowBorder"
    )

    val isOnLightSurface = (isTizenTheme || isFireTvTheme || isZenTheme) && isFocused
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocused(it.isFocused)
            }
            .onTvConfirm { item.action() }
            .focusable()
            .drawWithContent {
                drawContent()
                val alpha = borderAlphaState.value
                if (alpha > 0.01f && !isTizenTheme && !isFireTvTheme && !isZenTheme) {
                    val cornerPx = 16.dp.toPx()
                    drawRoundRect(
                        color = TVColors.OnSurface.copy(alpha = alpha),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = when {
                isZenTheme && isFocused -> TVColors.ZenWarmIvory
                isOnLightSurface -> Color(0xFFF8FAFC)
                isZenTheme -> TVColors.ZenWarmStone.copy(alpha = 0.90f)
                isTizenTheme -> Color(0xFF1A1E26).copy(alpha = 0.88f)
                isFireTvTheme -> Color(0xFF141922).copy(alpha = 0.90f)
                isFocused -> TVColors.SurfaceVariant
                else -> TVColors.Surface.copy(alpha = 0.72f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        val primaryColor = when {
            isZenTheme && isFocused -> TVColors.ZenSumiInk
            isOnLightSurface -> Color(0xFF0B0E14)
            else -> TVColors.OnSurface
        }
        val secondaryColor = when {
            isZenTheme && isFocused -> Color(0xFF4A453E)
            isOnLightSurface -> Color(0xFF474E5A)
            else -> TVColors.OnSurfaceVariant
        }
        val iconCircleBg = when {
            isZenTheme && isFocused -> TVColors.ZenSumiInk
            isFireTvTheme && isFocused -> Color(0xFF0B0E14)
            isTizenTheme && isFocused -> Color(0xFF121418)
            isFocused -> TVColors.OnSurface
            else -> TVColors.SurfaceVariant
        }
        val iconTint = when {
            isZenTheme && isFocused -> TVColors.ZenWarmIvory
            isOnLightSurface -> Color.White
            isFocused -> TVColors.Background
            else -> TVColors.OnSurface
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = iconCircleBg,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = item.title,
                        style = TVTypography.BodyLarge.copy(
                            color = primaryColor,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.description,
                        style = TVTypography.BodySmall.copy(
                            color = secondaryColor,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isToggle) {
                TvSettingsToggleBadge(
                    text = if (toggleOn) "On" else "Off",
                    isActive = toggleOn,
                    isOnLightSurface = isOnLightSurface
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = secondaryColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun GuidedStepLayout(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    trailingHeaderContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    TvSettingsScreenShell(
        title = title,
        subtitle = description,
        launcherTheme = launcherTheme,
        trailingHeaderContent = trailingHeaderContent,
        modifier = modifier,
        content = content
    )
}
