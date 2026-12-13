package com.rofiq.launcherly.features.tv_channels.view

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.service.TvChannelsService
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsUiState
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel

@Composable
fun TvChannelsSettingsPage(
    @Suppress("UNUSED_PARAMETER") navController: NavController,
    tvChannelsVM: TvChannelsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by tvChannelsVM.uiState.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { tvChannelsVM.refreshChannels() }
    )

    // Re-scan channels when returning from Android System App Settings.
    DisposableEffect(lifecycleOwner, tvChannelsVM) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                tvChannelsVM.refreshChannels()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        tvChannelsVM.refreshChannels()
    }

    TvSettingsScreenShell(
        title = "Home Channels",
        subtitle = "Display content rows from SmartTube, YouTube, Plex & other TV apps",
        launcherTheme = widgetSettings.launcherTheme
    ) {
        TvChannelsSettingsContent(
            uiState = uiState,
            launcherTheme = widgetSettings.launcherTheme,
            onRequestPermission = {
                permissionLauncher.launch(TvChannelsService.PERMISSION_READ_TV_LISTINGS)
            },
            onOpenAppSettings = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            },
            onToggleShowOnHome = { tvChannelsVM.toggleShowChannelsOnHome() },
            onRefresh = { tvChannelsVM.refreshChannels() },
            onToggleChannelVisibility = { channelKey ->
                tvChannelsVM.toggleChannelVisibility(channelKey)
            }
        )
    }
}

