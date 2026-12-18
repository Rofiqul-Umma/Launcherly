package com.rofiq.launcherly.features.home.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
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
import com.rofiq.launcherly.features.all_apps.view.AllAppsDrawerOverlay
import com.rofiq.launcherly.features.all_apps.view.AppCategoryFilter
import com.rofiq.launcherly.features.app_management.view.AppContextMenuOverlay
import com.rofiq.launcherly.features.background_settings.model.computeNightScrimExtraAlpha
import com.rofiq.launcherly.features.background_settings.view.DynamicBackground
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.check_internet.view_model.CheckInternetIsConnected
import com.rofiq.launcherly.features.check_internet.view_model.CheckInternetViewModel
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.device_manager.view_model.DeviceManagerViewModel
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeLoading
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeSuccess
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeViewModel
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlertKind
import com.rofiq.launcherly.features.hardware_alerts.view.HardwareAlertBanner
import com.rofiq.launcherly.features.hardware_alerts.view_model.HardwareAlertsViewModel
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view.component.CommandBarStyle
import com.rofiq.launcherly.features.home.view.component.CombinedHeroWidget
import com.rofiq.launcherly.features.home.view.component.FireTvHomeOverlay
import com.rofiq.launcherly.features.home.view.component.FireTvObsidian
import com.rofiq.launcherly.features.home.view.component.HomeCommandBar
import com.rofiq.launcherly.features.home.view.component.HomeHeroScaffold
import com.rofiq.launcherly.features.home.view.component.ListApps
import com.rofiq.launcherly.features.home.view.component.SplitFlipTilesClockWidget
import com.rofiq.launcherly.features.home.view.component.TizenHomeOverlay
import com.rofiq.launcherly.features.home.view.component.neutralGlassSurface
import com.rofiq.launcherly.features.home.view_model.HomeEmptyFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeErrorFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.FloatingCorner
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.WeatherRenderSlot
import com.rofiq.launcherly.features.home_layout.model.resolveHardwareBannerPlacement
import com.rofiq.launcherly.features.home_layout.model.resolveNowPlayingPlacement
import com.rofiq.launcherly.features.home_layout.model.resolveWeatherRenderSlot
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppViewModel
import com.rofiq.launcherly.features.now_playing.view.NowPlayingPill
import com.rofiq.launcherly.features.now_playing.view_model.NowPlayingViewModel
import com.rofiq.launcherly.features.parental_controls.view.PinPadOverlay
import com.rofiq.launcherly.features.parental_controls.view_model.ParentalControlsViewModel
import com.rofiq.launcherly.features.quick_panel.view.QuickPanelOverlay
import com.rofiq.launcherly.features.quick_panel.view_model.QuickPanelViewModel
import com.rofiq.launcherly.features.search.view.TvSearchOverlay
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import com.rofiq.launcherly.features.tv_inputs.model.TvInputConnectionState
import com.rofiq.launcherly.features.tv_inputs.view.TvInputPickerOverlay
import com.rofiq.launcherly.features.tv_inputs.view_model.TvInputsViewModel
import com.rofiq.launcherly.features.weather.model.WeatherUiState
import com.rofiq.launcherly.features.weather.view.HomeWeatherWidget
import com.rofiq.launcherly.features.weather.view_model.WeatherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class HomeOverlay {
    NONE,
    INPUTS,
    ALL_APPS,
    SEARCH,
    QUICK_PANEL,
    APP_MENU,
    PIN_PROMPT,
}

