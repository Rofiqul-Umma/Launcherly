package com.rofiq.launcherly.core.di

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.app_management.service.AppPreferencesService
import com.rofiq.launcherly.features.auth.service.AuthGateway
import com.rofiq.launcherly.features.auth.service.FirebaseAuthService
import com.rofiq.launcherly.features.background_settings.service.BackgroundSettingsService
import com.rofiq.launcherly.features.backup_sync.service.BackupSyncService
import com.rofiq.launcherly.features.check_internet.service.CheckInternetService
import com.rofiq.launcherly.features.clock_settings.service.ClockSettingsService
import com.rofiq.launcherly.features.device_manager.service.DeviceManagerService
import com.rofiq.launcherly.features.favorite_apps.service.FavoriteAppsService
import com.rofiq.launcherly.features.fetch_date_time.service.FetchDateTimeService
import com.rofiq.launcherly.features.generate_video_thumbnails.service.GenerateVideoThumbnailsService
import com.rofiq.launcherly.features.hardware_alerts.service.HardwareAlertsService
import com.rofiq.launcherly.features.home.service.HomeService
import com.rofiq.launcherly.features.home_layout.service.HomeWidgetSettingsService
import com.rofiq.launcherly.features.launch_app.service.LaunchAppService
import com.rofiq.launcherly.features.now_playing.service.NowPlayingService
import com.rofiq.launcherly.features.parental_controls.service.ParentalControlsService
import com.rofiq.launcherly.features.quick_panel.service.DeviceStatusService
import com.rofiq.launcherly.features.tv_channels.service.TvChannelsService
import com.rofiq.launcherly.features.tv_inputs.service.TvInputService
import com.rofiq.launcherly.features.weather.service.WeatherService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSharedPrefsHelper(@ApplicationContext context: Context): SharedPrefsHelper {
        return SharedPrefsHelper(context)
    }

    @Provides
    @Singleton
    fun provideAppPreferencesService(sharedPrefs: SharedPrefsHelper): AppPreferencesService {
        return AppPreferencesService(sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideParentalControlsService(sharedPrefs: SharedPrefsHelper): ParentalControlsService {
        return ParentalControlsService(sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideHomeService(
        @ApplicationContext context: Context,
        favoriteAppsService: FavoriteAppsService,
        appPreferencesService: AppPreferencesService,
        parentalControlsService: ParentalControlsService,
    ): HomeService {
        return HomeService(context, favoriteAppsService, appPreferencesService, parentalControlsService)
    }

    @Provides
    @Singleton
    fun provideClockSettingsService(sharedPrefs: SharedPrefsHelper): ClockSettingsService {
        return ClockSettingsService(sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideHomeWidgetSettingsService(sharedPrefs: SharedPrefsHelper): HomeWidgetSettingsService {
        return HomeWidgetSettingsService(sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideFetchDateTimeService(clockSettingsService: ClockSettingsService): FetchDateTimeService {
        return FetchDateTimeService(clockSettingsService)
    }

    @Provides
    @Singleton
    fun provideCheckInternetService(@ApplicationContext context: Context): CheckInternetService {
        return CheckInternetService(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Provides
    @Singleton
    fun provideAuthGateway(auth: FirebaseAuth, sharedPrefs: SharedPrefsHelper): AuthGateway {
        return FirebaseAuthService(auth, sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideDeviceManagerService(@ApplicationContext context: Context): DeviceManagerService {
        return DeviceManagerService(context)
    }

    @Provides
    @Singleton
    fun provideLaunchAppService(@ApplicationContext context: Context): LaunchAppService {
        return LaunchAppService(context)
    }

    @Provides
    @Singleton
    fun provideBackgroundSettingsService(
        sharedPrefs: SharedPrefsHelper,
        @ApplicationContext context: Context,
    ): BackgroundSettingsService {
        return BackgroundSettingsService(sharedPrefs, context)
    }

    @Provides
    @Singleton
    fun provideGenerateVideoThumbnailsService(@ApplicationContext context: Context): GenerateVideoThumbnailsService {
        return GenerateVideoThumbnailsService(context)
    }

    @Provides
    @Singleton
    fun provideFavoriteAppsService(@ApplicationContext context: Context): FavoriteAppsService {
        return FavoriteAppsService(context)
    }

    @Provides
    @Singleton
    fun provideTvChannelsService(
        @ApplicationContext context: Context,
        sharedPrefs: SharedPrefsHelper,
    ): TvChannelsService {
        return TvChannelsService(context, sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideTvInputService(@ApplicationContext context: Context): TvInputService {
        return TvInputService(context)
    }

    @Provides
    @Singleton
    fun provideDeviceStatusService(@ApplicationContext context: Context): DeviceStatusService {
        return DeviceStatusService(context)
    }

    @Provides
    @Singleton
    fun provideWeatherService(sharedPrefs: SharedPrefsHelper): WeatherService {
        return WeatherService(sharedPrefs)
    }

    @Provides
    @Singleton
    fun provideNowPlayingService(@ApplicationContext context: Context): NowPlayingService {
        return NowPlayingService(context)
    }

    @Provides
    @Singleton
    fun provideHardwareAlertsService(@ApplicationContext context: Context): HardwareAlertsService {
        return HardwareAlertsService(context)
    }

    @Provides
    @Singleton
    fun provideBackupSyncService(
        @ApplicationContext context: Context,
        sharedPrefs: SharedPrefsHelper,
        authGateway: AuthGateway,
        homeWidgetSettingsService: HomeWidgetSettingsService,
        clockSettingsService: ClockSettingsService,
        favoriteAppsService: FavoriteAppsService,
        appPreferencesService: AppPreferencesService,
        parentalControlsService: ParentalControlsService,
        weatherService: WeatherService,
        backgroundSettingsService: BackgroundSettingsService,
        tvChannelsService: TvChannelsService,
    ): BackupSyncService {
        return BackupSyncService(
            context = context,
            sharedPrefs = sharedPrefs,
            authGateway = authGateway,
            homeWidgetSettingsService = homeWidgetSettingsService,
            clockSettingsService = clockSettingsService,
            favoriteAppsService = favoriteAppsService,
            appPreferencesService = appPreferencesService,
            parentalControlsService = parentalControlsService,
            weatherService = weatherService,
            backgroundSettingsService = backgroundSettingsService,
            tvChannelsService = tvChannelsService
        )
    }
}
