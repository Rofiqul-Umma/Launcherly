package com.rofiq.launcherly.features.home.view.component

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home.view.homeAccentColor
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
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
    onRailFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
    visibleChannels: List<TvChannelRow> = emptyList(),
    channelsListState: LazyListState = rememberLazyListState(),
    dockFocusRequester: FocusRequester? = null,
    onOpenProgram: (TvChannelProgram) -> Unit = {},
    onChannelFocusChanged: (Boolean) -> Unit = {},
) {
    val tizenStartInset = 36.dp
    val tizenEndInset = 48.dp

    val heroContent: @Composable (Modifier) -> Unit = { heroModifier ->
        TizenHeroContent(
            homeVM = homeVM,
            widgetSettings = widgetSettings,
            isRailFocused = isRailFocused,
            startInset = tizenStartInset,
            endInset = tizenEndInset,
            channelCount = visibleChannels.size,
            dockFocusRequester = dockFocusRequester,
            clockWidget = clockWidget,
            modifier = heroModifier
        )
    }

    Row(modifier = Modifier.fillMaxSize()) {
        TizenNavigationRail(
            showAllApps = showAllApps,
            isConnected = isConnected,
            toggleAppsFocusRequester = toggleAppsFocusRequester,
            onItemFocusChanged = onRailFocusChanged,
            onToggleShowAllApps = onToggleShowAllApps,
            onOpenSettings = onOpenSettings,
            onOpenNetwork = onOpenNetwork
        )

        if (visibleChannels.isEmpty()) {
            heroContent(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val viewportHeight = maxHeight
                LazyColumn(
                    state = channelsListState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(key = "tizen_hero") {
                        heroContent(
                            Modifier
                                .fillMaxWidth()
                                .height(viewportHeight)
                        )
                    }
                    tvChannelItems(
                        visibleChannels = visibleChannels,
                        launcherTheme = LauncherThemeStyle.TIZEN_OS,
                        startPadding = tizenStartInset,
                        endPadding = tizenEndInset,
                        onProgramClick = onOpenProgram,
                        onCardFocusChanged = onChannelFocusChanged
                    )
                }
            }
        }
    }
}

@Composable
private fun TizenHeroContent(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    isRailFocused: Boolean,
    startInset: Dp,
    endInset: Dp,
    channelCount: Int,
    dockFocusRequester: FocusRequester?,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clockHorizontalAlignment = when (widgetSettings.clockPosition) {
        ClockWidgetPosition.TOP_LEFT -> Alignment.Start
        ClockWidgetPosition.TOP_CENTER, ClockWidgetPosition.CENTER -> Alignment.CenterHorizontally
        ClockWidgetPosition.TOP_RIGHT -> Alignment.End
    }
    val menuCentered = widgetSettings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        widgetSettings.menuRowPosition == MenuRowPosition.CENTER_BAND

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 28.dp, bottom = 22.dp)
        ) {
            if (widgetSettings.clockPosition != ClockWidgetPosition.CENTER) {
                val topAlign = when (widgetSettings.clockPosition) {
                    ClockWidgetPosition.TOP_LEFT -> Alignment.CenterStart
                    ClockWidgetPosition.TOP_CENTER -> Alignment.Center
                    ClockWidgetPosition.TOP_RIGHT -> Alignment.CenterEnd
                    ClockWidgetPosition.CENTER -> Alignment.Center
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = startInset, end = endInset)
                ) {
                    Box(modifier = Modifier.align(topAlign)) {
                        clockWidget(clockHorizontalAlignment)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val shelfBlock: @Composable () -> Unit = {
                    TizenAppShelfSection(
                        homeVM = homeVM,
                        widgetSettings = widgetSettings,
                        isRailFocused = isRailFocused,
                        centered = menuCentered,
                        startInset = startInset,
                        endInset = endInset,
                        dockFocusRequester = dockFocusRequester
                    )
                }

                if (widgetSettings.clockPosition == ClockWidgetPosition.CENTER) {
                    when (widgetSettings.menuRowPosition) {
                        MenuRowPosition.CENTER_BAND -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(22.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(start = startInset, end = endInset)
                                ) {
                                    clockWidget(Alignment.CenterHorizontally)
                                }
                                shelfBlock()
                            }
                        }

                        MenuRowPosition.TOP_BELOW_BAR -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                shelfBlock()
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(start = startInset, end = endInset, bottom = 36.dp)
                            ) {
                                clockWidget(Alignment.CenterHorizontally)
                            }
                        }

                        MenuRowPosition.BOTTOM_LEFT, MenuRowPosition.BOTTOM_CENTER -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(start = startInset, end = endInset, bottom = 110.dp)
                            ) {
                                clockWidget(Alignment.CenterHorizontally)
                            }
                            Box(
                                modifier = Modifier
                                    .align(
                                        if (menuCentered) Alignment.BottomCenter else Alignment.BottomStart
                                    )
                                    .fillMaxWidth()
                            ) {
                                shelfBlock()
                            }
                        }
                    }
                } else {
                    val shelfAlign = when (widgetSettings.menuRowPosition) {
                        MenuRowPosition.BOTTOM_LEFT -> Alignment.BottomStart
                        MenuRowPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                        MenuRowPosition.CENTER_BAND -> Alignment.Center
                        MenuRowPosition.TOP_BELOW_BAR -> Alignment.TopStart
                    }
                    val extraTop = if (widgetSettings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR) {
                        18.dp
                    } else {
                        0.dp
                    }
                    Box(
                        modifier = Modifier
                            .align(shelfAlign)
                            .fillMaxWidth()
                            .padding(top = extraTop)
                    ) {
                        shelfBlock()
                    }
                }
            }
        }

        TvChannelsHintPill(
            channelCount = channelCount,
            launcherTheme = LauncherThemeStyle.TIZEN_OS,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun TizenAppShelfSection(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    isRailFocused: Boolean,
    centered: Boolean,
    startInset: Dp,
    endInset: Dp,
    dockFocusRequester: FocusRequester?,
) {
    ListApps(
        homeVM = homeVM,
        allowInitialFocus = !isRailFocused,
        menuRowStyle = widgetSettings.menuRowStyle,
        centered = centered,
        allowLeftExit = true,
        startContentPadding = startInset,
        endContentPadding = endInset,
        firstItemFocusRequester = dockFocusRequester,
        loadingColor = widgetSettings.launcherTheme.homeAccentColor
    )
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
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .width(88.dp)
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
            .padding(vertical = 32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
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
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            TizenRailItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isFirst = false,
                isLast = false,
                onFocusChanged = { onItemFocusChanged(1, it) },
                onConfirm = onOpenSettings
            )

            TizenRailItem(
                icon = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                label = if (isConnected) "Online" else "Offline",
                isFirst = false,
                isLast = true,
                statusDotColor = if (isConnected) Color(0xFF4ADE80) else Color(0xFFF87171),
                onFocusChanged = { onItemFocusChanged(2, it) },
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
        modifier = Modifier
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
        Spacer(modifier = Modifier.width(9.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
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
                        modifier = Modifier.size(21.dp)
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

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isFocused) TVColors.OnSurface else TVColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(9.dp))
    }
}
