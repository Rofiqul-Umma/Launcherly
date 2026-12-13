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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home.view.homeAccentColor
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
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
) {
    val horizontalSafeInset = 48.dp
    val commandBar: @Composable () -> Unit = {
        FireTvCommandBar(
            showAllApps = showAllApps,
            isConnected = isConnected,
            toggleAppsFocusRequester = toggleAppsFocusRequester,
            onItemFocusChanged = onBarFocusChanged,
            onToggleShowAllApps = onToggleShowAllApps,
            onOpenSettings = onOpenSettings,
            onOpenNetwork = onOpenNetwork
        )
    }

    val heroContent: @Composable (Modifier) -> Unit = { heroModifier ->
        FireTvHeroContent(
            homeVM = homeVM,
            widgetSettings = widgetSettings,
            isBarFocused = isBarFocused,
            horizontalSafeInset = horizontalSafeInset,
            channelCount = visibleChannels.size,
            dockFocusRequester = dockFocusRequester,
            commandBar = commandBar,
            clockWidget = clockWidget,
            modifier = heroModifier
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Multi-stop smooth top & bottom obsidian scrims for 10ft legibility without harsh banding
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            FireTvObsidian.copy(alpha = 0.80f),
                            FireTvObsidian.copy(alpha = 0.32f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            FireTvObsidian.copy(alpha = 0.45f),
                            FireTvObsidian.copy(alpha = 0.86f)
                        )
                    )
                )
        )

        if (visibleChannels.isEmpty()) {
            heroContent(Modifier.fillMaxSize())
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewportHeight = maxHeight
                LazyColumn(
                    state = channelsListState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(key = "fire_tv_hero") {
                        heroContent(
                            Modifier
                                .fillMaxWidth()
                                .height(viewportHeight)
                        )
                    }
                    tvChannelItems(
                        visibleChannels = visibleChannels,
                        launcherTheme = LauncherThemeStyle.FIRE_TV,
                        startPadding = horizontalSafeInset,
                        endPadding = horizontalSafeInset,
                        onProgramClick = onOpenProgram,
                        onCardFocusChanged = onChannelFocusChanged
                    )
                }
            }
        }
    }
}

@Composable
private fun FireTvHeroContent(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    isBarFocused: Boolean,
    horizontalSafeInset: androidx.compose.ui.unit.Dp,
    channelCount: Int,
    dockFocusRequester: FocusRequester?,
    commandBar: @Composable () -> Unit,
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

    val shelfRow: @Composable () -> Unit = {
        ListApps(
            homeVM = homeVM,
            allowInitialFocus = !isBarFocused,
            menuRowStyle = widgetSettings.menuRowStyle,
            centered = menuCentered,
            startContentPadding = horizontalSafeInset,
            endContentPadding = horizontalSafeInset,
            firstItemFocusRequester = dockFocusRequester,
            loadingColor = widgetSettings.launcherTheme.homeAccentColor
        )
    }

    Box(modifier = modifier) {
        Column(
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
                            clockWidget(clockHorizontalAlignment)
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            commandBar()
                        }
                    }

                    ClockWidgetPosition.TOP_CENTER -> {
                        Box(modifier = Modifier.align(Alignment.Center)) {
                            clockWidget(clockHorizontalAlignment)
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            commandBar()
                        }
                    }

                    ClockWidgetPosition.TOP_RIGHT -> {
                        Box(modifier = Modifier.align(Alignment.CenterStart)) {
                            commandBar()
                        }
                        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                            clockWidget(clockHorizontalAlignment)
                        }
                    }

                    ClockWidgetPosition.CENTER -> {
                        Box(modifier = Modifier.align(Alignment.TopCenter)) {
                            commandBar()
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
                                Box(modifier = Modifier.padding(horizontal = horizontalSafeInset)) {
                                    clockWidget(Alignment.CenterHorizontally)
                                }
                                shelfRow()
                            }
                        }

                        MenuRowPosition.TOP_BELOW_BAR -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                shelfRow()
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = horizontalSafeInset)
                                    .padding(bottom = 36.dp)
                            ) {
                                clockWidget(Alignment.CenterHorizontally)
                            }
                        }

                        MenuRowPosition.BOTTOM_LEFT, MenuRowPosition.BOTTOM_CENTER -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = horizontalSafeInset)
                                    .padding(bottom = 84.dp)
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
                                shelfRow()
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
                        shelfRow()
                    }
                }
            }
        }

        TvChannelsHintPill(
            channelCount = channelCount,
            launcherTheme = LauncherThemeStyle.FIRE_TV,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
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
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(FireTvSmokedGlass.copy(alpha = 0.80f), CircleShape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f)
                    )
                ),
                shape = CircleShape
            )
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        FireTvCapsuleTab(
            icon = if (showAllApps) Icons.Default.Star else Icons.Default.Apps,
            label = if (showAllApps) "Favorites" else "All apps",
            focusRequester = toggleAppsFocusRequester,
            onFocusChanged = { onItemFocusChanged(0, it) },
            onConfirm = onToggleShowAllApps
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .width(1.dp)
                .height(18.dp)
                .background(Color.White.copy(alpha = 0.14f))
        )

        FireTvCapsuleIconButton(
            icon = Icons.Default.Settings,
            contentDescription = "Settings",
            onFocusChanged = { onItemFocusChanged(1, it) },
            onConfirm = onOpenSettings
        )

        FireTvNetworkPill(
            isConnected = isConnected,
            onFocusChanged = { onItemFocusChanged(2, it) },
            onConfirm = onOpenNetwork
        )
    }
}

@Composable
private fun FireTvCapsuleTab(
    icon: ImageVector,
    label: String,
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "FireTvTabScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(38.dp)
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
            .focusable()
            .background(
                color = if (isFocused) Color.White else Color.Transparent,
                shape = CircleShape
            )
            .padding(horizontal = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) FireTvObsidian else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = if (isFocused) FireTvObsidian else Color.White,
                fontSize = 13.sp,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FireTvCapsuleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "FireTvIconScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .background(
                color = if (isFocused) Color.White else Color.Transparent,
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isFocused) FireTvObsidian else Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FireTvNetworkPill(
    isConnected: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "FireTvNetScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(38.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .background(
                color = if (isFocused) Color.White else Color.Transparent,
                shape = CircleShape
            )
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
            contentDescription = if (isConnected) "Online" else "Offline",
            tint = if (isFocused) FireTvObsidian else Color.White,
            modifier = Modifier.size(18.dp)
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
