package com.rofiq.launcherly.features.home.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.LoadingIndicator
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
import com.rofiq.launcherly.features.home.view.component.ListApps
import com.rofiq.launcherly.features.home.view.component.TizenHomeOverlay
import com.rofiq.launcherly.features.home.view.component.TvChannelsHintPill
import com.rofiq.launcherly.features.home.view.component.tvChannelItems
import com.rofiq.launcherly.features.home.view_model.HomeEmptyFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeErrorFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import kotlinx.coroutines.launch

private fun Modifier.neutralGlassSurface(shape: Shape): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.14f),
                Color(0xFF141820).copy(alpha = 0.58f),
                Color(0xFF0E1117).copy(alpha = 0.66f)
            )
        ),
        shape = shape
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.08f)
            )
        ),
        shape = shape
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

    val actionCapsule: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .neutralGlassSurface(CircleShape)
                .padding(4.dp)
        ) {
            TopBarLabeledPill(
                icon = if (showAllApps) Icons.Default.Star else Icons.Default.Apps,
                label = if (showAllApps) "Favorites" else "All apps",
                contentDescription = if (showAllApps) "Show favorite apps" else "Show all apps",
                focusRequester = showAllAppFocusRequester,
                isFocused = showAllAppsFocus.value,
                onFocusChanged = { showAllAppsFocus.value = it },
                onConfirm = { homeVM.toggleShowAllApps() }
            )

            TopBarCapsuleIconButton(
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                focusRequester = settingsFocusRequester,
                isFocused = settingsFocused.value,
                onFocusChanged = { settingsFocused.value = it },
                onConfirm = { navController.navigate("guided_settings") }
            )

            TopBarNetworkPill(
                isConnected = checkInternetState is CheckInternetIsConnected,
                focusRequester = wifiFocusRequester,
                isFocused = wifiFocused.value,
                onFocusChanged = { wifiFocused.value = it },
                onConfirm = { deviceManagerVM.openNetworkSettings() }
            )
        }
    }

    val clockHorizontalAlignment = when (widgetSettings.clockPosition) {
        ClockWidgetPosition.TOP_LEFT -> Alignment.Start
        ClockWidgetPosition.TOP_CENTER, ClockWidgetPosition.CENTER -> Alignment.CenterHorizontally
        ClockWidgetPosition.TOP_RIGHT -> Alignment.End
    }

    val menuCentered = widgetSettings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        widgetSettings.menuRowPosition == MenuRowPosition.CENTER_BAND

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
                        .background(TVColors.BackgroundOverlay.copy(alpha = 0.25f))
                )

                // Top cinematic scrim for 10ft legibility over bright wallpapers
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Subtle bottom scrim so glass tiles and labels stay crisp over bright wallpapers
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.65f)
                                )
                            )
                        )
                )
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
                        onRailFocusChanged = { index, focused ->
                            when (index) {
                                0 -> showAllAppsFocus.value = focused
                                1 -> settingsFocused.value = focused
                                2 -> wifiFocused.value = focused
                            }
                        },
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
                        onChannelFocusChanged = { isChannelFocused = it }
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
                        onBarFocusChanged = { index, focused ->
                            when (index) {
                                0 -> showAllAppsFocus.value = focused
                                1 -> settingsFocused.value = focused
                                2 -> wifiFocused.value = focused
                            }
                        },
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
                        onChannelFocusChanged = { isChannelFocused = it }
                    )
                }

                LauncherThemeStyle.GLASSMORPHISM -> {
                    val horizontalSafeInset = 48.dp
                    val heroContent: @Composable (Modifier) -> Unit = { heroModifier ->
                        GlassmorphismHeroContent(
                            homeVM = homeVM,
                            dateTimeVM = dateTimeVM,
                            clockSettingsVM = clockSettingsVM,
                            widgetSettings = widgetSettings,
                            clockHorizontalAlignment = clockHorizontalAlignment,
                            menuCentered = menuCentered,
                            isTopBarFocused = isTopBarFocused,
                            horizontalSafeInset = horizontalSafeInset,
                            channelCount = visibleChannels.size,
                            dockFocusRequester = dockFocusRequester,
                            actionCapsule = actionCapsule,
                            modifier = heroModifier
                        )
                    }

                    if (visibleChannels.isEmpty()) {
                        heroContent(Modifier.fillMaxSize())
                    } else {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val viewportHeight = maxHeight
                            LazyColumn(
                                state = channelsListState,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item(key = "glassmorphism_hero") {
                                    heroContent(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(viewportHeight)
                                    )
                                }
                                tvChannelItems(
                                    visibleChannels = visibleChannels,
                                    launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
                                    startPadding = horizontalSafeInset,
                                    endPadding = horizontalSafeInset,
                                    onProgramClick = { program -> tvChannelsVM.openProgram(program) },
                                    onCardFocusChanged = { isChannelFocused = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassmorphismHeroContent(
    homeVM: HomeViewModel,
    dateTimeVM: FetchDateTimeViewModel,
    clockSettingsVM: ClockSettingsViewModel,
    widgetSettings: HomeWidgetSettings,
    clockHorizontalAlignment: Alignment.Horizontal,
    menuCentered: Boolean,
    isTopBarFocused: Boolean,
    horizontalSafeInset: androidx.compose.ui.unit.Dp,
    channelCount: Int,
    dockFocusRequester: FocusRequester,
    actionCapsule: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 28.dp, bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalSafeInset)
                    .testTag("home_top_bar")
            ) {
                when (widgetSettings.clockPosition) {
                    ClockWidgetPosition.TOP_LEFT -> {
                        Box(modifier = Modifier.align(Alignment.CenterStart)) {
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = clockHorizontalAlignment
                            )
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            actionCapsule()
                        }
                    }

                    ClockWidgetPosition.TOP_CENTER -> {
                        Box(modifier = Modifier.align(Alignment.Center)) {
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = clockHorizontalAlignment
                            )
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            actionCapsule()
                        }
                    }

                    ClockWidgetPosition.TOP_RIGHT -> {
                        Box(modifier = Modifier.align(Alignment.CenterStart)) {
                            actionCapsule()
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                horizontalAlignment = clockHorizontalAlignment
                            )
                        }
                    }

                    ClockWidgetPosition.CENTER -> {
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            actionCapsule()
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (widgetSettings.clockPosition == ClockWidgetPosition.CENTER) {
                    when (widgetSettings.menuRowPosition) {
                        MenuRowPosition.CENTER_BAND -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = horizontalSafeInset)
                                ) {
                                    ClockAndDateSection(
                                        dateTimeVM = dateTimeVM,
                                        clockSettingsVM = clockSettingsVM,
                                        widgetSettings = widgetSettings,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    )
                                }
                                ListApps(
                                    homeVM = homeVM,
                                    allowInitialFocus = !isTopBarFocused,
                                    menuRowStyle = widgetSettings.menuRowStyle,
                                    centered = true,
                                    startContentPadding = horizontalSafeInset,
                                    endContentPadding = horizontalSafeInset,
                                    firstItemFocusRequester = dockFocusRequester
                                )
                            }
                        }

                        MenuRowPosition.TOP_BELOW_BAR -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                ListApps(
                                    homeVM = homeVM,
                                    allowInitialFocus = !isTopBarFocused,
                                    menuRowStyle = widgetSettings.menuRowStyle,
                                    centered = false,
                                    startContentPadding = horizontalSafeInset,
                                    endContentPadding = horizontalSafeInset,
                                    firstItemFocusRequester = dockFocusRequester
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = horizontalSafeInset)
                                    .padding(bottom = 36.dp)
                            ) {
                                ClockAndDateSection(
                                    dateTimeVM = dateTimeVM,
                                    clockSettingsVM = clockSettingsVM,
                                    widgetSettings = widgetSettings,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                )
                            }
                        }

                        MenuRowPosition.BOTTOM_LEFT, MenuRowPosition.BOTTOM_CENTER -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = horizontalSafeInset)
                                    .padding(bottom = 84.dp)
                            ) {
                                ClockAndDateSection(
                                    dateTimeVM = dateTimeVM,
                                    clockSettingsVM = clockSettingsVM,
                                    widgetSettings = widgetSettings,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(
                                        if (menuCentered) Alignment.BottomCenter else Alignment.BottomStart
                                    )
                                    .fillMaxWidth()
                            ) {
                                ListApps(
                                    homeVM = homeVM,
                                    allowInitialFocus = !isTopBarFocused,
                                    menuRowStyle = widgetSettings.menuRowStyle,
                                    centered = menuCentered,
                                    startContentPadding = horizontalSafeInset,
                                    endContentPadding = horizontalSafeInset,
                                    firstItemFocusRequester = dockFocusRequester
                                )
                            }
                        }
                    }
                } else {
                    val rowAlignment = when (widgetSettings.menuRowPosition) {
                        MenuRowPosition.BOTTOM_LEFT -> Alignment.BottomStart
                        MenuRowPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                        MenuRowPosition.CENTER_BAND -> Alignment.Center
                        MenuRowPosition.TOP_BELOW_BAR -> Alignment.TopStart
                    }
                    val extraTopPadding =
                        if (widgetSettings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR) 12.dp else 0.dp
                    Box(
                        modifier = Modifier
                            .align(rowAlignment)
                            .fillMaxWidth()
                            .padding(top = extraTopPadding)
                    ) {
                        ListApps(
                            homeVM = homeVM,
                            allowInitialFocus = !isTopBarFocused,
                            menuRowStyle = widgetSettings.menuRowStyle,
                            centered = menuCentered,
                            startContentPadding = horizontalSafeInset,
                            endContentPadding = horizontalSafeInset,
                            firstItemFocusRequester = dockFocusRequester
                        )
                    }
                }
            }
        }

        TvChannelsHintPill(
            channelCount = channelCount,
            launcherTheme = LauncherThemeStyle.GLASSMORPHISM,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

    when (val state = fetchDateTimeState) {
        is FetchDateTimeLoading -> LoadingIndicator()
        is FetchDateTimeSuccess -> {
            val timeText = state.dateTime.time
            val dateText = state.dateTime.date
            val dateStyle = widgetSettings.dateWidgetStyle
            val accentColor = when (widgetSettings.launcherTheme) {
                LauncherThemeStyle.FIRE_TV -> Color.White.copy(alpha = 0.75f)
                LauncherThemeStyle.TIZEN_OS -> Color(0xFFFFFFFF)
                LauncherThemeStyle.GLASSMORPHISM -> Color(0xFF93C5FD)
            }

            val timeTextStyle: TextStyle = when (widgetSettings.clockWidgetStyle) {
                ClockWidgetStyle.MINIMAL -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )

                ClockWidgetStyle.GLASS_CARD -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.5).sp
                )

                ClockWidgetStyle.BOLD_HERO -> TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.0).sp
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
                    fontFeatureSettings = "tnum"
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
    if (dateStyle == DateWidgetStyle.INLINE) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = timeText, style = timeTextStyle)
            Text(
                text = dateText,
                style = TVTypography.BodyLarge.copy(
                    color = TVColors.OnSurfaceVariant,
                    fontSize = 15.sp
                ),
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
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 15.sp
                        )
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
                                color = Color.White.copy(alpha = 0.90f),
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
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp
                        ),
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                if (dateStyle == DateWidgetStyle.INLINE) {
                    Text(
                        text = "·  $dateText",
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 14.sp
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
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 14.sp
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
                                color = Color.White.copy(alpha = 0.90f),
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
private fun TopBarLabeledPill(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    focusRequester: FocusRequester,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "TopBarPillScale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .height(36.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .background(
                color = if (isFocused) TVColors.OnSurface else Color.Transparent,
                shape = CircleShape
            )
            .padding(horizontal = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = if (isFocused) TVColors.Background else TVColors.OnSurface
        )
        Text(
            text = label,
            color = if (isFocused) TVColors.Background else TVColors.OnSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun TopBarCapsuleIconButton(
    icon: ImageVector,
    contentDescription: String,
    focusRequester: FocusRequester,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "TopBarIconScale"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .background(
                color = if (isFocused) TVColors.OnSurface else Color.Transparent,
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = if (isFocused) TVColors.Background else TVColors.OnSurface
        )
    }
}

@Composable
private fun TopBarNetworkPill(
    isConnected: Boolean,
    focusRequester: FocusRequester,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "TopBarNetScale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(36.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .background(
                color = if (isFocused) TVColors.OnSurface else Color.Transparent,
                shape = CircleShape
            )
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
            contentDescription = "Network",
            modifier = Modifier.size(18.dp),
            tint = if (isFocused) TVColors.Background else TVColors.OnSurface
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(
                    color = if (isConnected) Color(0xFF4ADE80) else Color(0xFFF87171),
                    shape = CircleShape
                )
        )
    }
}
