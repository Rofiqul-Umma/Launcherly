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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvConfirmDialog
import com.rofiq.launcherly.common.widgets.TvSettingsStepperPill
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.common.widgets.tvSettingsBackgroundColor
import com.rofiq.launcherly.features.clock_settings.model.ClockSettings
import com.rofiq.launcherly.features.clock_settings.model.ClockStyle
import com.rofiq.launcherly.features.clock_settings.model.DateStyle
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.fetch_date_time.service.normalizeTimeCase
import com.rofiq.launcherly.features.home.view.component.TizenSquircleShape
import com.rofiq.launcherly.features.home.view.component.splitTimeForFlipTiles
import com.rofiq.launcherly.features.home.view.homeAccentColor
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.home_layout.model.WeatherRenderSlot
import com.rofiq.launcherly.features.home_layout.model.resolveWeatherRenderSlot
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.view_model.WeatherViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface OptionTrailing {
    data class Stepper(val valueLabel: String) : OptionTrailing
    data class Toggle(val isOn: Boolean) : OptionTrailing
    data object Reset : OptionTrailing
}

private data class WidgetOptionRow(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val trailing: OptionTrailing,
    val enabled: Boolean = true,
    val onNext: () -> Unit,
    val onPrevious: (() -> Unit)? = null,
)

