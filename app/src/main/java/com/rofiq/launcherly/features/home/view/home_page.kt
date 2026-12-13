package com.rofiq.launcherly.features.home.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.background_settings.view.DynamicBackground
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.check_internet.view_model.CheckInternetIsConnected
import com.rofiq.launcherly.features.check_internet.view_model.CheckInternetViewModel
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.device_manager.view_model.DeviceManagerViewModel
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeLoading
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeSuccess
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeViewModel
import com.rofiq.launcherly.features.home.view.component.FireTvHomeOverlay
import com.rofiq.launcherly.features.home.view.component.FireTvObsidian
import com.rofiq.launcherly.features.home.view.component.HomeCommandBar
import com.rofiq.launcherly.features.home.view.component.HomeHeroScaffold
import com.rofiq.launcherly.features.home.view.component.ListApps
import com.rofiq.launcherly.features.home.view.component.TizenHomeOverlay
import com.rofiq.launcherly.features.home.view.component.neutralGlassSurface
import com.rofiq.launcherly.features.home.view_model.HomeEmptyFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeErrorFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import kotlinx.coroutines.launch

private val ClockLegibilityShadow = Shadow(
    color = Color.Black.copy(alpha = 0.65f),
    offset = Offset(0f, 2f),
    blurRadius = 8f
)