private enum class PinPromptReason {
    OPEN_SETTINGS,
    OPEN_FAVORITES,
    EXIT_KIDS_MODE,
}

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
    tvInputsVM: TvInputsViewModel = hiltViewModel(),
    weatherVM: WeatherViewModel = hiltViewModel(),
    nowPlayingVM: NowPlayingViewModel = hiltViewModel(),
    quickPanelVM: QuickPanelViewModel = hiltViewModel(),
    hardwareAlertsVM: HardwareAlertsViewModel = hiltViewModel(),
    parentalVM: ParentalControlsViewModel = hiltViewModel(),
    launchAppVM: LaunchAppViewModel = hiltViewModel(),
) {
    val homeState by homeVM.homeState.collectAsState()
    val allApps by homeVM.allApps.collectAsState()
    val showAllApps by homeVM.showAllApps.collectAsState()
    val checkInternetState by checkInternetVM.checkInternetState.collectAsState()
    val clockSettings by clockSettingsVM.settings.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val channelsUiState by tvChannelsVM.uiState.collectAsState()
    val tvInputsState by tvInputsVM.uiState.collectAsState()
    val weatherUiState by weatherVM.uiState.collectAsState()
    val nowPlayingState by nowPlayingVM.state.collectAsState()
    val storageInfo by quickPanelVM.storageInfo.collectAsState()
    val ambienceSettings by backgroundVM.ambienceSettings.collectAsState()
    val activeAlert by hardwareAlertsVM.activeAlert.collectAsState()
    val parentalState by parentalVM.state.collectAsState()

    val visibleChannels = channelsUiState.visibleChannels
    val connectedInputsCount = tvInputsState.inputs.count {
        it.state == TvInputConnectionState.CONNECTED ||
            it.state == TvInputConnectionState.CONNECTED_STANDBY
    }

    var activeOverlay by remember { mutableStateOf(HomeOverlay.NONE) }
    var allAppsInitialCategory by remember { mutableStateOf(AppCategoryFilter.ALL) }
    var selectedMenuApp by remember { mutableStateOf<AppInfoModel?>(null) }
    var appMenuReturnOverlay by remember { mutableStateOf(HomeOverlay.NONE) }
    var pinPromptReason by remember { mutableStateOf(PinPromptReason.OPEN_SETTINGS) }
    var homeActionToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(homeActionToast) {
        if (homeActionToast != null) {
            delay(3_000L)
            homeActionToast = null
        }
    }

    val channelsListState = rememberLazyListState()
    val dockFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var isChannelFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeVM.refreshApps()
        tvChannelsVM.refreshChannels()
        parentalVM.refreshState()
        nowPlayingVM.refresh()
        weatherVM.refresh(forceRefresh = false)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, homeVM, tvChannelsVM, parentalVM, nowPlayingVM) {
        var hasPaused = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> hasPaused = true
                Lifecycle.Event.ON_RESUME -> {
                    if (hasPaused) {
                        hasPaused = false
                        homeVM.refreshApps()
                        tvChannelsVM.refreshChannels()
                        parentalVM.refreshState()
                        nowPlayingVM.refresh()
                        quickPanelVM.refreshStorage()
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

    val showAllAppFocusRequester = remember { FocusRequester() }
    val searchFocusRequester = remember { FocusRequester() }
    val inputsFocusRequester = remember { FocusRequester() }
    val quickFocusRequester = remember { FocusRequester() }
    val settingsFocusRequester = remember { FocusRequester() }
    val wifiFocusRequester = remember { FocusRequester() }

    val showAllAppsFocus = remember { mutableStateOf(false) }
    val searchFocused = remember { mutableStateOf(false) }
    val inputsFocused = remember { mutableStateOf(false) }
    val quickFocused = remember { mutableStateOf(false) }
    val settingsFocused = remember { mutableStateOf(false) }
    val wifiFocused = remember { mutableStateOf(false) }

    val isTopBarFocused = showAllAppsFocus.value ||
        searchFocused.value ||
        inputsFocused.value ||
        quickFocused.value ||
        settingsFocused.value ||
        wifiFocused.value

    var restoreFocusTarget by remember { mutableStateOf<FocusRequester?>(null) }
    LaunchedEffect(activeOverlay) {
        if (activeOverlay == HomeOverlay.NONE && restoreFocusTarget != null) {
            val target = restoreFocusTarget
            restoreFocusTarget = null
            if (target != null) {
                requestFocusSafely(
                    focusRequester = target,
                    isAlreadyFocused = { false }
                )
            }
        }
    }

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
    val isZenMode = widgetSettings.launcherTheme == LauncherThemeStyle.ZEN_MODE
    var lastKeyInteractionTick by remember { mutableIntStateOf(0) }
    var isZenIdle by remember { mutableStateOf(false) }

    LaunchedEffect(isZenMode, lastKeyInteractionTick, isChannelFocused) {
        if (isZenMode && !isChannelFocused) {
            isZenIdle = false
            delay(12_000L)
            isZenIdle = true
        } else {
            isZenIdle = false
        }
    }

    val zenChromeAlpha by animateFloatAsState(
        targetValue = if (isZenIdle) 0.40f else 1f,
        animationSpec = tween(durationMillis = if (isZenIdle) 650 else 220),
        label = "ZenChromeAlpha"
    )

    val scrimTint = when (widgetSettings.launcherTheme) {
        LauncherThemeStyle.FIRE_TV -> FireTvObsidian
        LauncherThemeStyle.ZEN_MODE,
        LauncherThemeStyle.GLASSMORPHISM,
        LauncherThemeStyle.TIZEN_OS -> TVColors.BackgroundOverlay
    }
    val fullScreenWashAlpha by animateFloatAsState(
        targetValue = (if (isZenMode) 0.36f else 0.22f) + computeNightScrimExtraAlpha(
            mode = ambienceSettings.nightDimmingMode,
            hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        ),
        animationSpec = tween(durationMillis = 450),
        label = "NightWashAlpha"
    )
    val topScrimAlpha = when (widgetSettings.launcherTheme) {
        LauncherThemeStyle.FIRE_TV -> 0.78f
        LauncherThemeStyle.ZEN_MODE -> 0.42f
        LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.TIZEN_OS -> 0.65f
    }
    val bottomScrimAlpha = when (widgetSettings.launcherTheme) {
        LauncherThemeStyle.FIRE_TV -> 0.84f
        LauncherThemeStyle.ZEN_MODE -> 0.50f
        LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.TIZEN_OS -> 0.65f
    }

    Scaffold(
        containerColor = TVColors.Background,
        contentColor = TVColors.OnSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .onPreviewKeyEvent {
                    if (isZenMode) {
                        lastKeyInteractionTick++
                    }
                    false
                }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                DynamicBackground(backgroundVM = backgroundVM)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrimTint.copy(alpha = fullScreenWashAlpha))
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
                    1 -> searchFocused.value = focused
                    2 -> inputsFocused.value = focused
                    3 -> quickFocused.value = focused
                    4 -> settingsFocused.value = focused
                    5 -> wifiFocused.value = focused
                }
            }

            val openInputsPicker = {
                tvInputsVM.refreshInputs()
                restoreFocusTarget = inputsFocusRequester
                activeOverlay = HomeOverlay.INPUTS
            }

            val openAllAppsDrawer: (AppCategoryFilter) -> Unit = { category ->
                allAppsInitialCategory = category
                homeVM.refreshApps()
                restoreFocusTarget = showAllAppFocusRequester
                activeOverlay = HomeOverlay.ALL_APPS
            }

            val openSearchOverlay = {
                homeVM.refreshApps()
                restoreFocusTarget = searchFocusRequester
                activeOverlay = HomeOverlay.SEARCH
            }

            val openQuickPanel = {
                quickPanelVM.refreshStorage()
                nowPlayingVM.refresh()
                restoreFocusTarget = quickFocusRequester
                activeOverlay = HomeOverlay.QUICK_PANEL
            }

            val openSettingsAction = {
                if (parentalState.lockSettingsWithPin && parentalState.hasPin) {
                    pinPromptReason = PinPromptReason.OPEN_SETTINGS
                    restoreFocusTarget = settingsFocusRequester
                    activeOverlay = HomeOverlay.PIN_PROMPT
                } else {
                    navController.navigate("guided_settings")
                }
            }

            val openFavoritesSettingsAction = {
                if (parentalState.lockSettingsWithPin && parentalState.hasPin) {
                    pinPromptReason = PinPromptReason.OPEN_FAVORITES
                    restoreFocusTarget = dockFocusRequester
                    activeOverlay = HomeOverlay.PIN_PROMPT
                } else {
                    navController.navigate("favorite_apps_settings")
                }
            }

            val openAppContextMenu: (AppInfoModel, HomeOverlay) -> Unit = { app, returnTo ->
                selectedMenuApp = app
                appMenuReturnOverlay = returnTo
                if (returnTo == HomeOverlay.NONE) {
                    restoreFocusTarget = dockFocusRequester
                }
                activeOverlay = HomeOverlay.APP_MENU
            }

            val isOverlayOpen = activeOverlay != HomeOverlay.NONE
            val clockVisible = !clockSettings.hideDateTime
            val hasLiveWeather = weatherUiState.settings.enabled && weatherUiState.data != null
            val weatherSlot = resolveWeatherRenderSlot(
                launcherTheme = widgetSettings.launcherTheme,
                clockPosition = widgetSettings.clockPosition,
                clockVisible = clockVisible,
                menuRowPosition = widgetSettings.menuRowPosition,
                weatherPosition = weatherUiState.settings.widgetPosition,
                weatherEnabled = hasLiveWeather,
                combinedHeroStyle = widgetSettings.combinedHeroStyle
            )
            val showWeatherInline = weatherSlot == WeatherRenderSlot.INLINE_WITH_CLOCK
            val independentWeatherWidget: (@Composable (Alignment.Horizontal) -> Unit)? =
                weatherUiState.data?.takeIf { hasLiveWeather && !showWeatherInline }?.let { data ->
                    { hAlign ->
                        val weatherModifier = if (isZenMode) {
                            Modifier.graphicsLayer { alpha = zenChromeAlpha }
                        } else {
                            Modifier
                        }
                        HomeWeatherWidget(
                            weatherData = data,
                            settings = weatherUiState.settings,
                            launcherTheme = widgetSettings.launcherTheme,
                            horizontalAlignment = hAlign,
                            modifier = weatherModifier
                        )
                    }
                }
            val homeAppLongPress: ((AppInfoModel) -> Unit)? =
                if (parentalState.kidsModeEnabled) {
                    null
                } else {
                    { app -> openAppContextMenu(app, HomeOverlay.NONE) }
                }
            val favoritesSettingsAction =
                if (parentalState.kidsModeEnabled) openSettingsAction else openFavoritesSettingsAction

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusProperties {
                        onEnter = {
                            if (isOverlayOpen) {
                                cancelFocusChange()
                            }
                        }
                    }
            ) {
                when (widgetSettings.launcherTheme) {
                LauncherThemeStyle.TIZEN_OS -> {
                    TizenHomeOverlay(
                        homeVM = homeVM,
                        widgetSettings = widgetSettings,
                        showAllApps = showAllApps,
                        isConnected = checkInternetState is CheckInternetIsConnected,
                        isRailFocused = isTopBarFocused || isOverlayOpen,
                        toggleAppsFocusRequester = showAllAppFocusRequester,
                        searchFocusRequester = searchFocusRequester,
                        inputsFocusRequester = inputsFocusRequester,
                        quickFocusRequester = quickFocusRequester,
                        settingsFocusRequester = settingsFocusRequester,
                        wifiFocusRequester = wifiFocusRequester,
                        connectedInputsCount = connectedInputsCount,
                        onRailFocusChanged = onBarFocusChanged,
                        onToggleShowAllApps = { openAllAppsDrawer(AppCategoryFilter.ALL) },
                        onOpenSearch = openSearchOverlay,
                        onOpenInputs = openInputsPicker,
                        onOpenQuickPanel = openQuickPanel,
                        onOpenSettings = openSettingsAction,
                        onOpenNetwork = { deviceManagerVM.openNetworkSettings() },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                weatherUiState = weatherUiState,
                                showWeatherInline = showWeatherInline,
                                kidsModeEnabled = parentalState.kidsModeEnabled,
                                horizontalAlignment = hAlign
                            )
                        },
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        dockFocusRequester = dockFocusRequester,
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        onOpenFavoritesSettings = favoritesSettingsAction,
                        onAppLongPress = homeAppLongPress,
                        kidsModeEnabled = parentalState.kidsModeEnabled,
                        weatherSlot = weatherSlot,
                        weatherWidget = independentWeatherWidget
                    )
                }

                LauncherThemeStyle.FIRE_TV -> {
                    FireTvHomeOverlay(
                        homeVM = homeVM,
                        widgetSettings = widgetSettings,
                        showAllApps = showAllApps,
                        isConnected = checkInternetState is CheckInternetIsConnected,
                        isBarFocused = isTopBarFocused || isOverlayOpen,
                        toggleAppsFocusRequester = showAllAppFocusRequester,
                        searchFocusRequester = searchFocusRequester,
                        inputsFocusRequester = inputsFocusRequester,
                        quickFocusRequester = quickFocusRequester,
                        settingsFocusRequester = settingsFocusRequester,
                        wifiFocusRequester = wifiFocusRequester,
                        connectedInputsCount = connectedInputsCount,
                        onBarFocusChanged = onBarFocusChanged,
                        onToggleShowAllApps = { openAllAppsDrawer(AppCategoryFilter.ALL) },
                        onOpenSearch = openSearchOverlay,
                        onOpenInputs = openInputsPicker,
                        onOpenQuickPanel = openQuickPanel,
                        onOpenSettings = openSettingsAction,
                        onOpenNetwork = { deviceManagerVM.openNetworkSettings() },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                weatherUiState = weatherUiState,
                                showWeatherInline = showWeatherInline,
                                kidsModeEnabled = parentalState.kidsModeEnabled,
                                horizontalAlignment = hAlign
                            )
                        },
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        dockFocusRequester = dockFocusRequester,
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        onOpenFavoritesSettings = favoritesSettingsAction,
                        onAppLongPress = homeAppLongPress,
                        kidsModeEnabled = parentalState.kidsModeEnabled,
                        weatherSlot = weatherSlot,
                        weatherWidget = independentWeatherWidget
                    )
                }

                LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.ZEN_MODE -> {
                    val horizontalSafeInset = 48.dp
                    val commandStyle = if (isZenMode) CommandBarStyle.ZEN else CommandBarStyle.GLASS
                    val chromeAlphaModifier = if (isZenMode) {
                        Modifier.graphicsLayer { alpha = zenChromeAlpha }
                    } else {
                        Modifier
                    }
                    HomeHeroScaffold(
                        widgetSettings = widgetSettings,
                        launcherTheme = widgetSettings.launcherTheme,
                        startInset = horizontalSafeInset,
                        endInset = horizontalSafeInset,
                        visibleChannels = visibleChannels,
                        channelsListState = channelsListState,
                        heroKey = if (isZenMode) "zen_mode_hero" else "glassmorphism_hero",
                        weatherSlot = weatherSlot,
                        weatherWidget = independentWeatherWidget,
                        topBarContent = {
                            HomeCommandBar(
                                showAllApps = showAllApps,
                                isConnected = checkInternetState is CheckInternetIsConnected,
                                isFireTvStyle = false,
                                style = commandStyle,
                                toggleAppsFocusRequester = showAllAppFocusRequester,
                                searchFocusRequester = searchFocusRequester,
                                inputsFocusRequester = inputsFocusRequester,
                                quickFocusRequester = quickFocusRequester,
                                settingsFocusRequester = settingsFocusRequester,
                                wifiFocusRequester = wifiFocusRequester,
                                connectedInputsCount = connectedInputsCount,
                                onItemFocusChanged = onBarFocusChanged,
                                onToggleShowAllApps = { openAllAppsDrawer(AppCategoryFilter.ALL) },
                                onOpenSearch = openSearchOverlay,
                                onOpenInputs = openInputsPicker,
                                onOpenQuickPanel = openQuickPanel,
                                onOpenSettings = openSettingsAction,
                                onOpenNetwork = { deviceManagerVM.openNetworkSettings() },
                                modifier = chromeAlphaModifier
                            )
                        },
                        clockWidget = { hAlign ->
                            ClockAndDateSection(
                                dateTimeVM = dateTimeVM,
                                clockSettingsVM = clockSettingsVM,
                                widgetSettings = widgetSettings,
                                weatherUiState = weatherUiState,
                                showWeatherInline = showWeatherInline,
                                kidsModeEnabled = parentalState.kidsModeEnabled,
                                horizontalAlignment = hAlign
                            )
                        },
                        appShelf = { centered ->
                            Box(modifier = chromeAlphaModifier) {
                                ListApps(
                                    homeVM = homeVM,
                                    allowInitialFocus = !isTopBarFocused && !isOverlayOpen,
                                    menuRowStyle = widgetSettings.menuRowStyle,
                                    centered = centered,
                                    startContentPadding = horizontalSafeInset,
                                    endContentPadding = horizontalSafeInset,
                                    firstItemFocusRequester = dockFocusRequester,
                                    loadingColor = widgetSettings.launcherTheme.homeAccentColor,
                                    showAllApps = showAllApps,
                                    kidsModeEnabled = parentalState.kidsModeEnabled,
                                    onOpenFavoritesSettings = favoritesSettingsAction,
                                    onSwitchToAllApps = { openAllAppsDrawer(AppCategoryFilter.ALL) },
                                    onRetry = { homeVM.refreshApps() },
                                    onAppLongPress = homeAppLongPress
                                )
                            }
                        },
                        onOpenProgram = { program -> tvChannelsVM.openProgram(program) },
                        onChannelFocusChanged = { isChannelFocused = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            }

            if (!isOverlayOpen && nowPlayingState.isActive && channelsListState.firstVisibleItemIndex == 0) {
                val nowPlayingPlacement = resolveNowPlayingPlacement(
                    launcherTheme = widgetSettings.launcherTheme,
                    clockPosition = widgetSettings.clockPosition,
                    clockVisible = clockVisible,
                    menuRowPosition = widgetSettings.menuRowPosition,
                    weatherSlot = weatherSlot
                )
                val nowPlayingAlign = when (nowPlayingPlacement.corner) {
                    FloatingCorner.TOP_START -> Alignment.TopStart
                    FloatingCorner.TOP_END -> Alignment.TopEnd
                    FloatingCorner.BOTTOM_START -> Alignment.BottomStart
                    FloatingCorner.BOTTOM_END -> Alignment.BottomEnd
                }
                NowPlayingPill(
                    state = nowPlayingState,
                    launcherTheme = widgetSettings.launcherTheme,
                    onTogglePlayPause = { nowPlayingVM.togglePlayPause() },
                    onSkipNext = { nowPlayingVM.skipNext() },
                    modifier = Modifier
                        .align(nowPlayingAlign)
                        .padding(
                            top = nowPlayingPlacement.topDp.dp,
                            bottom = nowPlayingPlacement.bottomDp.dp,
                            start = nowPlayingPlacement.startDp.dp,
                            end = nowPlayingPlacement.endDp.dp
                        )
                )
            }

            if (!isOverlayOpen && activeAlert != null) {
                activeAlert?.let { alert ->
                    val bannerPlacement = resolveHardwareBannerPlacement(
                        launcherTheme = widgetSettings.launcherTheme,
                        clockPosition = widgetSettings.clockPosition,
                        clockVisible = clockVisible,
                        weatherSlot = weatherSlot
                    )
                    HardwareAlertBanner(
                        alert = alert,
                        launcherTheme = widgetSettings.launcherTheme,
                        onAction = {
                            hardwareAlertsVM.dismiss()
                            when (alert.kind) {
                                HardwareAlertKind.USB_STORAGE -> navController.navigate("local_file_picker")
                                HardwareAlertKind.GAMEPAD -> openAllAppsDrawer(AppCategoryFilter.GAMES)
                            }
                        },
                        onDismiss = { hardwareAlertsVM.dismiss() },
                        modifier = Modifier
                            .align(if (bannerPlacement.atBottom) Alignment.BottomCenter else Alignment.TopCenter)
                            .padding(
                                start = bannerPlacement.startOffsetDp.dp,
                                top = if (bannerPlacement.atBottom) 0.dp else bannerPlacement.verticalPaddingDp.dp,
                                bottom = if (bannerPlacement.atBottom) bannerPlacement.verticalPaddingDp.dp else 0.dp
                            )
                    )
                }
            }

            when (activeOverlay) {
                HomeOverlay.NONE -> Unit

                HomeOverlay.INPUTS -> {
                    TvInputPickerOverlay(
                        uiState = tvInputsState,
                        launcherTheme = widgetSettings.launcherTheme,
                        onSelectInput = { item ->
                            tvInputsVM.selectInput(item)
                            activeOverlay = HomeOverlay.NONE
                        },
                        onDismiss = { activeOverlay = HomeOverlay.NONE }
                    )
                }

                HomeOverlay.ALL_APPS -> {
                    AllAppsDrawerOverlay(
                        apps = allApps,
                        launcherTheme = widgetSettings.launcherTheme,
                        initialCategory = allAppsInitialCategory,
                        kidsModeEnabled = parentalState.kidsModeEnabled,
                        onLaunchApp = { app ->
                            activeOverlay = HomeOverlay.NONE
                            launchAppVM.launchApp(app.packageName)
                        },
                        onLongPressApp = { app ->
                            if (!parentalState.kidsModeEnabled) {
                                openAppContextMenu(app, HomeOverlay.ALL_APPS)
                            }
                        },
                        onDismiss = { activeOverlay = HomeOverlay.NONE }
                    )
                }

                HomeOverlay.SEARCH -> {
                    TvSearchOverlay(
                        apps = allApps,
                        channels = channelsUiState.allChannels,
                        launcherTheme = widgetSettings.launcherTheme,
                        onLaunchApp = { app ->
                            activeOverlay = HomeOverlay.NONE
                            launchAppVM.launchApp(app.packageName)
                        },
                        onOpenProgram = { program ->
                            activeOverlay = HomeOverlay.NONE
                            tvChannelsVM.openProgram(program)
                        },
                        onDismiss = { activeOverlay = HomeOverlay.NONE }
                    )
                }

                HomeOverlay.QUICK_PANEL -> {
                    QuickPanelOverlay(
                        storageInfo = storageInfo,
                        kidsModeEnabled = parentalState.kidsModeEnabled,
                        nightDimmingMode = ambienceSettings.nightDimmingMode,
                        hasMediaAccess = nowPlayingState.hasListenerPermission,
                        launcherTheme = widgetSettings.launcherTheme,
                        onOpenBluetooth = {
                            activeOverlay = HomeOverlay.NONE
                            quickPanelVM.openBluetoothSettings()
                        },
                        onOpenDisplaySound = {
                            activeOverlay = HomeOverlay.NONE
                            quickPanelVM.openDisplayAndSoundSettings()
                        },
                        onOpenStorage = {
                            activeOverlay = HomeOverlay.NONE
                            quickPanelVM.openStorageSettings()
                        },
                        onStartScreensaver = {
                            activeOverlay = HomeOverlay.NONE
                            quickPanelVM.startScreensaver()
                        },
                        onToggleKidsMode = {
                            if (parentalState.kidsModeEnabled && parentalState.hasPin) {
                                pinPromptReason = PinPromptReason.EXIT_KIDS_MODE
                                activeOverlay = HomeOverlay.PIN_PROMPT
                            } else {
                                parentalVM.setKidsModeEnabled(!parentalState.kidsModeEnabled)
                                homeVM.refreshApps()
                            }
                        },
                        onCycleNightDimming = { backgroundVM.cycleNightDimmingMode() },
                        onOpenMediaAccess = {
                            activeOverlay = HomeOverlay.NONE
                            quickPanelVM.openMediaAccessSettings()
                        },
                        onDismiss = { activeOverlay = HomeOverlay.NONE }
                    )
                }

                HomeOverlay.APP_MENU -> {
                    val targetApp = selectedMenuApp
                    if (targetApp != null) {
                        val isFav = homeVM.isFavorite(targetApp.packageName)
                        AppContextMenuOverlay(
                            app = targetApp,
                            isFavorite = isFav,
                            launcherTheme = widgetSettings.launcherTheme,
                            onMoveLeft = {
                                homeVM.moveApp(targetApp.packageName, -1)
                                homeActionToast = "Moved ${targetApp.name} left"
                            },
                            onMoveRight = {
                                homeVM.moveApp(targetApp.packageName, 1)
                                homeActionToast = "Moved ${targetApp.name} right"
                            },
                            onToggleFavorite = {
                                val added = homeVM.toggleFavorite(targetApp)
                                homeActionToast = if (added) {
                                    "Pinned ${targetApp.name} to Favorites"
                                } else {
                                    "Removed ${targetApp.name} from Favorites"
                                }
                                activeOverlay = appMenuReturnOverlay
                            },
                            onHideApp = {
                                homeVM.hideApp(targetApp.packageName)
                                homeActionToast = "Hidden ${targetApp.name} (restore in Settings)"
                                activeOverlay = appMenuReturnOverlay
                            },
                            onOpenAppInfo = {
                                activeOverlay = HomeOverlay.NONE
                                homeVM.openAppInfo(targetApp.packageName)
                            },
                            onUninstallApp = {
                                activeOverlay = HomeOverlay.NONE
                                homeVM.uninstallApp(targetApp.packageName)
                            },
                            onDismiss = { activeOverlay = appMenuReturnOverlay }
                        )
                    } else {
                        activeOverlay = HomeOverlay.NONE
                    }
                }

                HomeOverlay.PIN_PROMPT -> {
                    val promptTitle = when (pinPromptReason) {
                        PinPromptReason.OPEN_SETTINGS -> "Enter Settings PIN"
                        PinPromptReason.OPEN_FAVORITES -> "Enter Favorites PIN"
                        PinPromptReason.EXIT_KIDS_MODE -> "Exit Kids Mode"
                    }
                    PinPadOverlay(
                        title = promptTitle,
                        subtitle = "Enter your 4-digit PIN",
                        launcherTheme = widgetSettings.launcherTheme,
                        onSubmitPin = { entered ->
                            val valid = parentalVM.verifyPin(entered)
                            if (valid) {
                                activeOverlay = HomeOverlay.NONE
                                when (pinPromptReason) {
                                    PinPromptReason.OPEN_SETTINGS -> navController.navigate("guided_settings")
                                    PinPromptReason.OPEN_FAVORITES -> navController.navigate("favorite_apps_settings")
                                    PinPromptReason.EXIT_KIDS_MODE -> {
                                        parentalVM.setKidsModeEnabled(false)
                                        homeVM.refreshApps()
                                        homeActionToast = "Kids Mode turned off"
                                    }
                                }
                            }
                            valid
                        },
                        onDismiss = { activeOverlay = HomeOverlay.NONE }
                    )
                }
            }

            val visibleToast = if (!isOverlayOpen) {
                homeActionToast ?: tvInputsState.statusMessage
            } else {
                null
            }
            visibleToast?.let { statusMessage ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = if (widgetSettings.launcherTheme == LauncherThemeStyle.TIZEN_OS) 104.dp else 0.dp,
                            bottom = 28.dp
                        )
                        .testTag("tv_input_status_toast")
                        .neutralGlassSurface(CircleShape)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = statusMessage,
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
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
        LauncherThemeStyle.ZEN_MODE -> TVColors.ZenSoftSage
        LauncherThemeStyle.GLASSMORPHISM -> TVColors.AccentBlue
    }

@Composable
private fun ClockAndDateSection(
    dateTimeVM: FetchDateTimeViewModel,
    clockSettingsVM: ClockSettingsViewModel,
    widgetSettings: HomeWidgetSettings,
    weatherUiState: WeatherUiState,
    showWeatherInline: Boolean,
    kidsModeEnabled: Boolean,
    horizontalAlignment: Alignment.Horizontal,
) {
    val fetchDateTimeState by dateTimeVM.fetchDateTimeState.collectAsState()
    val clockSettings by clockSettingsVM.settings.collectAsState()

    Column(horizontalAlignment = horizontalAlignment) {
        if (!clockSettings.hideDateTime) {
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

                        ClockWidgetStyle.ZEN_SERENE -> TVTypography.HeaderLarge.copy(
                            color = TVColors.ZenWarmIvory,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.ExtraLight,
                            letterSpacing = 0.5.sp,
                            fontFeatureSettings = "tnum",
                            shadow = ClockLegibilityShadow
                        )

                        ClockWidgetStyle.INLINE_HORIZON, ClockWidgetStyle.SPLIT_FLIP_TILES -> TVTypography.HeaderLarge.copy(
                            color = TVColors.OnSurface,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = (-0.5).sp,
                            fontFeatureSettings = "tnum",
                            shadow = ClockLegibilityShadow
                        )
                    }

                    Box(modifier = Modifier.testTag("home_clock_widget")) {
                        if (widgetSettings.combinedHeroStyle != CombinedHeroStyle.SEPARATE) {
                            CombinedHeroWidget(
                                style = widgetSettings.combinedHeroStyle,
                                timeText = timeText,
                                dateText = dateText,
                                dateStyle = dateStyle,
                                weatherData = weatherUiState.data,
                                weatherSettings = weatherUiState.settings,
                                launcherTheme = widgetSettings.launcherTheme,
                                accentColor = accentColor,
                                horizontalAlignment = horizontalAlignment
                            )
                        } else when (widgetSettings.clockWidgetStyle) {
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

                            ClockWidgetStyle.ZEN_SERENE -> {
                                ZenSereneClockWidget(
                                    timeText = timeText,
                                    dateText = dateText,
                                    timeTextStyle = timeTextStyle,
                                    dateStyle = dateStyle,
                                    horizontalAlignment = horizontalAlignment
                                )
                            }

                            ClockWidgetStyle.INLINE_HORIZON -> {
                                ClockTimeAndDateContent(
                                    timeText = timeText,
                                    dateText = dateText,
                                    timeTextStyle = timeTextStyle,
                                    dateStyle = if (dateStyle == DateWidgetStyle.HIDDEN) {
                                        DateWidgetStyle.HIDDEN
                                    } else {
                                        DateWidgetStyle.INLINE
                                    },
                                    horizontalAlignment = horizontalAlignment
                                )
                            }

                            ClockWidgetStyle.SPLIT_FLIP_TILES -> {
                                SplitFlipTilesClockWidget(
                                    timeText = timeText,
                                    dateText = dateText,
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

        val weatherData = weatherUiState.data
        val showWeather = showWeatherInline && weatherUiState.settings.enabled && weatherData != null
        if (showWeather || kidsModeEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showWeather) {
                    HomeWeatherWidget(
                        weatherData = weatherData!!,
                        settings = weatherUiState.settings,
                        launcherTheme = widgetSettings.launcherTheme,
                        horizontalAlignment = horizontalAlignment
                    )
                }
                if (kidsModeEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .testTag("kids_mode_badge")
                            .neutralGlassSurface(CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChildCare,
                            contentDescription = "Kids Mode",
                            tint = TVColors.ZenSoftSage,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Kids Mode",
                            style = TVTypography.BodySmall.copy(
                                color = TVColors.OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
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

@Composable
private fun ZenSereneClockWidget(
    timeText: String,
    dateText: String,
    timeTextStyle: TextStyle,
    dateStyle: DateWidgetStyle,
    horizontalAlignment: Alignment.Horizontal,
) {
    val dateLabelStyle = TVTypography.BodySmall.copy(
        color = TVColors.ZenMutedText.copy(alpha = 0.90f),
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 1.1.sp,
        shadow = ClockLegibilityShadow
    )

    if (dateStyle == DateWidgetStyle.INLINE) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = timeText, style = timeTextStyle)
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(28.dp)
                    .background(TVColors.ZenSoftSage.copy(alpha = 0.85f), CircleShape)
            )
            Text(text = dateText, style = dateLabelStyle)
        }
    } else {
        Column(
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = timeText, style = timeTextStyle)
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(1.5.dp)
                    .background(TVColors.ZenSoftSage.copy(alpha = 0.90f), CircleShape)
            )
            when (dateStyle) {
                DateWidgetStyle.SUBTITLE -> {
                    Text(text = dateText, style = dateLabelStyle)
                }

                DateWidgetStyle.GLASS_CHIP -> {
                    Box(
                        modifier = Modifier
                            .background(TVColors.ZenWarmStone.copy(alpha = 0.72f), CircleShape)
                            .border(1.dp, TVColors.ZenWarmIvory.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = dateText,
                            style = dateLabelStyle.copy(fontSize = 12.sp)
                        )
                    }
                }

                DateWidgetStyle.INLINE, DateWidgetStyle.HIDDEN -> {}
            }
        }
    }
}
