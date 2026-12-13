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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.auth.view_model.AuthAuthenticated
import com.rofiq.launcherly.features.auth.view_model.AuthViewModel
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.device_manager.view_model.DeviceManagerViewModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import java.text.SimpleDateFormat
import java.util.Locale

data class SettingsItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val action: () -> Unit
)

@Composable
fun GuidedSettingsStep(
    deviceManagerVM: DeviceManagerViewModel = hiltViewModel(),
    clockSettingsVM: ClockSettingsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
    tvChannelsVM: TvChannelsViewModel = hiltViewModel(),
    authVM: AuthViewModel = hiltViewModel(),
    navController: NavController
) {
    val clockSettings by clockSettingsVM.settings.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val channelsState by tvChannelsVM.uiState.collectAsState()
    val authState by authVM.authState.collectAsState()

    LaunchedEffect(Unit) {
        authVM.checkLogin()
    }

    val accountEmail = (authState as? AuthAuthenticated)?.user?.email
        ?: "Signed in with Google"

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
            description = "Customize clock, date & app row style and position",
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
            title = "Clock Format",
            description = "${clockSettings.clockStyle.label} · ${
                formatExample(clockSettings.clockStyle.pattern)
            }",
            icon = Icons.Default.Schedule,
            action = { clockSettingsVM.cycleClockStyle() }
        ),
        SettingsItem(
            title = "Date Format",
            description = "${clockSettings.dateStyle.label} · ${
                formatExample(clockSettings.dateStyle.pattern)
            }",
            icon = Icons.Default.CalendarMonth,
            action = { clockSettingsVM.cycleDateStyle() }
        ),
        SettingsItem(
            title = "Show Clock & Date",
            description = if (clockSettings.hideDateTime) "Off" else "On",
            icon = if (clockSettings.hideDateTime) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            action = { clockSettingsVM.toggleHideDateTime() }
        ),
        SettingsItem(
            title = "Account",
            description = accountEmail,
            icon = Icons.Default.AccountCircle,
            action = {
                authVM.signOut()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    )

    TwoPaneSettingsContent(
        settingsItems = settingsItems,
        showClockAndDate = !clockSettings.hideDateTime,
        launcherTheme = widgetSettings.launcherTheme
    )
}