@Composable
fun HomeWidgetSettingsPage(
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
    clockSettingsVM: ClockSettingsViewModel = hiltViewModel(),
    weatherVM: WeatherViewModel = hiltViewModel(),
    @Suppress("UNUSED_PARAMETER") navController: NavController,
) {
    val settings by homeWidgetSettingsVM.settings.collectAsState()
    val clockSettings by clockSettingsVM.settings.collectAsState()
    val weatherUiState by weatherVM.uiState.collectAsState()

    HomeWidgetSettingsContent(
        settings = settings,
        clockSettings = clockSettings,
        weatherSettings = weatherUiState.settings,
        onCycleLauncherTheme = { homeWidgetSettingsVM.cycleLauncherTheme() },
        onPreviousLauncherTheme = { homeWidgetSettingsVM.previousLauncherTheme() },
        onToggleShowClockAndDate = { clockSettingsVM.toggleHideDateTime() },
        onCycleCombinedHeroStyle = { homeWidgetSettingsVM.cycleCombinedHeroStyle() },
        onPreviousCombinedHeroStyle = { homeWidgetSettingsVM.previousCombinedHeroStyle() },
        onCycleClockFormat = { clockSettingsVM.cycleClockStyle() },
        onPreviousClockFormat = { clockSettingsVM.previousClockStyle() },
        onCycleDateFormat = { clockSettingsVM.cycleDateStyle() },
        onPreviousDateFormat = { clockSettingsVM.previousDateStyle() },
        onCycleClockStyle = { homeWidgetSettingsVM.cycleClockWidgetStyle() },
        onPreviousClockStyle = { homeWidgetSettingsVM.previousClockWidgetStyle() },
        onCycleDateStyle = { homeWidgetSettingsVM.cycleDateWidgetStyle() },
        onPreviousDateStyle = { homeWidgetSettingsVM.previousDateWidgetStyle() },
        onCycleClockPosition = { homeWidgetSettingsVM.cycleClockPosition() },
        onPreviousClockPosition = { homeWidgetSettingsVM.previousClockPosition() },
        onCycleMenuRowStyle = { homeWidgetSettingsVM.cycleMenuRowStyle() },
        onPreviousMenuRowStyle = { homeWidgetSettingsVM.previousMenuRowStyle() },
        onCycleMenuRowPosition = { homeWidgetSettingsVM.cycleMenuRowPosition() },
        onPreviousMenuRowPosition = { homeWidgetSettingsVM.previousMenuRowPosition() },
        onToggleWeatherEnabled = { weatherVM.setEnabled(!weatherUiState.settings.enabled) },
        onCycleWeatherStyle = { weatherVM.cycleWidgetStyle(1) },
        onPreviousWeatherStyle = { weatherVM.cycleWidgetStyle(-1) },
        onCycleWeatherPosition = { weatherVM.cycleWidgetPosition(1) },
        onPreviousWeatherPosition = { weatherVM.cycleWidgetPosition(-1) },
        onCycleWeatherCity = { weatherVM.cycleCity(1) },
        onPreviousWeatherCity = { weatherVM.cycleCity(-1) },
        onToggleWeatherUnit = { weatherVM.toggleUnit() },
        onResetDefaults = {
            homeWidgetSettingsVM.resetDefaults()
            weatherVM.resetLayoutDefaults()
        }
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
    onPreviousLauncherTheme: () -> Unit = onCycleLauncherTheme,
    clockSettings: ClockSettings = ClockSettings(ClockStyle.TWELVE_HOUR, DateStyle.FULL, false),
    onToggleShowClockAndDate: () -> Unit = {},
    onCycleCombinedHeroStyle: () -> Unit = {},
    onPreviousCombinedHeroStyle: () -> Unit = onCycleCombinedHeroStyle,
    onCycleClockFormat: () -> Unit = {},
    onPreviousClockFormat: () -> Unit = onCycleClockFormat,
    onCycleDateFormat: () -> Unit = {},
    onPreviousDateFormat: () -> Unit = onCycleDateFormat,
    onPreviousClockStyle: () -> Unit = onCycleClockStyle,
    onPreviousDateStyle: () -> Unit = onCycleDateStyle,
    onPreviousClockPosition: () -> Unit = onCycleClockPosition,
    onPreviousMenuRowStyle: () -> Unit = onCycleMenuRowStyle,
    onPreviousMenuRowPosition: () -> Unit = onCycleMenuRowPosition,
    weatherSettings: WeatherSettings = WeatherSettings(),
    onToggleWeatherEnabled: () -> Unit = {},
    onCycleWeatherStyle: () -> Unit = {},
    onPreviousWeatherStyle: () -> Unit = onCycleWeatherStyle,
    onCycleWeatherPosition: () -> Unit = {},
    onPreviousWeatherPosition: () -> Unit = onCycleWeatherPosition,
    onCycleWeatherCity: () -> Unit = {},
    onPreviousWeatherCity: () -> Unit = onCycleWeatherCity,
    onToggleWeatherUnit: () -> Unit = {},
) {
    val isTizen = settings.launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTv = settings.launcherTheme == LauncherThemeStyle.FIRE_TV
    val isZen = settings.launcherTheme == LauncherThemeStyle.ZEN_MODE
    val clockVisible = !clockSettings.hideDateTime
    val isSeparateWidgets = settings.combinedHeroStyle == CombinedHeroStyle.SEPARATE
    var showResetConfirm by remember { mutableStateOf(false) }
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
            trailing = OptionTrailing.Stepper(settings.launcherTheme.label),
            onNext = onCycleLauncherTheme,
            onPrevious = onPreviousLauncherTheme
        ),
        WidgetOptionRow(
            title = "Show Clock & Date",
            description = if (clockVisible) "Clock and date visible on Home" else "Clock and date hidden on Home",
            icon = if (clockVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
            trailing = OptionTrailing.Toggle(clockVisible),
            onNext = onToggleShowClockAndDate
        ),
        WidgetOptionRow(
            title = "Hero Widget Layout",
            description = if (clockVisible) {
                "${settings.combinedHeroStyle.label} · ${settings.combinedHeroStyle.subtitle}"
            } else {
                "Turn on Show Clock & Date to edit"
            },
            icon = Icons.Default.Dashboard,
            trailing = OptionTrailing.Stepper(settings.combinedHeroStyle.label),
            enabled = clockVisible,
            onNext = onCycleCombinedHeroStyle,
            onPrevious = onPreviousCombinedHeroStyle
        ),
        WidgetOptionRow(
            title = "Clock Format",
            description = if (clockVisible) {
                "${clockSettings.clockStyle.label} · ${formatPatternSample(clockSettings.clockStyle.pattern)}"
            } else {
                "Turn on Show Clock & Date to edit"
            },
            icon = Icons.Default.Timer,
            trailing = OptionTrailing.Stepper(clockSettings.clockStyle.label),
            enabled = clockVisible,
            onNext = onCycleClockFormat,
            onPrevious = onPreviousClockFormat
        ),
        WidgetOptionRow(
            title = "Date Format",
            description = if (clockVisible) {
                "${clockSettings.dateStyle.label} · ${formatPatternSample(clockSettings.dateStyle.pattern)}"
            } else {
                "Turn on Show Clock & Date to edit"
            },
            icon = Icons.AutoMirrored.Filled.EventNote,
            trailing = OptionTrailing.Stepper(clockSettings.dateStyle.label),
            enabled = clockVisible,
            onNext = onCycleDateFormat,
            onPrevious = onPreviousDateFormat
        ),
        WidgetOptionRow(
            title = "Clock Style",
            description = when {
                !clockVisible -> "Turn on Show Clock & Date to edit"
                !isSeparateWidgets -> "Managed by ${settings.combinedHeroStyle.label}"
                else -> "${settings.clockWidgetStyle.label} · ${settings.clockWidgetStyle.subtitle}"
            },
            icon = Icons.Default.Schedule,
            trailing = OptionTrailing.Stepper(settings.clockWidgetStyle.label),
            enabled = clockVisible && isSeparateWidgets,
            onNext = onCycleClockStyle,
            onPrevious = onPreviousClockStyle
        ),
        WidgetOptionRow(
            title = "Date Style",
            description = when {
                !clockVisible -> "Turn on Show Clock & Date to edit"
                !isSeparateWidgets -> "Managed by ${settings.combinedHeroStyle.label}"
                else -> "${settings.dateWidgetStyle.label} · ${settings.dateWidgetStyle.subtitle}"
            },
            icon = Icons.Default.CalendarMonth,
            trailing = OptionTrailing.Stepper(settings.dateWidgetStyle.label),
            enabled = clockVisible && isSeparateWidgets,
            onNext = onCycleDateStyle,
            onPrevious = onPreviousDateStyle
        ),
        WidgetOptionRow(
            title = "Clock & Date Position",
            description = if (clockVisible) settings.clockPosition.label else "Turn on Show Clock & Date to edit",
            icon = Icons.Default.OpenWith,
            trailing = OptionTrailing.Stepper(settings.clockPosition.label),
            enabled = clockVisible,
            onNext = onCycleClockPosition,
            onPrevious = onPreviousClockPosition
        ),
        WidgetOptionRow(
            title = "App Row Style",
            description = "${settings.menuRowStyle.label} · ${settings.menuRowStyle.subtitle}",
            icon = Icons.Default.GridView,
            trailing = OptionTrailing.Stepper(settings.menuRowStyle.label),
            onNext = onCycleMenuRowStyle,
            onPrevious = onPreviousMenuRowStyle
        ),
        WidgetOptionRow(
            title = "App Row Position",
            description = settings.menuRowPosition.label,
            icon = Icons.Default.Tune,
            trailing = OptionTrailing.Stepper(settings.menuRowPosition.label),
            onNext = onCycleMenuRowPosition,
            onPrevious = onPreviousMenuRowPosition
        ),
        WidgetOptionRow(
            title = "Show Weather",
            description = if (weatherSettings.enabled) {
                "Weather widget visible on Home"
            } else {
                "Weather widget hidden on Home"
            },
            icon = Icons.Default.WbSunny,
            trailing = OptionTrailing.Toggle(weatherSettings.enabled),
            onNext = onToggleWeatherEnabled
        ),
        WidgetOptionRow(
            title = "Weather Style",
            description = when {
                !weatherSettings.enabled -> "Turn on Show Weather to edit"
                !isSeparateWidgets -> "Embedded inside ${settings.combinedHeroStyle.label}"
                else -> "${weatherSettings.widgetStyle.label} · ${weatherSettings.widgetStyle.subtitle}"
            },
            icon = Icons.Default.AutoAwesome,
            trailing = OptionTrailing.Stepper(weatherSettings.widgetStyle.label),
            enabled = weatherSettings.enabled && isSeparateWidgets,
            onNext = onCycleWeatherStyle,
            onPrevious = onPreviousWeatherStyle
        ),
        WidgetOptionRow(
            title = "Weather Position",
            description = when {
                !weatherSettings.enabled -> "Turn on Show Weather to edit"
                !isSeparateWidgets -> "Embedded inside ${settings.combinedHeroStyle.label}"
                else -> weatherSettings.widgetPosition.label
            },
            icon = Icons.Default.OpenWith,
            trailing = OptionTrailing.Stepper(weatherSettings.widgetPosition.label),
            enabled = weatherSettings.enabled && isSeparateWidgets,
            onNext = onCycleWeatherPosition,
            onPrevious = onPreviousWeatherPosition
        ),
        WidgetOptionRow(
            title = "Weather City",
            description = if (weatherSettings.enabled) weatherSettings.cityName else "Turn on Show Weather to edit",
            icon = Icons.Default.LocationOn,
            trailing = OptionTrailing.Stepper(weatherSettings.cityName),
            enabled = weatherSettings.enabled,
            onNext = onCycleWeatherCity,
            onPrevious = onPreviousWeatherCity
        ),
        WidgetOptionRow(
            title = "Temperature Unit",
            description = if (weatherSettings.useFahrenheit) "Fahrenheit (°F)" else "Celsius (°C)",
            icon = Icons.Default.Thermostat,
            trailing = OptionTrailing.Stepper(if (weatherSettings.useFahrenheit) "°F" else "°C"),
            enabled = weatherSettings.enabled,
            onNext = onToggleWeatherUnit,
            onPrevious = onToggleWeatherUnit
        ),
        WidgetOptionRow(
            title = "Reset Layout",
            description = "Restore default Glassmorphism & positions",
            icon = Icons.Default.RestartAlt,
            trailing = OptionTrailing.Reset,
            onNext = { showResetConfirm = true }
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
        label = "LayoutToastAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tvSettingsBackgroundColor(settings.launcherTheme))
            .padding(horizontal = 48.dp, vertical = 28.dp)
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
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose Glassmorphism, Tizen TV OS, Fire TV, or Zen Mode styles & positions",
                        style = TVTypography.BodyRegular.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 14.sp
                        )
                    )
                }

                LiveTvLayoutPreview(
                    settings = settings,
                    clockSettings = clockSettings,
                    weatherSettings = weatherSettings
                )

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
                        text = "Use Left/Right or OK on any option to preview live",
                        style = TVTypography.BodySmall.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right Pane (56%): Consolidated D-pad Customization Rows
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
                        isZenTheme = isZen,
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

        // Confirmation pill shown after destructive layout reset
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

        if (showResetConfirm) {
            TvConfirmDialog(
                title = "Reset layout?",
                message = "Restore the default Glassmorphism theme, clock, date, and app dock positions.",
                confirmLabel = "Reset",
                cancelLabel = "Cancel",
                isDestructive = true,
                launcherTheme = settings.launcherTheme,
                onConfirm = {
                    showResetConfirm = false
                    onResetDefaults()
                    toastMessage = "Layout restored to default"
                },
                onDismiss = { showResetConfirm = false }
            )
        }
    }
}

