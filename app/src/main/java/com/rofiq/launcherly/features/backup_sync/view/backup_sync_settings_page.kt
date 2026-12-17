package com.rofiq.launcherly.features.backup_sync.view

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Restore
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.backup_sync.view_model.BackupSyncViewModel
import com.rofiq.launcherly.features.clock_settings.view_model.ClockSettingsViewModel
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.features.parental_controls.view_model.ParentalControlsViewModel
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsViewModel
import com.rofiq.launcherly.features.weather.view_model.WeatherViewModel

@Composable
fun BackupSyncSettingsPage(
    @Suppress("UNUSED_PARAMETER") navController: NavController,
    homeVM: HomeViewModel,
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel,
    clockSettingsVM: ClockSettingsViewModel,
    weatherVM: WeatherViewModel,
    backgroundVM: BackgroundSettingsViewModel,
    tvChannelsVM: TvChannelsViewModel,
    parentalVM: ParentalControlsViewModel,
    backupVM: BackupSyncViewModel = hiltViewModel(),
) {
    val uiState by backupVM.uiState.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    var showRestoreConfirm by remember { mutableStateOf(false) }

    val exportFocusRequester = remember { FocusRequester() }
    var isExportFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        backupVM.refreshStatus()
        requestFocusSafely(
            focusRequester = exportFocusRequester,
            isAlreadyFocused = { isExportFocused }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TvSettingsScreenShell(
            title = "Backup & Restore",
            subtitle = "Profile: ${uiState.accountLabel}",
            launcherTheme = widgetSettings.launcherTheme
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(TVColors.Surface.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                        .padding(20.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .background(TVColors.SurfaceVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = if (uiState.hasBackup) Color(0xFF4ADE80) else TVColors.OnSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.lastBackupSummary ?: "No backup saved yet",
                            style = TVTypography.BodyLarge.copy(
                                color = TVColors.OnSurface,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "File: ${uiState.backupFilePath}",
                            style = TVTypography.BodySmall.copy(
                                color = TVColors.OnSurfaceVariant,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                BackupActionRow(
                    title = "Export Backup Now",
                    description = "Save favorites, custom app order, hidden apps, weather, ambience & layout",
                    icon = Icons.Default.CloudUpload,
                    focusRequester = exportFocusRequester,
                    onFocusChanged = { isExportFocused = it },
                    onConfirm = { backupVM.exportBackup() }
                )

                BackupActionRow(
                    title = "Restore Last Backup",
                    description = if (uiState.hasBackup) {
                        "Apply saved layout, favorites, and settings from your latest backup"
                    } else {
                        "Export a backup first before restoring"
                    },
                    icon = Icons.Default.Restore,
                    enabled = uiState.hasBackup,
                    onConfirm = { showRestoreConfirm = true }
                )

                uiState.statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = TVTypography.BodyRegular.copy(
                            color = TVColors.AccentBlue,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        if (showRestoreConfirm) {
            TvConfirmDialog(
                title = "Restore backup?",
                message = "Your current theme, clock, favorites, hidden apps, weather, and ambience settings will be replaced with the saved snapshot.",
                confirmLabel = "Restore",
                cancelLabel = "Cancel",
                launcherTheme = widgetSettings.launcherTheme,
                onConfirm = {
                    showRestoreConfirm = false
                    backupVM.restoreBackup {
                        homeWidgetSettingsVM.reloadFromPrefs()
                        clockSettingsVM.reloadFromPrefs()
                        weatherVM.reloadFromPrefs()
                        backgroundVM.reloadAmbienceSettings()
                        tvChannelsVM.refreshChannels()
                        parentalVM.refreshState()
                        homeVM.refreshApps()
                    }
                },
                onDismiss = { showRestoreConfirm = false }
            )
        }
    }
}

@Composable
private fun BackupActionRow(
    title: String,
    description: String,
    icon: ImageVector,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BackupRowScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.50f
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(enabled = enabled, onConfirm = onConfirm)
            .focusable(enabled = enabled)
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) Color(0xFFF4F6FA) else TVColors.Surface.copy(alpha = 0.80f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 18.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = if (isFocused) Color(0xFF0E1117) else TVColors.SurfaceVariant,
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isFocused) Color.White else TVColors.OnSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = TVTypography.BodyLarge.copy(
                    color = if (isFocused) Color(0xFF0E1117) else TVColors.OnSurface,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = description,
                style = TVTypography.BodySmall.copy(
                    color = if (isFocused) Color(0xFF474E5A) else TVColors.OnSurfaceVariant,
                    fontSize = 12.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