@Composable
fun HomePage(
    navController: NavController,
    homeVM: HomeViewModel = hiltViewModel(),
    dateTimeVM: FetchDateTimeViewModel = hiltViewModel(),
    checkInternetVM: CheckInternetViewModel = hiltViewModel(),
    deviceManagerVM: DeviceManagerViewModel = hiltViewModel(),
    clockSettingsVM: ClockSettingsViewModel = hiltViewModel(),
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
    tvChannelsVM: TvChannelsViewModel = hiltViewModel(),
) {
    val homeState by homeVM.homeState.collectAsState()
    val showAllApps by homeVM.showAllApps.collectAsState()
    val checkInternetState by checkInternetVM.checkInternetState.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val channelsUiState by tvChannelsVM.uiState.collectAsState()
    val visibleChannels = channelsUiState.visibleChannels

    val channelsListState = rememberLazyListState()
    val dockFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var isChannelFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeVM.refreshApps()
        tvChannelsVM.refreshChannels()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, homeVM, tvChannelsVM) {
        var hasPaused = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> hasPaused = true
                Lifecycle.Event.ON_RESUME -> {
                    if (hasPaused) {
                        hasPaused = false
                        homeVM.refreshApps()
                        tvChannelsVM.refreshChannels()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = true) {
        if (isChannelFocused ||
            channelsListState.firstVisibleItemIndex > 0 ||
            channelsListState.firstVisibleItemScrollOffset > 0
        ) {
            coroutineScope.launch {
                channelsListState.animateScrollToItem(0)
                runCatching { dockFocusRequester.requestFocus() }
            }
        } else if (showAllApps) {
            homeVM.setShowAllApps(false)
        }
        // Otherwise consume Back so the home launcher does not exit.
    }

    val settingsFocusRequester = remember { FocusRequester() }
    val wifiFocusRequester = remember { FocusRequester() }
    val showAllAppFocusRequester = remember { FocusRequester() }

    val wifiFocused = remember { mutableStateOf(false) }
    val settingsFocused = remember { mutableStateOf(false) }
    val showAllAppsFocus = remember { mutableStateOf(false) }

    val isTopBarFocused = showAllAppsFocus.value ||
        settingsFocused.value ||
        wifiFocused.value

    // When favorites/all apps are empty or failed, move focus to the top-bar toggle
    // so the user isn't stranded with no focused node on the TV screen.
    LaunchedEffect(homeState) {
        if (homeState is HomeEmptyFetchAppsState || homeState is HomeErrorFetchAppsState) {
            requestFocusSafely(
                focusRequester = showAllAppFocusRequester,
                isAlreadyFocused = { isTopBarFocused }
            )
        }
    }

    val isFireTv = widgetSettings.launcherTheme == LauncherThemeStyle.FIRE_TV
    val scrimTint = if (isFireTv) FireTvObsidian else TVColors.BackgroundOverlay
    val topScrimAlpha = if (isFireTv) 0.78f else 0.65f
    val bottomScrimAlpha = if (isFireTv) 0.84f else 0.65f

    Scaffold(
        containerColor = TVColors.Background,
        contentColor = TVColors.OnSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                DynamicBackground(backgroundVM = backgroundVM)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrimTint.copy(alpha = 0.22f))
                )

                // Single theme-tuned top scrim for 10ft legibility over bright wallpapers
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    scrimTint.copy(alpha = topScrimAlpha),
                                    scrimTint.copy(alpha = topScrimAlpha * 0.4f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Single theme-tuned bottom scrim so glass tiles and labels stay crisp
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    scrimTint.copy(alpha = bottomScrimAlpha * 0.45f),
                                    scrimTint.copy(alpha = bottomScrimAlpha)
                                )
                            )
                        )
                )
            }

            val onBarFocusChanged: (Int, Boolean) -> Unit = { index, focused ->
                when (index) {
                    0 -> showAllAppsFocus.value = focused
                    1 -> settingsFocused.value = focused
                    2 -> wifiFocused.value = focused
                }
            }

            when (widgetSettings.launcherTheme) {
                LauncherThemeStyle.TIZEN_OS -> {
                    TizenHomeOverlay(
                        homeVM = homeVM,
                        widgetSettings = widgetSettings,
                        showAllApps = showAllApps,
                        isConnected = checkInternetState is CheckInternetIsConnected,
                        isRailFocused = isTopBarFocused,
                        toggleAppsFocusRequester = showAllAppFocusRequester,
                        onRailFocusChanged = onBarFocusChanged,
                        onToggleShowAllApps = { homeVM.toggleShowAllApps() },
                        onOpenSettings = { navController.navigate("guided_settings") },
                        onOpenNetwork = { deviceManagerVM.openNetworkSettings() },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = hAlign
                            )
                        },
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        dockFocusRequester = dockFocusRequester,
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        onOpenFavoritesSettings = { navController.navigate("favorite_apps_settings") }
                    )
                }

                LauncherThemeStyle.FIRE_TV -> {
                    FireTvHomeOverlay(
                        homeVM = homeVM,
                        widgetSettings = widgetSettings,
                        showAllApps = showAllApps,
                        isConnected = checkInternetState is CheckInternetIsConnected,
                        isBarFocused = isTopBarFocused,
                        toggleAppsFocusRequester = showAllAppFocusRequester,
                        settingsFocusRequester = settingsFocusRequester,
                        wifiFocusRequester = wifiFocusRequester,
                        onBarFocusChanged = onBarFocusChanged,
                        onToggleShowAllApps = { homeVM.toggleShowAllApps() },
                        onOpenSettings = { navController.navigate("guided_settings") },
                        onOpenNetwork = { deviceManagerVM.openNetworkSettings() },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = hAlign
                            )
                        },
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        dockFocusRequester = dockFocusRequester,
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        onOpenFavoritesSettings = { navController.navigate("favorite_apps_settings") }
                    )
                }

                LauncherThemeStyle.GLASSMORPHISM -> {
                    val horizontalSafeInset = 48.dp
                    HomeHeroScaffold(
                        widgetSettings = widgetSettings,
                        launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                        startInset = horizontalSafeInset,
                        endInset = horizontalSafeInset,
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        heroKey = "glassmorphism_hero",
                        topBarContent = {
                            HomeCommandBar(
                                showAllApps = showAllApps,
                                isConnected = checkInternetState is CheckInternetIsConnected,
                                isFireTvStyle = false,
                                toggleAppsFocusRequester = showAllAppFocusRequester,
                                settingsFocusRequester = settingsFocusRequester,
                                wifiFocusRequester = wifiFocusRequester,
                                onItemFocusChanged = onBarFocusChanged,
                                onToggleShowAllApps = { homeVM.toggleShowAllApps() },
                                onOpenSettings = { navController.navigate("guided_settings") },
                                onOpenNetwork = { deviceManagerVM.openNetworkSettings() }
                            )
                        },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = hAlign
                            )
                        },
                        appShelf = { centered ->
                            ListApps(
                                homeVM = homeVM,
                                allowInitialFocus = !isTopBarFocused,
                                menuRowStyle = widgetSettings.menuRowStyle,
                                centered = centered,
                                startContentPadding = horizontalSafeInset,
                                endContentPadding = horizontalSafeInset,
                                firstItemFocusRequester = dockFocusRequester,
                                loadingColor = widgetSettings.launcherTheme.homeAccentColor,
                                showAllApps = showAllApps,
                                onOpenFavoritesSettings = { navController.navigate("favorite_apps_settings") },
                                onSwitchToAllApps = { homeVM.setShowAllApps(true) },
                                onRetry = { homeVM.refreshApps() }
                            )
                        },
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