@Composable
private fun LiveTvLayoutPreview(
    settings: HomeWidgetSettings,
    clockSettings: ClockSettings,
    weatherSettings: WeatherSettings,
) {
    val isTizen = settings.launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTv = settings.launcherTheme == LauncherThemeStyle.FIRE_TV
    val isZen = settings.launcherTheme == LauncherThemeStyle.ZEN_MODE
    val menuCentered = settings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER ||
        settings.menuRowPosition == MenuRowPosition.CENTER_BAND
    val weatherSlot = resolveWeatherRenderSlot(
        launcherTheme = settings.launcherTheme,
        clockPosition = settings.clockPosition,
        clockVisible = !clockSettings.hideDateTime,
        menuRowPosition = settings.menuRowPosition,
        weatherPosition = weatherSettings.widgetPosition,
        weatherEnabled = weatherSettings.enabled,
        combinedHeroStyle = settings.combinedHeroStyle
    )

    val sampleTime = remember(clockSettings.clockStyle) {
        formatPatternSample(clockSettings.clockStyle.pattern)
    }
    val sampleDate = remember(clockSettings.dateStyle) {
        formatPatternSample(clockSettings.dateStyle.pattern)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .testTag("widget_live_preview")
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = when {
                        isFireTv -> listOf(
                            Color(0xFF141A24),
                            Color(0xFF0C1018),
                            Color(0xFF080B10)
                        )
                        isZen -> listOf(
                            Color(0xFF1E1C18),
                            Color(0xFF151310),
                            TVColors.ZenWarmUmber
                        )
                        else -> listOf(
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .width(26.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF101318).copy(alpha = 0.92f))
                        .padding(vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(Color.White, CircleShape)
                        )
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(Color.White.copy(alpha = 0.28f), CircleShape)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(2) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(Color.White.copy(alpha = 0.28f), CircleShape)
                            )
                        }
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
                    val barAlign = when (settings.clockPosition) {
                        ClockWidgetPosition.TOP_RIGHT -> Alignment.TopStart
                        ClockWidgetPosition.CENTER -> if (isFireTv) Alignment.TopCenter else Alignment.TopEnd
                        else -> Alignment.TopEnd
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(barAlign)
                            .then(
                                if (isZen) {
                                    Modifier.padding(vertical = 2.dp)
                                } else {
                                    Modifier
                                        .background(
                                            if (isFireTv) Color(0xFF121722).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.14f),
                                            CircleShape
                                        )
                                        .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 3.dp)
                                }
                            )
                    ) {
                        repeat(6) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == 0) 7.dp else 5.5.dp)
                                    .background(
                                        color = if (idx == 0) {
                                            Color.White.copy(alpha = 0.90f)
                                        } else if (isZen) {
                                            TVColors.ZenWarmIvory.copy(alpha = 0.42f)
                                        } else {
                                            Color.White.copy(alpha = 0.36f)
                                        },
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                // Match actual Home layout rules for clock + menu row positioning
                val clockAtBottomForTopMenu =
                    settings.clockPosition == ClockWidgetPosition.CENTER &&
                        settings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR

                if (!clockSettings.hideDateTime || weatherSlot == WeatherRenderSlot.INLINE_WITH_CLOCK) {
                    val clockAlign = when {
                        clockAtBottomForTopMenu -> Alignment.BottomCenter
                        settings.clockPosition == ClockWidgetPosition.TOP_LEFT -> Alignment.TopStart
                        settings.clockPosition == ClockWidgetPosition.TOP_CENTER -> Alignment.TopCenter
                        settings.clockPosition == ClockWidgetPosition.TOP_RIGHT -> Alignment.TopEnd
                        else -> Alignment.Center
                    }
                    val clockHAlign = when (settings.clockPosition) {
                        ClockWidgetPosition.TOP_LEFT -> Alignment.Start
                        ClockWidgetPosition.TOP_RIGHT -> Alignment.End
                        else -> Alignment.CenterHorizontally
                    }
                    val clockBottomOffset = when {
                        clockAtBottomForTopMenu -> 8.dp
                        settings.clockPosition == ClockWidgetPosition.CENTER -> 36.dp
                        else -> 0.dp
                    }
                    Column(
                        horizontalAlignment = clockHAlign,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .align(clockAlign)
                            .padding(bottom = clockBottomOffset)
                    ) {
                        if (!clockSettings.hideDateTime) {
                            if (settings.combinedHeroStyle != CombinedHeroStyle.SEPARATE) {
                                PreviewCombinedHeroWidget(
                                    style = settings.combinedHeroStyle,
                                    timeSample = sampleTime,
                                    dateSample = sampleDate,
                                    dateStyle = settings.dateWidgetStyle,
                                    weatherSettings = weatherSettings,
                                    accentColor = settings.launcherTheme.homeAccentColor,
                                    horizontalAlignment = clockHAlign
                                )
                            } else {
                                PreviewClockWidget(
                                    timeSample = sampleTime,
                                    dateSample = sampleDate,
                                    clockStyle = settings.clockWidgetStyle,
                                    dateStyle = settings.dateWidgetStyle,
                                    accentColor = settings.launcherTheme.homeAccentColor
                                )
                            }
                        }
                        if (weatherSlot == WeatherRenderSlot.INLINE_WITH_CLOCK) {
                            PreviewWeatherWidget(
                                weatherSettings = weatherSettings,
                                accentColor = settings.launcherTheme.homeAccentColor
                            )
                        }
                    }
                }

                if (weatherSlot != WeatherRenderSlot.NONE && weatherSlot != WeatherRenderSlot.INLINE_WITH_CLOCK) {
                    val wAlign = when (weatherSlot) {
                        WeatherRenderSlot.HEADER_START,
                        WeatherRenderSlot.HEADER_START_BELOW_BAR -> Alignment.TopStart
                        WeatherRenderSlot.HEADER_CENTER,
                        WeatherRenderSlot.HEADER_CENTER_BELOW_BAR -> Alignment.TopCenter
                        WeatherRenderSlot.HEADER_END,
                        WeatherRenderSlot.HEADER_END_BELOW_BAR -> Alignment.TopEnd
                        WeatherRenderSlot.BODY_BOTTOM_END,
                        WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK -> Alignment.BottomEnd
                        else -> Alignment.TopStart
                    }
                    val wTopOffset = when (weatherSlot) {
                        WeatherRenderSlot.HEADER_START_BELOW_BAR,
                        WeatherRenderSlot.HEADER_CENTER_BELOW_BAR,
                        WeatherRenderSlot.HEADER_END_BELOW_BAR -> 18.dp
                        else -> 0.dp
                    }
                    val wBottomOffset = if (weatherSlot == WeatherRenderSlot.BODY_BOTTOM_END_ABOVE_DOCK) {
                        40.dp
                    } else {
                        0.dp
                    }
                    PreviewWeatherWidget(
                        weatherSettings = weatherSettings,
                        accentColor = settings.launcherTheme.homeAccentColor,
                        modifier = Modifier
                            .align(wAlign)
                            .padding(top = wTopOffset, bottom = wBottomOffset)
                    )
                }

                val menuAlign = when {
                    settings.clockPosition == ClockWidgetPosition.CENTER &&
                        settings.menuRowPosition == MenuRowPosition.CENTER_BAND -> Alignment.BottomCenter
                    settings.menuRowPosition == MenuRowPosition.BOTTOM_LEFT -> Alignment.BottomStart
                    settings.menuRowPosition == MenuRowPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                    settings.menuRowPosition == MenuRowPosition.CENTER_BAND -> Alignment.Center
                    settings.menuRowPosition == MenuRowPosition.TOP_BELOW_BAR -> Alignment.TopStart
                    else -> Alignment.BottomStart
                }
                val menuTopOffset = when {
                    settings.menuRowPosition != MenuRowPosition.TOP_BELOW_BAR -> 0.dp
                    settings.clockPosition == ClockWidgetPosition.CENTER && isTizen -> 8.dp
                    settings.clockPosition == ClockWidgetPosition.CENTER -> 24.dp
                    else -> 44.dp
                }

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
private fun PreviewCombinedHeroWidget(
    style: CombinedHeroStyle,
    timeSample: String,
    dateSample: String,
    dateStyle: DateWidgetStyle,
    weatherSettings: WeatherSettings,
    accentColor: Color,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val tempText = if (weatherSettings.useFahrenheit) "82°F" else "28°C"
    val showDate = dateStyle != DateWidgetStyle.HIDDEN
    val showWeather = weatherSettings.enabled

    when (style) {
        CombinedHeroStyle.SEPARATE -> Unit

        CombinedHeroStyle.UNIFIED_GLASS_HUB -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    .border(0.75.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Column {
                    Text(timeSample, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    if (showDate) Text(dateSample, color = Color.White.copy(alpha = 0.68f), fontSize = 6.5.sp, maxLines = 1)
                }
                if (showWeather) {
                    Box(Modifier.width(0.75.dp).height(18.dp).background(Color.White.copy(alpha = 0.22f)))
                    Column {
                        Text(tempText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("Clear · ${weatherSettings.cityName}", color = Color.White.copy(alpha = 0.68f), fontSize = 6.sp, maxLines = 1)
                    }
                }
            }
        }

        CombinedHeroStyle.EDITORIAL_HORIZON -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = modifier
            ) {
                Text(timeSample, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Thin, maxLines = 1)
                if (showDate || showWeather) {
                    Box(Modifier.width(1.5.dp).height(16.dp).background(accentColor, CircleShape))
                    Column {
                        if (showDate) Text(dateSample, color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        if (showWeather) Text("$tempText · Clear", color = Color.White.copy(alpha = 0.72f), fontSize = 6.5.sp, maxLines = 1)
                    }
                }
            }
        }

        CombinedHeroStyle.BENTO_DUO -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = modifier
            ) {
                Column(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(7.dp))
                        .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Text(timeSample, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    if (showDate) Text(dateSample, color = Color.White.copy(alpha = 0.68f), fontSize = 6.sp, maxLines = 1)
                }
                if (showWeather) {
                    Column(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(7.dp))
                            .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(tempText, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("Clear · Feels 30°", color = Color.White.copy(alpha = 0.68f), fontSize = 6.sp, maxLines = 1)
                    }
                }
            }
        }

        CombinedHeroStyle.CAPSULE_RIBBON -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = modifier
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    .border(0.75.dp, Color.White.copy(alpha = 0.26f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(timeSample, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                if (showDate) {
                    Text("|", color = Color.White.copy(alpha = 0.28f), fontSize = 7.5.sp)
                    Text(dateSample, color = Color.White.copy(alpha = 0.72f), fontSize = 7.sp, maxLines = 1)
                }
                if (showWeather) {
                    Text("|", color = Color.White.copy(alpha = 0.28f), fontSize = 7.5.sp)
                    Text("$tempText · Clear", color = Color.White, fontSize = 7.sp, maxLines = 1)
                }
            }
        }

        CombinedHeroStyle.ZEN_MONOLITH -> {
            Column(
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = modifier
            ) {
                Text(timeSample, color = TVColors.ZenWarmIvory, fontSize = 15.sp, fontWeight = FontWeight.ExtraLight, maxLines = 1)
                Box(Modifier.width(12.dp).height(1.dp).background(TVColors.ZenSoftSage, CircleShape))
                if (showDate) Text(dateSample, color = TVColors.ZenMutedText, fontSize = 6.5.sp, maxLines = 1)
                if (showWeather) {
                    Box(
                        modifier = Modifier
                            .background(TVColors.ZenWarmStone.copy(alpha = 0.78f), CircleShape)
                            .border(0.6.dp, TVColors.ZenWarmIvory.copy(alpha = 0.18f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("$tempText · Clear · ${weatherSettings.cityName}", color = TVColors.ZenWarmIvory, fontSize = 6.sp, maxLines = 1)
                    }
                }
            }
        }

        CombinedHeroStyle.FORECAST_PANORAMA -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = modifier
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    .border(0.75.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(timeSample, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        if (showDate) Text(dateSample, color = Color.White.copy(alpha = 0.68f), fontSize = 6.sp, maxLines = 1)
                    }
                    if (showWeather) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(tempText, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text("Clear · ${weatherSettings.cityName}", color = Color.White.copy(alpha = 0.68f), fontSize = 5.5.sp, maxLines = 1)
                        }
                    }
                }
                if (showWeather) {
                    Box(Modifier.width(108.dp).height(0.75.dp).background(Color.White.copy(alpha = 0.14f)))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("15:00 29°", color = Color.White.copy(alpha = 0.80f), fontSize = 5.5.sp)
                        Text("18:00 26°", color = Color.White.copy(alpha = 0.80f), fontSize = 5.5.sp)
                        Text("Humidity 68%", color = accentColor, fontSize = 5.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewWeatherWidget(
    weatherSettings: WeatherSettings,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val tempText = if (weatherSettings.useFahrenheit) "82°F" else "28°C"
    val surfaceMod = when (weatherSettings.widgetStyle) {
        WeatherWidgetStyle.MINIMAL_TEXT -> Modifier
        WeatherWidgetStyle.GLASS_CARD, WeatherWidgetStyle.HOURLY_FORECAST -> Modifier
            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
        WeatherWidgetStyle.DETAILED_BAR -> Modifier
            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.5.dp)
        WeatherWidgetStyle.COMPACT_PILL,
        WeatherWidgetStyle.TEMP_ONLY -> Modifier
            .background(Color.White.copy(alpha = 0.14f), CircleShape)
            .border(0.75.dp, Color.White.copy(alpha = 0.26f), CircleShape)
            .padding(horizontal = 5.dp, vertical = 2.dp)
    }

    if (weatherSettings.widgetStyle == WeatherWidgetStyle.HOURLY_FORECAST) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = modifier.then(surfaceMod)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.95f),
                    modifier = Modifier.size(8.dp)
                )
                Text(
                    text = "$tempText · Clear",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("15:00 29°", color = Color.White.copy(alpha = 0.72f), fontSize = 5.5.sp)
                Text("18:00 26°", color = Color.White.copy(alpha = 0.72f), fontSize = 5.5.sp)
                Text("21:00 25°", color = Color.White.copy(alpha = 0.72f), fontSize = 5.5.sp)
            }
        }
        return
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.then(surfaceMod)
    ) {
        Icon(
            imageVector = Icons.Default.WbSunny,
            contentDescription = null,
            tint = accentColor.copy(alpha = 0.95f),
            modifier = Modifier.size(if (weatherSettings.widgetStyle == WeatherWidgetStyle.GLASS_CARD) 10.dp else 8.dp)
        )
        when (weatherSettings.widgetStyle) {
            WeatherWidgetStyle.TEMP_ONLY -> {
                Text(
                    text = tempText,
                    color = Color.White,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            WeatherWidgetStyle.GLASS_CARD -> {
                Text(
                    text = tempText,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Column {
                    Text(
                        text = "Clear",
                        color = Color.White,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        text = weatherSettings.cityName,
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 5.5.sp,
                        maxLines = 1
                    )
                }
            }
            WeatherWidgetStyle.DETAILED_BAR -> {
                Text(
                    text = "$tempText | Clear · H 31° L 24°",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            WeatherWidgetStyle.MINIMAL_TEXT,
            WeatherWidgetStyle.COMPACT_PILL,
            WeatherWidgetStyle.HOURLY_FORECAST -> {
                Text(
                    text = "$tempText · Clear",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PreviewClockWidget(
    timeSample: String,
    dateSample: String,
    clockStyle: ClockWidgetStyle,
    dateStyle: DateWidgetStyle,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (clockStyle == ClockWidgetStyle.SPLIT_FLIP_TILES) {
        val (hr, mn, mer) = remember(timeSample) { splitTimeForFlipTiles(timeSample) }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 16.dp, height = 18.dp)
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
                ) {
                    Text(hr, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(":", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 16.dp, height = 18.dp)
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
                ) {
                    Text(mn, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (dateStyle != DateWidgetStyle.HIDDEN) {
                Text(
                    text = if (mer.isNotEmpty()) "$dateSample · $mer" else dateSample,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 7.sp,
                    maxLines = 1
                )
            }
        }
        return
    }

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
        ClockWidgetStyle.AMBIENT_ACCENT,
        ClockWidgetStyle.ZEN_SERENE,
        ClockWidgetStyle.INLINE_HORIZON,
        ClockWidgetStyle.SPLIT_FLIP_TILES -> Modifier
    }

    val timeFontSize = when (clockStyle) {
        ClockWidgetStyle.BOLD_HERO, ClockWidgetStyle.AMBIENT_ACCENT, ClockWidgetStyle.ZEN_SERENE -> 18.sp
        ClockWidgetStyle.COMPACT_PILL -> 10.sp
        else -> 13.sp
    }
    val timeWeight = when (clockStyle) {
        ClockWidgetStyle.BOLD_HERO, ClockWidgetStyle.AMBIENT_ACCENT -> FontWeight.Bold
        ClockWidgetStyle.MINIMAL, ClockWidgetStyle.ZEN_SERENE -> FontWeight.Light
        else -> FontWeight.Medium
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.then(bgModifier)
    ) {
        if (clockStyle == ClockWidgetStyle.AMBIENT_ACCENT) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(22.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.95f),
                                accentColor.copy(alpha = 0.30f)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        if (clockStyle == ClockWidgetStyle.COMPACT_PILL ||
            clockStyle == ClockWidgetStyle.INLINE_HORIZON ||
            dateStyle == DateWidgetStyle.INLINE
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = timeSample,
                    color = if (clockStyle == ClockWidgetStyle.ZEN_SERENE) TVColors.ZenWarmIvory else Color.White,
                    fontSize = timeFontSize,
                    fontWeight = timeWeight,
                    maxLines = 1
                )
                if (clockStyle == ClockWidgetStyle.ZEN_SERENE) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .width(1.dp)
                            .height(12.dp)
                            .background(TVColors.ZenSoftSage, CircleShape)
                    )
                }
                if (dateStyle != DateWidgetStyle.HIDDEN) {
                    Text(
                        text = dateSample,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Column {
                Text(
                    text = timeSample,
                    color = if (clockStyle == ClockWidgetStyle.ZEN_SERENE) TVColors.ZenWarmIvory else Color.White,
                    fontSize = timeFontSize,
                    fontWeight = timeWeight,
                    maxLines = 1
                )
                if (clockStyle == ClockWidgetStyle.ZEN_SERENE) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .width(12.dp)
                            .height(1.dp)
                            .background(TVColors.ZenSoftSage, CircleShape)
                    )
                }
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
                            text = dateSample,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                MenuRowStyle.ZEN_STONE -> RoundedCornerShape(7.dp)
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> CircleShape
            }
            val tileW = when (menuRowStyle) {
                MenuRowStyle.GLASS_RECT, MenuRowStyle.ROUNDED_CARDS, MenuRowStyle.FIRE_TV_BANNER -> 46.dp
                MenuRowStyle.TIZEN_SQUIRCLE -> 32.dp
                MenuRowStyle.ZEN_STONE -> 28.dp
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> 26.dp
            }
            val tileH = when (menuRowStyle) {
                MenuRowStyle.GLASS_RECT, MenuRowStyle.ROUNDED_CARDS, MenuRowStyle.FIRE_TV_BANNER -> 30.dp
                MenuRowStyle.TIZEN_SQUIRCLE -> 32.dp
                MenuRowStyle.ZEN_STONE -> 28.dp
                MenuRowStyle.FLOATING_DOCK, MenuRowStyle.MINIMAL_ICONS -> 26.dp
            }
            val fillColor = when {
                menuRowStyle == MenuRowStyle.ZEN_STONE && isFirst -> Color(0xFF28241F)
                menuRowStyle == MenuRowStyle.ZEN_STONE -> TVColors.ZenWarmStone
                isFirst -> Color.White.copy(alpha = 0.30f)
                menuRowStyle == MenuRowStyle.MINIMAL_ICONS -> Color.Transparent
                else -> Color.White.copy(alpha = 0.12f)
            }
            val borderColor = when {
                menuRowStyle == MenuRowStyle.ZEN_STONE && isFirst -> TVColors.ZenWarmIvory
                menuRowStyle == MenuRowStyle.ZEN_STONE -> TVColors.ZenWarmIvory.copy(alpha = 0.18f)
                isFirst -> Color.White.copy(alpha = 0.88f)
                menuRowStyle == MenuRowStyle.MINIMAL_ICONS -> Color.Transparent
                else -> Color.White.copy(alpha = 0.24f)
            }

            Column(horizontalAlignment = Alignment.Start) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(tileW)
                        .height(tileH)
                        .background(fillColor, tileShape)
                        .then(
                            if (borderColor.alpha > 0f) {
                                Modifier.border(
                                    width = if (isFirst) 1.2.dp else 0.75.dp,
                                    color = borderColor,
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
    isZenTheme: Boolean = false,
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

    val isOnLightSurface = (isTizenTheme || isFireTvTheme || isZenTheme) && isFocused
    val containerColor = when {
        isZenTheme && isFocused -> TVColors.ZenWarmIvory
        isOnLightSurface -> Color(0xFFF8FAFC)
        isZenTheme -> TVColors.ZenWarmStone.copy(alpha = 0.90f)
        isTizenTheme -> Color(0xFF1A1E26).copy(alpha = 0.88f)
        isFireTvTheme -> Color(0xFF141922).copy(alpha = 0.90f)
        isFocused -> TVColors.SurfaceVariant
        else -> TVColors.Surface.copy(alpha = 0.72f)
    }
    val primaryTextColor = when {
        isZenTheme && isFocused -> TVColors.ZenSumiInk
        isOnLightSurface -> Color(0xFF0B0E14)
        else -> TVColors.OnSurface
    }
    val secondaryTextColor = when {
        isZenTheme && isFocused -> Color(0xFF4A453E)
        isOnLightSurface -> Color(0xFF474E5A)
        else -> TVColors.OnSurfaceVariant
    }
    val iconBgColor = when {
        isZenTheme && isFocused -> TVColors.ZenSumiInk
        isFireTvTheme && isFocused -> Color(0xFF0B0E14)
        isTizenTheme && isFocused -> Color(0xFF121418)
        isFocused -> TVColors.OnSurface
        else -> TVColors.SurfaceVariant
    }
    val iconTintColor = when {
        isZenTheme && isFocused -> TVColors.ZenWarmIvory
        isOnLightSurface -> Color.White
        isFocused -> TVColors.Background
        else -> TVColors.OnSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
                alpha = if (item.enabled) 1f else 0.52f
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(enabled = item.enabled, onConfirm = item.onNext)
            .onKeyEvent { event ->
                if (!item.enabled || item.onPrevious == null || event.type != KeyEventType.KeyDown) {
                    return@onKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        item.onPrevious.invoke()
                        true
                    }
                    Key.DirectionRight -> {
                        item.onNext()
                        true
                    }
                    else -> false
                }
            }
            .focusable()
            .drawWithContent {
                drawContent()
                val alpha = borderAlphaState.value
                if (alpha > 0.01f && !isTizenTheme && !isFireTvTheme && !isZenTheme) {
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
                        .size(36.dp)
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
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            when (val trailing = item.trailing) {
                is OptionTrailing.Stepper -> {
                    TvSettingsStepperPill(
                        valueLabel = trailing.valueLabel,
                        isFocused = isFocused,
                        isOnLightSurface = isOnLightSurface,
                        enabled = item.enabled
                    )
                }

                is OptionTrailing.Toggle -> {
                    TvSettingsToggleBadge(
                        text = if (trailing.isOn) "On" else "Off",
                        isActive = trailing.isOn,
                        isOnLightSurface = isOnLightSurface
                    )
                }

                OptionTrailing.Reset -> {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = if (isFocused) primaryTextColor else secondaryTextColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatPatternSample(pattern: String): String =
    normalizeTimeCase(
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(1797150600000L))
    )
