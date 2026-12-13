package com.rofiq.launcherly.features.home.view.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rofiq.launcherly.features.home.view.homeAccentColor
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow

internal val FireTvObsidian = Color(0xFF080B10)
internal val FireTvSmokedGlass = Color(0xFF121722)

@Composable
fun FireTvHomeOverlay(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    showAllApps: Boolean,
    isConnected: Boolean,
    isBarFocused: Boolean,
    toggleAppsFocusRequester: FocusRequester,
    settingsFocusRequester: FocusRequester? = null,
    wifiFocusRequester: FocusRequester? = null,
    onBarFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
    visibleChannels: List<TvChannelRow> = emptyList(),
    channelsListState: LazyListState = rememberLazyListState(),
    dockFocusRequester: FocusRequester? = null,
    onOpenProgram: (TvChannelProgram) -> Unit = {},
    onChannelFocusChanged: (Boolean) -> Unit = {},
    onOpenFavoritesSettings: (() -> Unit)? = null,
) {
    val horizontalSafeInset = 48.dp

    HomeHeroScaffold(
        widgetSettings = widgetSettings,
        launcherTheme = LauncherThemeStyle.FIRE_TV,
        startInset = horizontalSafeInset,
        endInset = horizontalSafeInset,
        visibleChannels = visibleChannels,
        channelsListState = channelsListState,
        heroKey = "fire_tv_hero",
        topBarContent = {
            FireTvCommandBar(
                showAllApps = showAllApps,
                isConnected = isConnected,
                toggleAppsFocusRequester = toggleAppsFocusRequester,
                settingsFocusRequester = settingsFocusRequester,
                wifiFocusRequester = wifiFocusRequester,
                onItemFocusChanged = onBarFocusChanged,
                onToggleShowAllApps = onToggleShowAllApps,
                onOpenSettings = onOpenSettings,
                onOpenNetwork = onOpenNetwork
            )
        },
        clockWidget = clockWidget,
        appShelf = { centered ->
            ListApps(
                homeVM = homeVM,
                allowInitialFocus = !isBarFocused,
                menuRowStyle = widgetSettings.menuRowStyle,
                centered = centered,
                startContentPadding = horizontalSafeInset,
                endContentPadding = horizontalSafeInset,
                firstItemFocusRequester = dockFocusRequester,
                loadingColor = widgetSettings.launcherTheme.homeAccentColor,
                showAllApps = showAllApps,
                onOpenFavoritesSettings = onOpenFavoritesSettings,
                onSwitchToAllApps = onToggleShowAllApps,
                onRetry = { homeVM.refreshApps() }
            )
        },
        onOpenProgram = onOpenProgram,
        onChannelFocusChanged = onChannelFocusChanged,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
internal fun FireTvCommandBar(
    showAllApps: Boolean,
    isConnected: Boolean,
    toggleAppsFocusRequester: FocusRequester,
    onItemFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    settingsFocusRequester: FocusRequester? = null,
    wifiFocusRequester: FocusRequester? = null,
) {
    HomeCommandBar(
        showAllApps = showAllApps,
        isConnected = isConnected,
        isFireTvStyle = true,
        toggleAppsFocusRequester = toggleAppsFocusRequester,
        settingsFocusRequester = settingsFocusRequester,
        wifiFocusRequester = wifiFocusRequester,
        onItemFocusChanged = onItemFocusChanged,
        onToggleShowAllApps = onToggleShowAllApps,
        onOpenSettings = onOpenSettings,
        onOpenNetwork = onOpenNetwork
    )
}
