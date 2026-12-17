package com.rofiq.launcherly.features.home.view.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.WeatherRenderSlot
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow

internal fun Modifier.neutralGlassSurface(shape: Shape): Modifier = this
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

enum class CommandBarStyle {
    GLASS,
    FIRE_TV,
    ZEN,
}

/**
 * Unified top command capsule shared across Glassmorphism, Fire TV, and Zen Mode themes.
 * Uses a consistent icon + label style across all three actions for 10ft clarity.
 */
@Composable
fun HomeCommandBar(
    showAllApps: Boolean,
    isConnected: Boolean,
    isFireTvStyle: Boolean,
    toggleAppsFocusRequester: FocusRequester,
    searchFocusRequester: FocusRequester? = null,
    inputsFocusRequester: FocusRequester? = null,
    quickFocusRequester: FocusRequester? = null,
    settingsFocusRequester: FocusRequester? = null,
    wifiFocusRequester: FocusRequester? = null,
    @Suppress("UNUSED_PARAMETER") connectedInputsCount: Int = 0,
    onItemFocusChanged: (Int, Boolean) -> Unit,
    onToggleShowAllApps: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenInputs: () -> Unit = {},
    onOpenQuickPanel: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenNetwork: () -> Unit,
    modifier: Modifier = Modifier,
    style: CommandBarStyle = if (isFireTvStyle) CommandBarStyle.FIRE_TV else CommandBarStyle.GLASS,
) {
    val containerModifier = when (style) {
        CommandBarStyle.FIRE_TV -> modifier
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

        CommandBarStyle.GLASS -> modifier
            .neutralGlassSurface(CircleShape)
            .padding(4.dp)

        CommandBarStyle.ZEN -> modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    }

    val onlineDotColor = when {
        style == CommandBarStyle.ZEN && isConnected -> TVColors.ZenSoftSage
        isConnected -> Color(0xFF4ADE80)
        else -> Color(0xFFF87171)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (style == CommandBarStyle.ZEN) 8.dp else 4.dp),
        modifier = containerModifier
    ) {
        HomeCommandBarPill(
            icon = if (showAllApps) Icons.Default.Star else Icons.Default.Apps,
            label = if (showAllApps) "Favorites" else "All Apps",
            contentDescription = if (showAllApps) "Show favorite apps" else "Show all apps",
            style = style,
            focusRequester = toggleAppsFocusRequester,
            onFocusChanged = { onItemFocusChanged(0, it) },
            onConfirm = onToggleShowAllApps
        )

        HomeCommandBarPill(
            icon = Icons.Default.Search,
            label = "Search",
            contentDescription = "Search apps and channels",
            style = style,
            focusRequester = searchFocusRequester,
            onFocusChanged = { onItemFocusChanged(1, it) },
            onConfirm = onOpenSearch,
            modifier = Modifier.testTag("home_search_button")
        )

        HomeCommandBarPill(
            icon = Icons.AutoMirrored.Filled.Input,
            label = "Inputs",
            contentDescription = "TV Inputs",
            style = style,
            focusRequester = inputsFocusRequester,
            onFocusChanged = { onItemFocusChanged(2, it) },
            onConfirm = onOpenInputs,
            modifier = Modifier.testTag("home_inputs_button")
        )

        HomeCommandBarPill(
            icon = Icons.Default.Tune,
            label = "Quick",
            contentDescription = "Quick Controls",
            style = style,
            focusRequester = quickFocusRequester,
            onFocusChanged = { onItemFocusChanged(3, it) },
            onConfirm = onOpenQuickPanel,
            modifier = Modifier.testTag("home_quick_button")
        )

        if (style == CommandBarStyle.FIRE_TV) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .width(1.dp)
                    .height(18.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            )
        }

        HomeCommandBarPill(
            icon = Icons.Default.Settings,
            label = "Settings",
            contentDescription = "Settings",
            style = style,
            focusRequester = settingsFocusRequester,
            onFocusChanged = { onItemFocusChanged(4, it) },
            onConfirm = onOpenSettings
        )

        HomeCommandBarPill(
            icon = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
            label = if (isConnected) "Online" else "Offline",
            contentDescription = if (isConnected) "Network online" else "Network offline",
            style = style,
            statusDotColor = onlineDotColor,
            focusRequester = wifiFocusRequester,
            onFocusChanged = { onItemFocusChanged(5, it) },
            onConfirm = onOpenNetwork
        )
    }
}