internal val LauncherThemeStyle.homeAccentColor: Color
    get() = when (this) {
        LauncherThemeStyle.FIRE_TV -> TVColors.OnSurface.copy(alpha = 0.75f)
        LauncherThemeStyle.TIZEN_OS -> TVColors.OnSurface
        LauncherThemeStyle.GLASSMORPHISM -> TVColors.AccentBlue
    }

@Composable
private fun ClockAndDateSection(
    dateTimeVM: FetchDateTimeViewModel,
    clockSettingsVM: ClockSettingsViewModel,
    widgetSettings: HomeWidgetSettings,
    horizontalAlignment: Alignment.Horizontal,
) {
    val fetchDateTimeState by dateTimeVM.fetchDateTimeState.collectAsState()
    val clockSettings by clockSettingsVM.settings.collectAsState()

    if (clockSettings.hideDateTime) return

    val accentColor = widgetSettings.launcherTheme.homeAccentColor
    when (val state = fetchDateTimeState) {
        is FetchDateTimeLoading -> FocusTileProgressIndicator(color = accentColor, size = 35.dp)
        is FetchDateTimeSuccess -> {
            val timeText = state.dateTime.time
            val dateText = state.dateTime.date
            val dateStyle = widgetSettings.dateWidgetStyle
            val timeTextStyle: TextStyle = when (widgetSettings.clockWidgetStyle) {
                ClockWidgetStyle.MINIMAL -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    shadow = ClockLegibilityShadow
                )

                ClockWidgetStyle.GLASS_CARD -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.5).sp,
                    shadow = ClockLegibilityShadow
                )

                ClockWidgetStyle.BOLD_HERO -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.0).sp,
                    shadow = ClockLegibilityShadow
                )

                ClockWidgetStyle.COMPACT_PILL -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                ClockWidgetStyle.AMBIENT_ACCENT -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-1.0).sp,
                    fontFeatureSettings = "tnum",
                    shadow = ClockLegibilityShadow
                )
            }

            Box(modifier = Modifier.testTag("home_clock_widget")) {
                when (widgetSettings.clockWidgetStyle) {
                    ClockWidgetStyle.COMPACT_PILL -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .neutralGlassSurface(CircleShape)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(text = timeText, style = timeTextStyle)
                            if (dateStyle != DateWidgetStyle.HIDDEN) {
                                Text(
                                    text = "·",
                                    color = Color.White.copy(alpha = 0.45f),
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = dateText,
                                    style = TVTypography.BodyLarge.copy(
                                        color = TVColors.OnSurfaceVariant,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                        }
                    }

                    ClockWidgetStyle.GLASS_CARD -> {
                        Column(
                            horizontalAlignment = horizontalAlignment,
                            modifier = Modifier
                                .neutralGlassSurface(RoundedCornerShape(18.dp))
                                .padding(horizontal = 22.dp, vertical = 14.dp)
                        ) {
                            ClockTimeAndDateContent(
                                timeText = timeText,
                                dateText = dateText,
                                timeTextStyle = timeTextStyle,
                                dateStyle = dateStyle,
                                horizontalAlignment = horizontalAlignment
                            )
                        }
                    }

                    ClockWidgetStyle.AMBIENT_ACCENT -> {
                        AmbientAccentClockWidget(
                            timeText = timeText,
                            dateText = dateText,
                            timeTextStyle = timeTextStyle,
                            dateStyle = dateStyle,
                            accentColor = accentColor,
                            horizontalAlignment = horizontalAlignment
                        )
                    }

                    ClockWidgetStyle.MINIMAL, ClockWidgetStyle.BOLD_HERO -> {
                        ClockTimeAndDateContent(
                            timeText = timeText,
                            dateText = dateText,
                            timeTextStyle = timeTextStyle,
                            dateStyle = dateStyle,
                            horizontalAlignment = horizontalAlignment
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockTimeAndDateContent(
    timeText: String,
    dateText: String,
    timeTextStyle: TextStyle,
    dateStyle: DateWidgetStyle,
    horizontalAlignment: Alignment.Horizontal,
) {
    val dateTextStyle = TVTypography.BodyLarge.copy(
        color = TVColors.OnSurface.copy(alpha = 0.86f),
        fontSize = 15.sp,
        shadow = ClockLegibilityShadow
    )
    if (dateStyle == DateWidgetStyle.INLINE) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = timeText, style = timeTextStyle)
            Text(
                text = dateText,
                style = dateTextStyle,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    } else {
        Column(horizontalAlignment = horizontalAlignment) {
            Text(text = timeText, style = timeTextStyle)
            when (dateStyle) {
                DateWidgetStyle.SUBTITLE -> {
                    Text(
                        text = dateText,
                        style = dateTextStyle
                    )
                }

                DateWidgetStyle.GLASS_CHIP -> {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .neutralGlassSurface(CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = dateText,
                            style = TVTypography.BodySmall.copy(
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                DateWidgetStyle.INLINE, DateWidgetStyle.HIDDEN -> {}
            }
        }
    }
}

@Composable
private fun AmbientAccentClockWidget(
    timeText: String,
    dateText: String,
    timeTextStyle: TextStyle,
    dateStyle: DateWidgetStyle,
    accentColor: Color,
    horizontalAlignment: Alignment.Horizontal,
) {
    val spaceSplit = remember(timeText) {
        val parts = timeText.trim().split(" ", limit = 2)
        parts.firstOrNull().orEmpty() to parts.getOrNull(1).orEmpty()
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .width(2.5.dp)
                .height(48.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.95f),
                            accentColor.copy(alpha = 0.30f)
                        )
                    ),
                    shape = CircleShape
                )
        )
        Column(horizontalAlignment = horizontalAlignment) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = spaceSplit.first, style = timeTextStyle)
                if (spaceSplit.second.isNotEmpty()) {
                    Text(
                        text = spaceSplit.second,
                        style = TVTypography.BodySmall.copy(
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp,
                            shadow = ClockLegibilityShadow
                        ),
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                if (dateStyle == DateWidgetStyle.INLINE) {
                    Text(
                        text = "·  $dateText",
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface.copy(alpha = 0.86f),
                            fontSize = 14.sp,
                            shadow = ClockLegibilityShadow
                        ),
                        modifier = Modifier.padding(start = 6.dp, top = 7.dp)
                    )
                }
            }
            when (dateStyle) {
                DateWidgetStyle.SUBTITLE -> {
                    Text(
                        text = dateText,
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface.copy(alpha = 0.86f),
                            fontSize = 14.sp,
                            shadow = ClockLegibilityShadow
                        )
                    )
                }

                DateWidgetStyle.GLASS_CHIP -> {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .neutralGlassSurface(CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = dateText,
                            style = TVTypography.BodySmall.copy(
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                DateWidgetStyle.INLINE, DateWidgetStyle.HIDDEN -> {}
            }
        }
    }
}