@Composable
fun TwoPaneSettingsContent(
    settingsItems: List<SettingsItem>,
    showClockAndDate: Boolean,
    modifier: Modifier = Modifier,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM
) {
    var focusedIndex by remember { mutableIntStateOf(0) }
    val firstItemFocusRequester = remember { FocusRequester() }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (settingsItems.isEmpty()) return@LaunchedEffect
        requestFocusSafely(
            focusRequester = firstItemFocusRequester,
            isAlreadyFocused = { isFirstItemFocused }
        )
    }

    val activeItem = settingsItems.getOrElse(focusedIndex) { settingsItems.firstOrNull() } ?: return
    val helperHint = when (activeItem.title) {
        "System Settings" -> "Configure Android TV network, display, accounts, and system preferences."
        "Background Settings" -> "Pick a curated image, video wallpaper, or local media file for your Home screen."
        "Favorite Apps" -> "Choose which installed apps appear directly on your Home dock."
        "Home Widgets & Layout" -> "Pick glassmorphism styles and screen positions for your clock, date, and app menu row."
        "Home Channels" -> "Manage Android TV content rows from SmartTube, YouTube, Plex, Kodi, and Watch Next below your app dock."
        "Clock Format" -> "Press OK to cycle through 12-hour, 24-hour, and seconds formats."
        "Date Format" -> "Press OK to switch between full weekday and numeric date formats."
        "Account" -> "Signed in with your Google account. Press OK to sign out."
        else -> "Press OK to show or hide the clock and date overlay on Home."
    }

    val isTizenTheme = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTvTheme = launcherTheme == LauncherThemeStyle.FIRE_TV

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_panel")
            .background(if (isFireTvTheme) Color(0xFF0B0E14) else TVColors.Background)
            .padding(horizontal = 48.dp, vertical = 24.dp)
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
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Customize Launcherly for your TV",
                        style = TVTypography.BodyRegular.copy(color = TVColors.OnSurfaceVariant)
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
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = TVColors.SurfaceVariant,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = activeItem.icon,
                                contentDescription = activeItem.title,
                                tint = TVColors.OnSurface,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = activeItem.title,
                            style = TVTypography.HeaderLarge.copy(
                                color = TVColors.OnSurface,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeItem.description,
                            style = TVTypography.BodyLarge.copy(
                                color = Color(0xFF93C5FD),
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = helperHint,
                            style = TVTypography.BodyRegular.copy(
                                color = TVColors.OnSurfaceVariant,
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }

            // Right Pane (62%): Material 3 TV Two-Line Settings List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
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
                        focusRequester = if (index == 0) firstItemFocusRequester else null,
                        onFocused = { focused ->
                            if (focused) focusedIndex = index
                            if (index == 0) isFirstItemFocused = focused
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(59.dp)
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
                if (alpha > 0.01f && !isTizenTheme && !isFireTvTheme) {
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
                (isTizenTheme || isFireTvTheme) && isFocused -> Color(0xFFF8FAFC)
                isTizenTheme -> Color(0xFF1A1E26).copy(alpha = 0.88f)
                isFireTvTheme -> Color(0xFF141922).copy(alpha = 0.90f)
                isFocused -> TVColors.SurfaceVariant
                else -> TVColors.Surface.copy(alpha = 0.72f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        val primaryColor = if ((isTizenTheme || isFireTvTheme) && isFocused) Color(0xFF0B0E14) else TVColors.OnSurface
        val secondaryColor = if ((isTizenTheme || isFireTvTheme) && isFocused) Color(0xFF474E5A) else TVColors.OnSurfaceVariant
        val iconCircleBg = when {
            isFireTvTheme && isFocused -> Color(0xFF0B0E14)
            isTizenTheme && isFocused -> Color(0xFF121418)
            isFocused -> TVColors.OnSurface
            else -> TVColors.SurfaceVariant
        }
        val iconTint = when {
            (isTizenTheme || isFireTvTheme) && isFocused -> Color.White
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
                Box(
                    modifier = Modifier
                        .background(
                            color = if (toggleOn) Color(0xFF22C55E).copy(alpha = 0.22f) else TVColors.SurfaceVariant,
                            shape = CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (toggleOn) "ON" else "OFF",
                        style = TVTypography.BodySmall.copy(
                            color = if (toggleOn) Color(0xFF4ADE80) else TVColors.OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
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
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TVColors.Background)
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = TVTypography.HeaderLarge.copy(color = TVColors.OnSurface),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    style = TVTypography.BodyRegular.copy(color = TVColors.OnSurfaceVariant),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Content
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsButtonList(
    items: List<SettingsItem>
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (items.isEmpty()) return@LaunchedEffect
        requestFocusSafely(
            focusRequester = firstItemFocusRequester,
            isAlreadyFocused = { isFirstItemFocused }
        )
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> item.title }
        ) { index, item ->
            SettingsButton(
                item = item,
                focusRequester = if (index == 0) firstItemFocusRequester else null,
                onFirstFocusChanged = if (index == 0) { focused -> isFirstItemFocused = focused } else null
            )
        }
    }
}

@Composable
fun SettingsButton(
    item: SettingsItem,
    focusRequester: FocusRequester? = null,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.7f)
            .height(80.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm { item.action() }
            .focusable(),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused)
                TVColors.OnSurfaceSecondary.copy(alpha = 0.3f)
            else
                TVColors.Surface.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = TVColors.OnSurface,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = item.title,
                    style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    style = TVTypography.BodyRegular.copy(color = TVColors.OnSurfaceVariant)
                )
            }
        }
    }
}

private fun formatExample(pattern: String): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(java.util.Date())
}