@Composable
private fun HomeCommandBarPill(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    style: CommandBarStyle,
    statusDotColor: Color? = null,
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "CommandBarPillScale"
    )

    val focusedBg = when (style) {
        CommandBarStyle.FIRE_TV -> Color.White
        CommandBarStyle.ZEN -> TVColors.ZenWarmIvory
        CommandBarStyle.GLASS -> TVColors.OnSurface
    }
    val focusedContent = when (style) {
        CommandBarStyle.FIRE_TV -> FireTvObsidian
        CommandBarStyle.ZEN -> TVColors.ZenSumiInk
        CommandBarStyle.GLASS -> TVColors.Background
    }
    val unfocusedContent = when (style) {
        CommandBarStyle.FIRE_TV -> Color.White
        CommandBarStyle.ZEN -> TVColors.ZenWarmIvory.copy(alpha = 0.56f)
        CommandBarStyle.GLASS -> TVColors.OnSurface
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        modifier = modifier
            .height(if (style == CommandBarStyle.FIRE_TV) 38.dp else 36.dp)
            .widthIn(min = if (style == CommandBarStyle.FIRE_TV) 38.dp else 36.dp)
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
                color = if (isFocused) focusedBg else Color.Transparent,
                shape = CircleShape
            )
            .padding(horizontal = if (isFocused) 12.dp else 9.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isFocused) focusedContent else unfocusedContent,
                modifier = Modifier.size(17.dp)
            )
            if (statusDotColor != null && !isFocused) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(6.dp)
                        .background(
                            color = if (style == CommandBarStyle.ZEN) {
                                statusDotColor.copy(alpha = 0.78f)
                            } else {
                                statusDotColor
                            },
                            shape = CircleShape
                        )
                )
            }
        }
        AnimatedVisibility(
            visible = isFocused,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 7.dp)
            ) {
                Text(
                    text = label,
                    color = focusedContent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (statusDotColor != null) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(color = statusDotColor, shape = CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Shared hero layout matrix + scrollable TV channels container used across all launcher themes.
 */
@Composable
fun HomeHeroScaffold(
    widgetSettings: HomeWidgetSettings,
    launcherTheme: LauncherThemeStyle,
    startInset: Dp,
    endInset: Dp,
    visibleChannels: List<TvChannelRow>,
    channelsListState: LazyListState,
    heroKey: String,
    topBarContent: (@Composable () -> Unit)?,
    clockWidget: @Composable (Alignment.Horizontal) -> Unit,
    appShelf: @Composable (centered: Boolean) -> Unit,
    onOpenProgram: (TvChannelProgram) -> Unit,
    onChannelFocusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    weatherSlot: WeatherRenderSlot = WeatherRenderSlot.NONE,
    weatherWidget: (@Composable (Alignment.Horizontal) -> Unit)? = null,
) {
    val clockHorizontalAlignment = when (widgetSettings.clockPosition) {
        ClockWidgetPosition.TOP_LEFT -> Alignment.Start
        ClockWidgetPosition.TOP_CENTER, ClockWidgetPosition.CENTER -> Alignment.CenterHorizontally
        ClockWidgetPosition.TOP_RIGHT -> Alignment.End
    }
    val menuCentered = widgetSettings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        widgetSettings.menuRowPosition == MenuRowPosition.CENTER_BAND
    val hasHeaderWeather = weatherWidget != null && (
        weatherSlot == WeatherRenderSlot.HEADER_START ||
            weatherSlot == WeatherRenderSlot.HEADER_START_BELOW_BAR ||
            weatherSlot == WeatherRenderSlot.HEADER_CENTER ||
            weatherSlot == WeatherRenderSlot.HEADER_CENTER_BELOW_BAR ||
            weatherSlot == WeatherRenderSlot.HEADER_END ||
            weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR
        )

    val heroContent: @Composable (Modifier) -> Unit = { heroModifier ->
        Box(modifier = heroModifier) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 28.dp,
                        bottom = if (visibleChannels.isNotEmpty()) 56.dp else 28.dp
                    )
            ) {
                val showHeaderRow = topBarContent != null ||
                    widgetSettings.clockPosition != ClockWidgetPosition.CENTER ||
                    hasHeaderWeather

                if (showHeaderRow) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = startInset, end = endInset)
                            .then(
                                if (topBarContent != null) Modifier.testTag("home_top_bar") else Modifier
                            )
                    ) {
                        when (widgetSettings.clockPosition) {
                            ClockWidgetPosition.TOP_LEFT -> {
                                Box(modifier = Modifier.align(Alignment.CenterStart)) {
                                    clockWidget(clockHorizontalAlignment)
                                }
                                if (topBarContent != null || weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR) {
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        topBarContent?.invoke()
                                        if (weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR && weatherWidget != null) {
                                            weatherWidget(Alignment.End)
                                        }
                                    }
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_CENTER && weatherWidget != null) {
                                    Box(modifier = Modifier.align(Alignment.Center)) {
                                        weatherWidget(Alignment.CenterHorizontally)
                                    }
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_END && weatherWidget != null && topBarContent == null) {
                                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                        weatherWidget(Alignment.End)
                                    }
                                }
                            }

                            ClockWidgetPosition.TOP_CENTER -> {
                                Box(modifier = Modifier.align(Alignment.Center)) {
                                    clockWidget(clockHorizontalAlignment)
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_START && weatherWidget != null) {
                                    Box(modifier = Modifier.align(Alignment.CenterStart)) {
                                        weatherWidget(Alignment.Start)
                                    }
                                }
                                if (topBarContent != null || weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR) {
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        topBarContent?.invoke()
                                        if (weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR && weatherWidget != null) {
                                            weatherWidget(Alignment.End)
                                        }
                                    }
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_END && weatherWidget != null && topBarContent == null) {
                                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                        weatherWidget(Alignment.End)
                                    }
                                }
                            }

                            ClockWidgetPosition.TOP_RIGHT -> {
                                if (topBarContent != null || weatherSlot == WeatherRenderSlot.HEADER_START_BELOW_BAR) {
                                    Column(
                                        horizontalAlignment = Alignment.Start,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.align(Alignment.TopStart)
                                    ) {
                                        topBarContent?.invoke()
                                        if (weatherSlot == WeatherRenderSlot.HEADER_START_BELOW_BAR && weatherWidget != null) {
                                            weatherWidget(Alignment.Start)
                                        }
                                    }
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_START && weatherWidget != null && topBarContent == null) {
                                    Box(modifier = Modifier.align(Alignment.CenterStart)) {
                                        weatherWidget(Alignment.Start)
                                    }
                                }
                                if (weatherSlot == WeatherRenderSlot.HEADER_CENTER && weatherWidget != null) {
                                    Box(modifier = Modifier.align(Alignment.Center)) {
                                        weatherWidget(Alignment.CenterHorizontally)
                                    }
                                }
                                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                    clockWidget(clockHorizontalAlignment)
                                }
                            }

                            ClockWidgetPosition.CENTER -> {
                                if (weatherSlot == WeatherRenderSlot.HEADER_START && weatherWidget != null) {
                                    Box(modifier = Modifier.align(Alignment.TopStart)) {
                                        weatherWidget(Alignment.Start)
                                    }
                                }
                                if (launcherTheme == LauncherThemeStyle.FIRE_TV) {
                                    if (topBarContent != null || weatherSlot == WeatherRenderSlot.HEADER_CENTER_BELOW_BAR) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.align(Alignment.TopCenter)
                                        ) {
                                            topBarContent?.invoke()
                                            if (weatherSlot == WeatherRenderSlot.HEADER_CENTER_BELOW_BAR && weatherWidget != null) {
                                                weatherWidget(Alignment.CenterHorizontally)
                                            }
                                        }
                                    }
                                    if (weatherSlot == WeatherRenderSlot.HEADER_END && weatherWidget != null) {
                                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                                            weatherWidget(Alignment.End)
                                        }
                                    }
                                } else {
                                    if (weatherSlot == WeatherRenderSlot.HEADER_CENTER && weatherWidget != null) {
                                        Box(modifier = Modifier.align(Alignment.TopCenter)) {
                                            weatherWidget(Alignment.CenterHorizontally)
                                        }
                                    }
                                    if (topBarContent != null || weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR) {
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            topBarContent?.invoke()
                                            if (weatherSlot == WeatherRenderSlot.HEADER_END_BELOW_BAR && weatherWidget != null) {
                                                weatherWidget(Alignment.End)
                                            }
                                        }
                                    }
                                    if (weatherSlot == WeatherRenderSlot.HEADER_END && weatherWidget != null && topBarContent == null) {
                                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                                            weatherWidget(Alignment.End)
                                        }
                                    }
                                }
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
                                        modifier = Modifier.padding(start = startInset, end = endInset)
                                    ) {
                                        clockWidget(Alignment.CenterHorizontally)
                                    }
                                    appShelf(true)
                                }
                            }

                            MenuRowPosition.TOP_BELOW_BAR -> {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                ) {
                                    appShelf(false)
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(start = startInset, end = endInset, bottom = 28.dp)
                                ) {
                                    clockWidget(Alignment.CenterHorizontally)
                                }
                            }

                            MenuRowPosition.BOTTOM_LEFT, MenuRowPosition.BOTTOM_CENTER -> {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(start = startInset, end = endInset, bottom = 84.dp)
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
                                    appShelf(menuCentered)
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
                            appShelf(menuCentered)
                        }
                    }

                    if (weatherWidget != null &&
                        (weatherSlot == WeatherRenderSlot.BODY_BOTTOM_END ||
                            weatherSlot == WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK)
                    ) {
                        val bottomOffset = if (weatherSlot == WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK) {
                            152.dp
                        } else {
                            if (visibleChannels.isNotEmpty()) 12.dp else 0.dp
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = endInset, bottom = bottomOffset)
                        ) {
                            weatherWidget(Alignment.End)
                        }
                    }
                }
            }

            TvChannelsHintPill(
                channelCount = visibleChannels.size,
                launcherTheme = launcherTheme,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }
    }

    if (visibleChannels.isEmpty()) {
        heroContent(modifier)
    } else {
        BoxWithConstraints(modifier = modifier) {
            val viewportHeight = maxHeight
            LazyColumn(
                state = channelsListState,
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = heroKey) {
                    heroContent(
                        Modifier
                            .fillMaxWidth()
                            .height(viewportHeight)
                    )
                }
                tvChannelItems(
                    visibleChannels = visibleChannels,
                    launcherTheme = launcherTheme,
                    startPadding = startInset,
                    endPadding = endInset,
                    onProgramClick = onOpenProgram,
                    onCardFocusChanged = onChannelFocusChanged
                )
            }
        }
    }
}
