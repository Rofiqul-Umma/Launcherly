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
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition

@Composable
fun TizenHomeOverlay(
    homeVM: HomeViewModel,
    widgetSettings: HomeWidgetSettings,
    showAllApps: Boolean,
    isConnected: Boolean,
    isRailFocused: Boolean,
    favoritesFocusRequester: FocusRequester,
    onRailFocusChanged: (Int, Boolean) -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
) {
    val clockHorizontalAlignment = when (widgetSettings.clockPosition) {
        ClockWidgetPosition.TOP_LEFT -> Alignment.Start
        ClockWidgetPosition.TOP_CENTER, ClockWidgetPosition.CENTER -> Alignment.CenterHorizontally
        ClockWidgetPosition.TOP_RIGHT -> Alignment.End
    }
    val menuCentered = widgetSettings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        widgetSettings.menuRowPosition == MenuRowPosition.CENTER_BAND

    val tizenStartInset = 36.dp
    val tizenEndInset = 48.dp

    Row(modifier = Modifier.fillMaxSize()) {
        TizenNavigationRail(
            showAllApps = showAllApps,
            isConnected = isConnected,
            favoritesFocusRequester = favoritesFocusRequester,
            onItemFocusChanged = onRailFocusChanged,
            onSelectFavorites = onSelectFavorites,
            onSelectAllApps = onSelectAllApps,
            onOpenSettings = onOpenSettings,
            onOpenNetwork = onOpenNetwork
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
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
                        .padding(start = tizenStartInset, end = tizenEndInset)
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
                        startInset = tizenStartInset,
                        endInset = tizenEndInset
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
                                    modifier = Modifier.padding(start = tizenStartInset, end = tizenEndInset)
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
                                    .padding(start = tizenStartInset, end = tizenEndInset, bottom = 36.dp)
                            ) {
                                clockWidget(Alignment.CenterHorizontally)
                            }
                        }

                        MenuRowPosition.BOTTOM_LEFT, MenuRowPosition.BOTTOM_CENTER -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(start = tizenStartInset, end = tizenEndInset, bottom = 110.dp)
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
) {
    ListApps(
        homeVM = homeVM,
        allowInitialFocus = !isRailFocused,
        menuRowStyle = widgetSettings.menuRowStyle,
        centered = centered,
        allowLeftExit = true,
        startContentPadding = startInset,
        endContentPadding = endInset
    )
}

@Composable
fun TizenNavigationRail(
    showAllApps: Boolean,
    isConnected: Boolean,
    favoritesFocusRequester: FocusRequester,
    onItemFocusChanged: (Int, Boolean) -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectAllApps: () -> Unit,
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
                icon = Icons.Default.Star,
                label = "Favorites",
                isActiveTab = !showAllApps,
                isFirst = true,
                isLast = false,
                focusRequester = favoritesFocusRequester,
                onFocusChanged = { onItemFocusChanged(0, it) },
                onConfirm = onSelectFavorites
            )

            TizenRailItem(
                icon = Icons.Default.Apps,
                label = "All Apps",
                isActiveTab = showAllApps,
                isFirst = false,
                isLast = false,
                onFocusChanged = { onItemFocusChanged(1, it) },
                onConfirm = onSelectAllApps
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            TizenRailItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isActiveTab = false,
                isFirst = false,
                isLast = false,
                onFocusChanged = { onItemFocusChanged(2, it) },
                onConfirm = onOpenSettings
            )

            TizenRailItem(
                icon = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                label = if (isConnected) "Online" else "Offline",
                isActiveTab = false,
                isFirst = false,
                isLast = true,
                statusDotColor = if (isConnected) Color(0xFF4ADE80) else Color(0xFFF87171),
                onFocusChanged = { onItemFocusChanged(3, it) },
                onConfirm = onOpenNetwork
            )
        }
    }
}

@Composable
private fun TizenRailItem(
    icon: ImageVector,
    label: String,
    isActiveTab: Boolean,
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
        // Active tab left marker (Samsung One UI TV category indicator)
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(22.dp)
                .background(
                    color = if (isActiveTab) Color.White else Color.Transparent,
                    shape = RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp)
                )
        )

        Spacer(modifier = Modifier.width(6.dp))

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
                            color = when {
                                isFocused -> Color(0xFFF4F6FA)
                                isActiveTab -> Color.White.copy(alpha = 0.16f)
                                else -> Color.Transparent
                            },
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
                fontWeight = if (isFocused || isActiveTab) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isFocused || isActiveTab) TVColors.OnSurface else TVColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(9.dp))
    }
}
