package com.rofiq.launcherly

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.ProvideTvTypography
import com.rofiq.launcherly.features.app_change_receiver.receiver.AppChangeReceiver
import com.rofiq.launcherly.features.app_management.view.HiddenAppsSettingsPage
import com.rofiq.launcherly.features.auth.view.LoginPage
import com.rofiq.launcherly.features.background_settings.view.BackgroundSettingsStep
import com.rofiq.launcherly.features.background_settings.view.TVFilePicker
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.backup_sync.view.BackupSyncSettingsPage
import com.rofiq.launcherly.features.check_internet.view_model.CheckInternetViewModel
import com.rofiq.launcherly.features.check_login.view.CheckLoginPage
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.favorite_apps.view.FavoriteAppsSettingsPage
import com.rofiq.launcherly.features.fetch_date_time.view_model.FetchDateTimeViewModel
import com.rofiq.launcherly.features.guided_settings.view.GuidedSettingsStep
import com.rofiq.launcherly.features.hardware_alerts.view_model.HardwareAlertsViewModel
import com.rofiq.launcherly.features.home.view.HomePage
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.view.HomeWidgetSettingsPage
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.now_playing.view_model.NowPlayingViewModel
import com.rofiq.launcherly.features.parental_controls.view.ParentalControlsSettingsPage
import com.rofiq.launcherly.features.parental_controls.view_model.ParentalControlsViewModel
import com.rofiq.launcherly.features.quick_panel.view_model.QuickPanelViewModel
import com.rofiq.launcherly.features.time_change_receiver.receiver.TimeChangeReceiver
import com.rofiq.launcherly.features.tv_channels.view.TvChannelsSettingsPage
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import com.rofiq.launcherly.features.tv_inputs.view_model.TvInputsViewModel
import com.rofiq.launcherly.features.weather.view_model.WeatherViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val homeVM: HomeViewModel by viewModels()
    private val fetchDateTimeVM: FetchDateTimeViewModel by viewModels()
    private val backgroundVM: BackgroundSettingsViewModel by viewModels()
    private val clockSettingsVM: ClockSettingsViewModel by viewModels()
    private val checkInternetVM: CheckInternetViewModel by viewModels()
    private val homeWidgetSettingsVM: HomeWidgetSettingsViewModel by viewModels()
    private val tvChannelsVM: TvChannelsViewModel by viewModels()
    private val tvInputsVM: TvInputsViewModel by viewModels()
    private val weatherVM: WeatherViewModel by viewModels()
    private val nowPlayingVM: NowPlayingViewModel by viewModels()
    private val quickPanelVM: QuickPanelViewModel by viewModels()
    private val hardwareAlertsVM: HardwareAlertsViewModel by viewModels()
    private val parentalVM: ParentalControlsViewModel by viewModels()

    private var appReceiver: AppChangeReceiver? = null
    private var timeReceiver: TimeChangeReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Launcherly)
        super.onCreate(savedInstanceState)

        val appColorScheme = darkColorScheme(
            primary = TVColors.OnSurface,
            onPrimary = TVColors.Background,
            background = TVColors.Background,
            onBackground = TVColors.OnSurface,
            surface = TVColors.Surface,
            onSurface = TVColors.OnSurface,
            surfaceVariant = TVColors.SurfaceVariant,
            onSurfaceVariant = TVColors.OnSurfaceVariant,
            outline = TVColors.Border,
        )

        setContent {
            val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
            @OptIn(ExperimentalComposeUiApi::class)
            MaterialTheme(colorScheme = appColorScheme) {
                ProvideTvTypography(themeStyle = widgetSettings.launcherTheme) {
                    val navController = rememberNavController()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { testTagsAsResourceId = true }
                    ) {
                        NavHost(navController = navController, startDestination = "check_login") {
                            composable("check_login") { CheckLoginPage(navController) }
                            composable("login") { LoginPage(navController = navController) }
                            composable("home") {
                                HomePage(
                                    navController = navController,
                                    homeVM = homeVM,
                                    dateTimeVM = fetchDateTimeVM,
                                    checkInternetVM = checkInternetVM,
                                    clockSettingsVM = clockSettingsVM,
                                    backgroundVM = backgroundVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM,
                                    tvChannelsVM = tvChannelsVM,
                                    tvInputsVM = tvInputsVM,
                                    weatherVM = weatherVM,
                                    nowPlayingVM = nowPlayingVM,
                                    quickPanelVM = quickPanelVM,
                                    hardwareAlertsVM = hardwareAlertsVM,
                                    parentalVM = parentalVM
                                )
                            }
                            composable("guided_settings") {
                                GuidedSettingsStep(
                                    clockSettingsVM = clockSettingsVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM,
                                    tvChannelsVM = tvChannelsVM,
                                    navController = navController
                                )
                            }
                            composable("background_settings") {
                                BackgroundSettingsStep(
                                    navController = navController,
                                    backgroundVM = backgroundVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("local_file_picker") {
                                TVFilePicker(
                                    navController = navController,
                                    backgroundVM = backgroundVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("favorite_apps_settings") {
                                FavoriteAppsSettingsPage(
                                    navController = navController,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("home_widget_settings") {
                                HomeWidgetSettingsPage(
                                    homeWidgetSettingsVM = homeWidgetSettingsVM,
                                    clockSettingsVM = clockSettingsVM,
                                    weatherVM = weatherVM,
                                    navController = navController
                                )
                            }
                            composable("tv_channels_settings") {
                                TvChannelsSettingsPage(
                                    navController = navController,
                                    tvChannelsVM = tvChannelsVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("hidden_apps_settings") {
                                HiddenAppsSettingsPage(
                                    navController = navController,
                                    homeVM = homeVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("parental_controls_settings") {
                                ParentalControlsSettingsPage(
                                    navController = navController,
                                    parentalVM = parentalVM,
                                    homeVM = homeVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM
                                )
                            }
                            composable("backup_sync_settings") {
                                BackupSyncSettingsPage(
                                    navController = navController,
                                    homeVM = homeVM,
                                    homeWidgetSettingsVM = homeWidgetSettingsVM,
                                    clockSettingsVM = clockSettingsVM,
                                    weatherVM = weatherVM,
                                    backgroundVM = backgroundVM,
                                    tvChannelsVM = tvChannelsVM,
                                    parentalVM = parentalVM
                                )
                            }
                        }
                    }
                }
            }
        }

        val appFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        timeReceiver = TimeChangeReceiver {
            fetchDateTimeVM.fetchCurrentDateTime()
        }
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            timeReceiver,
            timeFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        appReceiver = AppChangeReceiver { homeVM.refreshApps() }
        ContextCompat.registerReceiver(
            this,
            appReceiver,
            appFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        appReceiver?.let { runCatching { unregisterReceiver(it) } }
        timeReceiver?.let { runCatching { unregisterReceiver(it) } }
        appReceiver = null
        timeReceiver = null
    }
}
