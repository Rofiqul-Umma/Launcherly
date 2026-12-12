package com.rofiq.launcherly.features.background_settings.view_model

import com.rofiq.launcherly.features.background_settings.model.BackgroundSetting
import com.rofiq.launcherly.features.background_settings.model.MediaItemModel

interface BackgroundSettingsState

object BackgroundSettingsInitial : BackgroundSettingsState

object BackgroundSettingsLoading : BackgroundSettingsState

data class BackgroundSettingsLoaded(
    val availableBackgrounds: List<BackgroundSetting>,
    val currentBackground: BackgroundSetting
) : BackgroundSettingsState

data class BackgroundSettingsError(val message: String) : BackgroundSettingsState

sealed interface MediaStoreState

object MediaStoreIdle : MediaStoreState

object MediaStoreLoading : MediaStoreState

data class MediaStoreSuccess(val data: List<MediaItemModel>) : MediaStoreState

object MediaStoreEmpty : MediaStoreState

data class MediaStoreError(val message: String) : MediaStoreState