@Composable
fun TvChannelsSettingsContent(
    uiState: TvChannelsUiState,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onToggleShowOnHome: () -> Unit,
    onRefresh: () -> Unit,
    onToggleChannelVisibility: (String) -> Unit,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
) {
    val primaryFocusRequester = remember { FocusRequester() }
    var isPrimaryFocused by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.hasPermission) {
        requestFocusSafely(
            focusRequester = primaryFocusRequester,
            isAlreadyFocused = { isPrimaryFocused }
        )
    }

    if (!uiState.hasPermission) {
        var showAdvancedAdb by remember { mutableStateOf(false) }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tv_channels_permission_view")
        ) {
            item(key = "permission_header_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(TVColors.Surface.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = TVColors.AccentBlue,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "TV Channels Permission Required",
                                style = TVTypography.HeaderLarge.copy(
                                    color = TVColors.OnSurface,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Text(
                            text = "Allow Launcherly to read Android TV Home Screen Channels so content rows from SmartTube, YouTube, Plex, Kodi, and Watch Next appear below your app dock.",
                            style = TVTypography.BodyRegular.copy(
                                color = TVColors.OnSurfaceVariant,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }

            item(key = "grant_permission") {
                ChannelsActionRow(
                    icon = Icons.Default.Security,
                    title = "Grant TV Channels Permission",
                    subtitle = "Prompt Android TV to allow reading TV channels & Watch Next",
                    badgeText = null,
                    badgeActive = false,
                    launcherTheme = launcherTheme,
                    focusRequester = primaryFocusRequester,
                    onFocusChanged = { isPrimaryFocused = it },
                    onClick = onRequestPermission
                )
            }

            item(key = "open_app_settings") {
                ChannelsActionRow(
                    icon = Icons.Default.Settings,
                    title = "Open App Settings",
                    subtitle = "Manage permissions manually in Android TV system settings",
                    badgeText = null,
                    badgeActive = false,
                    launcherTheme = launcherTheme,
                    onClick = onOpenAppSettings
                )
            }

            item(key = "advanced_adb_help") {
                ChannelsActionRow(
                    icon = Icons.Default.Code,
                    title = "Advanced: Grant via ADB",
                    subtitle = if (showAdvancedAdb) "Hide developer command" else "For TV devices that hide the system permission prompt",
                    badgeText = if (showAdvancedAdb) "Shown" else "Help",
                    badgeActive = false,
                    launcherTheme = launcherTheme,
                    onClick = { showAdvancedAdb = !showAdvancedAdb }
                )
            }

            if (showAdvancedAdb) {
                item(key = "adb_command_box") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .background(Color(0xFF0E131B), RoundedCornerShape(12.dp))
                            .border(1.dp, TVColors.AccentBlue.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "adb shell pm grant com.rofiq.launcherly android.permission.READ_TV_LISTINGS",
                            style = TVTypography.BodySmall.copy(
                                color = TVColors.AccentBlue,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tv_channels_list")
    ) {
        item(key = "show_on_home_toggle") {
            ChannelsActionRow(
                icon = if (uiState.settings.showChannelsOnHome) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                title = "Show Channels on Home",
                subtitle = "Scroll down below your app dock to browse content rows",
                badgeText = if (uiState.settings.showChannelsOnHome) "ON" else "OFF",
                badgeActive = uiState.settings.showChannelsOnHome,
                launcherTheme = launcherTheme,
                focusRequester = primaryFocusRequester,
                onFocusChanged = { isPrimaryFocused = it },
                onClick = onToggleShowOnHome
            )
        }

        item(key = "refresh_channels") {
            ChannelsActionRow(
                icon = Icons.Default.Refresh,
                title = "Refresh Channels",
                subtitle = if (uiState.isLoading) "Scanning installed TV apps..." else "Re-scan SmartTube & other Android TV channel providers",
                badgeText = null,
                badgeActive = false,
                launcherTheme = launcherTheme,
                onClick = onRefresh
            )
        }

        if (uiState.isLoading && uiState.allChannels.isEmpty()) {
            item(key = "loading") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(vertical = 24.dp)
                ) {
                    FocusTileProgressIndicator(color = TVColors.AccentBlue, size = 35.dp)
                }
            }
        } else if (uiState.allChannels.isEmpty()) {
            item(key = "empty_channels_info") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(TVColors.Surface.copy(alpha = 0.68f), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "No Active Channels Found Yet",
                            style = TVTypography.BodyLarge.copy(
                                color = TVColors.OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = "Open SmartTube (Settings → General → Channels / Recommendations) or other media apps like Plex/YouTube and enable their Home Screen Channels, then choose Refresh Channels above.",
                            style = TVTypography.BodyRegular.copy(
                                color = TVColors.OnSurfaceVariant,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.allChannels,
                key = { channel -> channel.channelKey }
            ) { channel ->
                val isVisible = channel.channelKey !in uiState.settings.hiddenChannelKeys
                ChannelToggleRow(
                    channel = channel,
                    isVisible = isVisible,
                    launcherTheme = launcherTheme,
                    onClick = { onToggleChannelVisibility(channel.channelKey) }
                )
            }
        }
    }
}

@Composable
private fun ChannelToggleRow(
    channel: TvChannelRow,
    isVisible: Boolean,
    launcherTheme: LauncherThemeStyle,
    onClick: () -> Unit,
) {
    val itemCountLabel = if (channel.programs.size == 1) "1 item" else "${channel.programs.size} items"
    ChannelsActionRow(
        icon = Icons.Default.LiveTv,
        title = "${channel.appName} · ${channel.displayName}",
        subtitle = itemCountLabel,
        badgeText = if (isVisible) "Visible" else "Hidden",
        badgeActive = isVisible,
        launcherTheme = launcherTheme,
        onClick = onClick
    )
}

@Composable
private fun ChannelsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String?,
    badgeActive: Boolean,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ChannelRowScale"
    )
    val borderAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ChannelRowBorder"
    )

    val isTizenTheme = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTvTheme = launcherTheme == LauncherThemeStyle.FIRE_TV
    val isZenTheme = launcherTheme == LauncherThemeStyle.ZEN_MODE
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
    val primaryColor = when {
        isZenTheme && isFocused -> TVColors.ZenSumiInk
        isOnLightSurface -> Color(0xFF0B0E14)
        else -> TVColors.OnSurface
    }
    val secondaryColor = when {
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
    val iconTint = when {
        isZenTheme && isFocused -> TVColors.ZenWarmIvory
        isOnLightSurface -> Color.White
        isFocused -> TVColors.Background
        else -> TVColors.OnSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(72.dp)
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
            .onTvConfirm(onConfirm = onClick)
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
                .padding(horizontal = 20.dp),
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
                        .size(40.dp)
                        .background(
                            color = iconBgColor,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        style = TVTypography.BodyLarge.copy(
                            color = primaryColor,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = TVTypography.BodySmall.copy(
                            color = secondaryColor,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (badgeText != null) {
                TvSettingsToggleBadge(
                    text = badgeText,
                    isActive = badgeActive,
                    isOnLightSurface = isOnLightSurface
                )
            }
        }
    }
}
