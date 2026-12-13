package com.rofiq.launcherly.features.home_layout.view

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home.view.component.TizenSquircleShape
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import kotlinx.coroutines.delay

private data class WidgetOptionRow(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isReset: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun HomeWidgetSettingsPage(
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
    @Suppress("UNUSED_PARAMETER") navController: NavController,
) {
    val settings by homeWidgetSettingsVM.settings.collectAsState()

    HomeWidgetSettingsContent(
        settings = settings,
        onCycleLauncherTheme = { homeWidgetSettingsVM.cycleLauncherTheme() },
        onCycleClockStyle = { homeWidgetSettingsVM.cycleClockWidgetStyle() },
        onCycleDateStyle = { homeWidgetSettingsVM.cycleDateWidgetStyle() },
        onCycleClockPosition = { homeWidgetSettingsVM.cycleClockPosition() },
        onCycleMenuRowStyle = { homeWidgetSettingsVM.cycleMenuRowStyle() },
        onCycleMenuRowPosition = { homeWidgetSettingsVM.cycleMenuRowPosition() },
        onResetDefaults = { homeWidgetSettingsVM.resetDefaults() }
    )
}

@Composable
fun HomeWidgetSettingsContent(
    settings: HomeWidgetSettings,
    onCycleClockStyle: () -> Unit,
    onCycleDateStyle: () -> Unit,
    onCycleClockPosition: () -> Unit,
    onCycleMenuRowStyle: () -> Unit,
    onCycleMenuRowPosition: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
    onCycleLauncherTheme: () -> Unit = {},
) {
    val isTizen = settings.launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTv = settings.launcherTheme == LauncherThemeStyle.FIRE_TV
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2_200L)
            toastMessage = null
        }
    }

    val options = listOf(
        WidgetOptionRow(
            title = "Design Theme",
            description = "${settings.launcherTheme.label} · ${settings.launcherTheme.subtitle}",
            icon = Icons.Default.Palette,
            onClick = {
                onCycleLauncherTheme()
                toastMessage = "Switched Design Theme"
            }
        ),
        WidgetOptionRow(
            title = "Clock Style",
            description = "${settings.clockWidgetStyle.label} · ${settings.clockWidgetStyle.subtitle}",
            icon = Icons.Default.Schedule,
            onClick = {
                onCycleClockStyle()
                toastMessage = "Updated Clock Style"
            }
        ),
        WidgetOptionRow(
            title = "Date Style",
            description = "${settings.dateWidgetStyle.label} · ${settings.dateWidgetStyle.subtitle}",
            icon = Icons.Default.CalendarMonth,
            onClick = {
                onCycleDateStyle()
                toastMessage = "Updated Date Style"
            }
        ),
        WidgetOptionRow(
            title = "Clock & Date Position",
            description = settings.clockPosition.label,
            icon = Icons.Default.OpenWith,
            onClick = {
                onCycleClockPosition()
                toastMessage = "Updated Clock Position"
            }
        ),
        WidgetOptionRow(
            title = "App Row Style",
            description = "${settings.menuRowStyle.label} · ${settings.menuRowStyle.subtitle}",
            icon = Icons.Default.GridView,
            onClick = {
                onCycleMenuRowStyle()
                toastMessage = "Updated App Row Style"
            }
        ),
        WidgetOptionRow(
            title = "App Row Position",
            description = settings.menuRowPosition.label,
            icon = Icons.Default.Tune,
            onClick = {
                onCycleMenuRowPosition()
                toastMessage = "Updated App Row Position"
            }
        ),
        WidgetOptionRow(
            title = "Reset Layout",
            description = "Restore default glassmorphism & positions",
            icon = Icons.Default.RestartAlt,
            isReset = true,
            onClick = {
                onResetDefaults()
                toastMessage = "Layout restored to default"
            }
        )
    )

    val firstFocusRequester = remember { FocusRequester() }
    var isFirstFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = firstFocusRequester,
            isAlreadyFocused = { isFirstFocused }
        )
    }

    val toastAlpha by animateFloatAsState(
        targetValue = if (toastMessage != null) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "TizenToastAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                when {
                    isTizen -> Color(0xFF0D0F14)
                    isFireTv -> Color(0xFF0B0E14)
                    else -> TVColors.Background
                }
            )
            .padding(horizontal = 48.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(36.dp)
        ) {
            // Left Pane (44%): Header + Live Miniature 16:9 TV Preview
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Home Widgets & Layout",
                        style = TVTypography.HeaderLarge.copy(
                            color = TVColors.OnSurface,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose Glassmorphism, Tizen TV OS, or Fire TV, styles & positions",
                        style = TVTypography.BodyRegular.copy(color = TVColors.OnSurfaceVariant)
                    )
                }

                LiveTvLayoutPreview(settings = settings)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TVColors.Surface, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = TVColors.OnSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Press OK on any option to cycle styles and preview live",
                        style = TVTypography.BodySmall.copy(color = TVColors.OnSurfaceVariant),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right Pane (56%): 7 D-pad Customization Rows fitting cleanly inside 960x540dp
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier
                    .weight(0.56f)
                    .fillMaxHeight()
            ) {
                itemsIndexed(
                    items = options,
                    key = { _, item -> item.title }
                ) { index, item ->
                    WidgetOptionCardRow(
                        item = item,
                        isTizenTheme = isTizen,
                        isFireTvTheme = isFireTv,
                        focusRequester = if (index == 0) firstFocusRequester else null,
                        onFirstFocusChanged = if (index == 0) {
                            { isFirstFocused = it }
                        } else {
                            null
                        }
                    )
                }
            }
        }

        // Non-blocking Tizen-style Toast confirmation pill
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .graphicsLayer { alpha = toastAlpha }
                .background(Color(0xFF1F242D).copy(alpha = 0.94f), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = toastMessage.orEmpty(),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun LiveTvLayoutPreview(settings: HomeWidgetSettings) {
    val isTizen = settings.launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTv = settings.launcherTheme == LauncherThemeStyle.FIRE_TV
    val menuCentered = settings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        settings.menuRowPosition == MenuRowPosition.CENTER_BAND

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .testTag("widget_live_preview")
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = if (isFireTv) {
                        listOf(
                            Color(0xFF141A24),
                            Color(0xFF0C1018),
                            Color(0xFF080B10)
                        )
                    } else {
                        listOf(
                            Color(0xFF1F242D),
                            Color(0xFF12151B),
                            Color(0xFF0A0C10)
                        )
                    }
                )
            )
            .border(
                1.5.dp,
                Color.White.copy(alpha = 0.22f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (isTizen) {
                // Miniature Samsung One UI TV Left Vertical Navigation Rail
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .width(26.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF101318).copy(alpha = 0.92f))
                        .padding(vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(Color.White, CircleShape)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(Color.White.copy(alpha = 0.28f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(Color.White.copy(alpha = 0.28f), CircleShape)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(14.dp)
            ) {
                if (!isTizen) {
                    // Simulated Top Bar Command Capsule (moves left when Clock is TOP_RIGHT, centers when Clock is CENTER)
                    Box(
                        modifier = Modifier
                            .align(
                                when (settings.clockPosition) {
                                    ClockWidgetPosition.TOP_RIGHT -> Alignment.TopStart
                                    ClockWidgetPosition.CENTER -> if (isFireTv) Alignment.TopCenter else Alignment.TopEnd
                                    else -> Alignment.TopEnd
                                }
                            )
                            .width(if (isFireTv) 76.dp else 68.dp)
                            .height(14.dp)
                            .background(
                                if (isFireTv) Color(0xFF121722).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.14f),
                                CircleShape
                            )
                            .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    )
                }

                // Simulated Clock & Date Widget
                val clockAlign = when (settings.clockPosition) {
                    ClockWidgetPosition.TOP_LEFT -> Alignment.TopStart
                    ClockWidgetPosition.TOP_CENTER -> Alignment.TopCenter
                    ClockWidgetPosition.TOP_RIGHT -> Alignment.TopEnd
                    ClockWidgetPosition.CENTER -> Alignment.Center
                }
                val clockBottomOffset =
                    if (settings.clockPosition == ClockWidgetPosition.CENTER) 34.dp else 0.dp
                PreviewClockWidget(
                    clockStyle = settings.clockWidgetStyle,
                    dateStyle = settings.dateWidgetStyle,
                    modifier = Modifier
                        .align(clockAlign)
                        .padding(bottom = clockBottomOffset)
                )

                // Simulated App Menu Row
                val menuAlign = when {
                    settings.clockPosition == ClockWidgetPosition.CENTER &&
                        settings.menuRowPosition == MenuRowPosition.CENTER_BAND -> Alignment.BottomCenter
                    settings.menuRowPosition == MenuRowPosition.BOTTOM_LEFT -> Alignment.BottomStart
                    settings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                    settings.menuRowPosition == MenuRowPosition.CENTER_BAND -> Alignment.Center
                    settings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR -> Alignment.TopStart
                    else -> Alignment.BottomStart
                }
                val menuTopOffset =
                    if (settings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR) 44.dp else 0.dp

                PreviewMenuRowWidget(
                    menuRowStyle = settings.menuRowStyle,
                    centered = menuCentered,
                    modifier = Modifier
                        .align(menuAlign)
                        .padding(top = menuTopOffset)
                )
            }
        }
    }
}

