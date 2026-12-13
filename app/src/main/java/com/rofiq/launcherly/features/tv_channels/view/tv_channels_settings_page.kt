package com.rofiq.launcherly.features.tv_channels.view

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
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
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.guided_settings.view.GuidedStepLayout
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.service.TvChannelsService
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsUiState
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TvChannelsSettingsPage(
    navController: NavController,
    tvChannelsVM: TvChannelsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by tvChannelsVM.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { tvChannelsVM.refreshChannels() }
    )

    LaunchedEffect(Unit) {
        tvChannelsVM.refreshChannels()
    }

    GuidedStepLayout(
        title = "Home Channels",
        description = "Display rows from SmartTube, YouTube, Plex & other TV apps"
    ) {
        TvChannelsSettingsContent(
            uiState = uiState,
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TvChannelsSettingsContent(
    uiState: TvChannelsUiState,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onToggleShowOnHome: () -> Unit,
    onRefresh: () -> Unit,
    onToggleChannelVisibility: (String) -> Unit,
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
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .testTag("tv_channels_permission_view")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TVColors.Surface.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                    .padding(24.dp)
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
                            modifier = Modifier.size(28.dp)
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
                            lineHeight = 20.sp
                        )
                    )
                    Text(
                        text = "ADB option (no root): adb shell pm grant com.rofiq.launcherly android.permission.READ_TV_LISTINGS",
                        style = TVTypography.BodySmall.copy(
                            color = TVColors.AccentBlue,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            ChannelsActionRow(
                icon = Icons.Default.Security,
                title = "Grant TV Channels Permission",
                subtitle = "Prompt Android TV to allow reading TV channels & Watch Next",
                badgeText = null,
                badgeActive = false,
                focusRequester = primaryFocusRequester,
                onFocusChanged = { isPrimaryFocused = it },
                onClick = onRequestPermission
            )

            ChannelsActionRow(
                icon = Icons.Default.Settings,
                title = "Open App Settings",
                subtitle = "Manage permissions manually in Android TV system settings",
                badgeText = null,
                badgeActive = false,
                onClick = onOpenAppSettings
            )
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth(0.75f)
            .testTag("tv_channels_list")
    ) {
        item(key = "show_on_home_toggle") {
            ChannelsActionRow(
                icon = if (uiState.settings.showChannelsOnHome) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                title = "Show Channels on Home",
                subtitle = "Scroll down below your app dock to browse content rows",
                badgeText = if (uiState.settings.showChannelsOnHome) "ON" else "OFF",
                badgeActive = uiState.settings.showChannelsOnHome,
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
                onClick = onRefresh
            )
        }

        if (uiState.isLoading && uiState.allChannels.isEmpty()) {
            item(key = "loading") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    FocusTileProgressIndicator(color = TVColors.AccentBlue, size = 35.dp)
                }
            }
        } else if (uiState.allChannels.isEmpty()) {
            item(key = "empty_channels_info") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TVColors.Surface.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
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
    onClick: () -> Unit,
) {
    val itemCountLabel = if (channel.programs.size == 1) "1 item" else "${channel.programs.size} items"
    ChannelsActionRow(
        icon = Icons.Default.LiveTv,
        title = "${channel.appName} · ${channel.displayName}",
        subtitle = itemCountLabel,
        badgeText = if (isVisible) "Visible" else "Hidden",
        badgeActive = isVisible,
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
    focusRequester: FocusRequester? = null,
    onFocusChanged: (Boolean) -> Unit = {},
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .then(
                if (isFocused) {
                    Modifier.border(2.dp, Color.White, RoundedCornerShape(14.dp))
                } else {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) TVColors.SurfaceVariant else TVColors.Surface.copy(alpha = 0.72f)
        ),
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
                            color = if (isFocused) TVColors.OnSurface else TVColors.SurfaceVariant,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isFocused) TVColors.Background else TVColors.OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = TVTypography.BodySmall.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (badgeActive) Color(0xFF22C55E).copy(alpha = 0.22f) else TVColors.SurfaceVariant,
                            shape = CircleShape
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = TVTypography.BodySmall.copy(
                            color = if (badgeActive) Color(0xFF4ADE80) else TVColors.OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
