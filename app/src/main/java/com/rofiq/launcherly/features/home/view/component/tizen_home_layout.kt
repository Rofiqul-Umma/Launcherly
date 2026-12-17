package com.rofiq.launcherly.features.home.view.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Input
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view.homeAccentColor
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.WeatherRenderSlot
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow

@Composable
fun TizenHomeOverlay(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    showAllApps: Boolean,
    isConnected: Boolean,
    isRailFocused: Boolean,
    toggleAppsFocusRequester: FocusRequester,
    searchFocusRequester: FocusRequester? = null,
    inputsFocusRequester: FocusRequester? = null,
    quickFocusRequester: FocusRequester? = null,
    settingsFocusRequester: FocusRequester? = null,
    wifiFocusRequester: FocusRequester? = null,
    connectedInputsCount: Int = 0,
    onRailFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenInputs: () -> Unit = {},
    onOpenQuickPanel: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
    visibleChannels: List<TvChannelRow> = emptyList(),
    channelsListState: LazyListState = rememberLazyListState(),
    dockFocusRequester: FocusRequester? = null,
    onOpenProgram: (TvChannelProgram) -> Unit = {},
    onChannelFocusChanged: (Boolean) -> Unit = {},
    onOpenFavoritesSettings: (() -> Unit)? = null,
    onAppLongPress: ((AppInfoModel) -> Unit)? = null,
    kidsModeEnabled: Boolean = false,
    weatherSlot: WeatherRenderSlot = WeatherRenderSlot.NONE,
    weatherWidget: (@Composable (Alignment.Horizontal) -> Unit)? = null,
) {
    val tizenStartInset = 32.dp
    val tizenEndInset = 48.dp

    Row(modifier = Modifier.fillMaxSize()) {
        TizenNavigationRail(
            showAllApps = showAllApps,
            isConnected = isConnected,
            toggleAppsFocusRequester = toggleAppsFocusRequester,
            searchFocusRequester = searchFocusRequester,
            inputsFocusRequester = inputsFocusRequester,
            quickFocusRequester = quickFocusRequester,
            settingsFocusRequester = settingsFocusRequester,
            wifiFocusRequester = wifiFocusRequester,
            connectedInputsCount = connectedInputsCount,
            onItemFocusChanged = onRailFocusChanged,
            onToggleShowAllApps = onToggleShowAllApps,
            onOpenSearch = onOpenSearch,
            onOpenInputs = onOpenInputs,
            onOpenQuickPanel = onOpenQuickPanel,
            onOpenSettings = onOpenSettings,
            onOpenNetwork = onOpenNetwork
        )

        HomeHeroScaffold(
            widgetSettings = widgetSettings,
            launcherTheme = LauncherThemeStyle.TIZEN_OS,
            startInset = tizenStartInset,
            endInset = tizenEndInset,
            visibleChannels = visibleChannels,
            channelsListState = channelsListState,
            heroKey = "tizen_hero",
            weatherSlot = weatherSlot,
            weatherWidget = weatherWidget,
            topBarContent = null,
            clockWidget = clockWidget,
            appShelf = { centered ->
                ListApps(
                    homeVM = homeVM,
                    allowInitialFocus = !isRailFocused,
                    menuRowStyle = widgetSettings.menuRowStyle,
                    centered = centered,
                    allowLeftExit = true,
                    startContentPadding = tizenStartInset,
                    endContentPadding = tizenEndInset,
                    firstItemFocusRequester = dockFocusRequester,
                    loadingColor = widgetSettings.launcherTheme.homeAccentColor,
                    showAllApps = showAllApps,
                    kidsModeEnabled = kidsModeEnabled,
                    onOpenFavoritesSettings = onOpenFavoritesSettings,
                    onSwitchToAllApps = onToggleShowAllApps,
                    onRetry = { homeVM.refreshApps() },
                    onAppLongPress = onAppLongPress
                )
            },
            onOpenProgram = onOpenProgram,
            onChannelFocusChanged = onChannelFocusChanged,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
fun TizenNavigationRail(
    showAllApps: Boolean,
    isConnected: Boolean,
    toggleAppsFocusRequester: FocusRequester,
    onItemFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    modifier: Modifier = Modifier,
    searchFocusRequester: FocusRequester? = null,
    inputsFocusRequester: FocusRequester? = null,
    quickFocusRequester: FocusRequester? = null,
    settingsFocusRequester: FocusRequester? = null,
    wifiFocusRequester: FocusRequester? = null,
    @Suppress("UNUSED_PARAMETER") connectedInputsCount: Int = 0,
    onOpenSearch: () -> Unit = {},
    onOpenInputs: () -> Unit = {},
    onOpenQuickPanel: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .width(104.dp)
            .fillMaxHeight()
            .testTag("home_top_bar")
            .background(Color(0xFF101318).copy(alpha = 0.86f))
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TizenRailItem(
                icon = if (showAllApps) Icons.Default.Star else Icons.Default.Apps,
                label = if (showAllApps) "Favorites" else "All Apps",
                isFirst = true,
                isLast = false,
                focusRequester = toggleAppsFocusRequester,
                onFocusChanged = { onItemFocusChanged(0, it) },
                onConfirm = onToggleShowAllApps
            )

            TizenRailItem(
                icon = Icons.Default.Search,
                label = "Search",
                isFirst = false,
                isLast = false,
                focusRequester = searchFocusRequester,
                onFocusChanged = { onItemFocusChanged(1, it) },
                onConfirm = onOpenSearch,
                modifier = Modifier.testTag("home_search_button")
            )

            TizenRailItem(
                icon = Icons.AutoMirrored.Filled.Input,
                label = "Inputs",
                isFirst = false,
                isLast = false,
                focusRequester = inputsFocusRequester,
                onFocusChanged = { onItemFocusChanged(2, it) },
                onConfirm = onOpenInputs,
                modifier = Modifier.testTag("home_inputs_button")
            )

            TizenRailItem(
                icon = Icons.Default.Tune,
                label = "Quick",
                isFirst = false,
                isLast = false,
                focusRequester = quickFocusRequester,
                onFocusChanged = { onItemFocusChanged(3, it) },
                onConfirm = onOpenQuickPanel,
                modifier = Modifier.testTag("home_quick_button")
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TizenRailItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isFirst = false,
                isLast = false,
                focusRequester = settingsFocusRequester,
                onFocusChanged = { onItemFocusChanged(4, it) },
                onConfirm = onOpenSettings
            )

            TizenRailItem(
                icon = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                label = if (isConnected) "Online" else "Offline",
                isFirst = false,
                isLast = true,
                statusDotColor = if (isConnected) Color(0xFF4ADE80) else Color(0xFFF87171),
                focusRequester = wifiFocusRequester,
                onFocusChanged = { onItemFocusChanged(5, it) },
                onConfirm = onOpenNetwork
            )
        }
    }
}

@Composable
private fun TizenRailItem(
    icon: ImageVector,
    label: String,
    isFirst: Boolean,
    isLast: Boolean,
    focusRequester: FocusRequester? = null,
    statusDotColor: Color? = null,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "TizenRailScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    ((keyEvent.key == Key.DirectionUp && isFirst) ||
                        (keyEvent.key == Key.DirectionDown && isLast))
                ) {
                    true
                } else {
                    false
                }
            }
            .focusable()
            .padding(vertical = 4.dp)
    ) {
        Spacer(modifier = Modifier.width(6.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = if (isFocused) Color(0xFFF4F6FA) else Color.White.copy(alpha = 0.12f),
                            shape = CircleShape
                        )
                        .then(
                            if (isFocused) {
                                Modifier.border(1.5.dp, Color.White, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isFocused) Color(0xFF121418) else TVColors.OnSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (statusDotColor != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(7.dp)
                            .background(statusDotColor, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isFocused) TVColors.OnSurface else TVColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(6.dp))
    }
}