@Composable
private fun PreviewClockWidget(
    clockStyle: ClockWidgetStyle,
    dateStyle: DateWidgetStyle,
    modifier: Modifier = Modifier,
) {
    val bgModifier = when (clockStyle) {
        ClockWidgetStyle.GLASS_CARD -> Modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)

        ClockWidgetStyle.COMPACT_PILL -> Modifier
            .background(Color.White.copy(alpha = 0.12f), CircleShape)
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)

        ClockWidgetStyle.MINIMAL,
        ClockWidgetStyle.BOLD_HERO,
        ClockWidgetStyle.AMBIENT_ACCENT -> Modifier
    }

    val timeFontSize = when (clockStyle) {
        ClockWidgetStyle.BOLD_HERO, ClockWidgetStyle.AMBIENT_ACCENT -> 18.sp
        ClockWidgetStyle.COMPACT_PILL -> 10.sp
        else -> 13.sp
    }
    val timeWeight = when (clockStyle) {
        ClockWidgetStyle.BOLD_HERO, ClockWidgetStyle.AMBIENT_ACCENT -> FontWeight.Bold
        ClockWidgetStyle.MINIMAL -> FontWeight.Light
        else -> FontWeight.Medium
    }

    Box(modifier = modifier.then(bgModifier)) {
        if (clockStyle == ClockWidgetStyle.COMPACT_PILL || dateStyle == DateWidgetStyle.INLINE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "04:30 PM",
                    color = Color.White,
                    fontSize = timeFontSize,
                    fontWeight = timeWeight
                )
                if (dateStyle != DateWidgetStyle.HIDDEN) {
                    Text(
                        text = "Dec 12",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 8.sp
                    )
                }
            }
        } else {
            Column {
                Text(
                    text = "04:30 PM",
                    color = Color.White,
                    fontSize = timeFontSize,
                    fontWeight = timeWeight
                )
                if (dateStyle != DateWidgetStyle.HIDDEN) {
                    val chipMod = if (dateStyle == DateWidgetStyle.GLASS_CHIP) {
                        Modifier
                            .padding(top = 2.dp)
                            .background(Color.White.copy(alpha = 0.14f), CircleShape)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    } else {
                        Modifier
                    }
                    Box(modifier = chipMod) {
                        Text(
                            text = "Saturday, Dec 12",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMenuRowWidget(
    menuRowStyle: MenuRowStyle,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val outerDockMod = if (menuRowStyle == MenuRowStyle.FLOATING_DOCK) {
        Modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    } else {
        Modifier
    }

    Row(
        modifier = modifier.then(outerDockMod),
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        } else {
            Arrangement.spacedBy(6.dp)
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val isFirst = index == 0
            val tileShape = when (menuRowStyle) {
                MenuRowStyle.GLASS_RECT -> RoundedCornerShape(3.dp)
                MenuRowStyle.ROUNDED_CARDS -> RoundedCornerShape(7.dp)
                MenuRowStyle.TIZEN_SQUIRCLE -> TizenSquircleShape
                MenuRowStyle.FIRE_TV_BANNER -> RoundedCornerShape(4.dp)
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> CircleShape
            }
            val tileW = when (menuRowStyle) {
                MenuRowStyle.GLASS_RECT, MenuRowStyle.ROUNDED_CARDS, MenuRowStyle.FIRE_TV_BANNER -> 46.dp
                MenuRowStyle.TIZEN_SQUIRCLE -> 32.dp
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> 26.dp
            }
            val tileH = when (menuRowStyle) {
                MenuRowStyle.GLASS_RECT, MenuRowStyle.ROUNDED_CARDS, MenuRowStyle.FIRE_TV_BANNER -> 30.dp
                MenuRowStyle.TIZEN_SQUIRCLE -> 32.dp
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> 26.dp
            }
            val fillAlpha = when {
                isFirst -> 0.30f
                menuRowStyle == MenuRowStyle.MINIMAL_ICONS -> 0f
                else -> 0.12f
            }
            val borderAlpha = when {
                isFirst -> 0.88f
                menuRowStyle == MenuRowStyle.MINIMAL_ICONS -> 0f
                else -> 0.24f
            }

            Column(horizontalAlignment = Alignment.Start) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(tileW)
                        .height(tileH)
                        .background(Color.White.copy(alpha = fillAlpha), tileShape)
                        .then(
                            if (borderAlpha > 0f) {
                                Modifier.border(
                                    width = if (isFirst) 1.2.dp else 0.75.dp,
                                    color = Color.White.copy(alpha = borderAlpha),
                                    shape = tileShape
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color.White.copy(alpha = 0.75f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetOptionCardRow(
    item: WidgetOptionRow,
    isTizenTheme: Boolean,
    isFireTvTheme: Boolean = false,
    focusRequester: FocusRequester?,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "WidgetOptionScale"
    )
    val borderAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "WidgetOptionBorder"
    )

    val containerColor = when {
        (isTizenTheme || isFireTvTheme) && isFocused -> Color(0xFFF8FAFC)
        isTizenTheme -> Color(0xFF1A1E26).copy(alpha = 0.88f)
        isFireTvTheme -> Color(0xFF141922).copy(alpha = 0.90f)
        isFocused -> TVColors.SurfaceVariant
        else -> TVColors.Surface.copy(alpha = 0.72f)
    }
    val primaryTextColor = if ((isTizenTheme || isFireTvTheme) && isFocused) Color(0xFF0B0E14) else TVColors.OnSurface
    val secondaryTextColor = if ((isTizenTheme || isFireTvTheme) && isFocused) Color(0xFF474E5A) else TVColors.OnSurfaceVariant
    val iconBgColor = when {
        isFireTvTheme && isFocused -> Color(0xFF0B0E14)
        isTizenTheme && isFocused -> Color(0xFF121418)
        isFocused -> TVColors.OnSurface
        else -> TVColors.SurfaceVariant
    }
    val iconTintColor = when {
        (isTizenTheme || isFireTvTheme) && isFocused -> Color.White
        isFocused -> TVColors.Background
        else -> TVColors.OnSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(57.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm { item.onClick() }
            .focusable()
            .drawWithContent {
                drawContent()
                val alpha = borderAlphaState.value
                if (alpha > 0.01f && !isTizenTheme && !isFireTvTheme) {
                    val cornerPx = 14.dp.toPx()
                    drawRoundRect(
                        color = TVColors.OnSurface.copy(alpha = alpha),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            color = iconBgColor,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = iconTintColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = item.title,
                        style = TVTypography.BodyLarge.copy(
                            color = primaryTextColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.description,
                        style = TVTypography.BodySmall.copy(
                            color = secondaryTextColor,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = if (item.isReset) Icons.Default.RestartAlt else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isFocused) primaryTextColor else secondaryTextColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
