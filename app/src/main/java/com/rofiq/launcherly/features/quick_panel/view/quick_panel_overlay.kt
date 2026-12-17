package com.rofiq.launcherly.features.quick_panel.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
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
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.background_settings.model.NightDimmingMode
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.resolveBottomOverlayStartPaddingDp
import com.rofiq.launcherly.features.quick_panel.service.StorageInfo
import java.util.Locale

private data class QuickActionItem(
    val id: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val onTrigger: () -> Unit,
)

/**
 * Floating bottom Quick Controls dock for Bluetooth, Display & Sound, Storage, Screensaver,
 * Kids Mode, Night Dimming, and Now Playing listener access.
 */
@Composable
fun QuickPanelOverlay(
    storageInfo: StorageInfo,
    kidsModeEnabled: Boolean,
    nightDimmingMode: NightDimmingMode,
    hasMediaAccess: Boolean,
    launcherTheme: LauncherThemeStyle,
    onOpenBluetooth: () -> Unit,
    onOpenDisplaySound: () -> Unit,
    onOpenStorage: () -> Unit,
    onStartScreensaver: () -> Unit,
    onToggleKidsMode: () -> Unit,
    onCycleNightDimming: () -> Unit,
    onOpenMediaAccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    val firstFocusRequester = remember { FocusRequester() }
    var focusedIndex by remember { mutableIntStateOf(-1) }

    val actions = remember(kidsModeEnabled, nightDimmingMode, hasMediaAccess, storageInfo) {
        buildList {
            add(
                QuickActionItem(
                    id = "bluetooth",
                    label = "Bluetooth",
                    subtitle = "Headphones & remotes",
                    icon = Icons.Default.Bluetooth,
                    onTrigger = onOpenBluetooth
                )
            )
            add(
                QuickActionItem(
                    id = "display",
                    label = "Display & Sound",
                    subtitle = "Picture & audio output",
                    icon = Icons.Default.Tv,
                    onTrigger = onOpenDisplaySound
                )
            )
            add(
                QuickActionItem(
                    id = "storage",
                    label = "Storage",
                    subtitle = String.format(Locale.US, "%.1f GB free", storageInfo.availableGb),
                    icon = Icons.Default.Storage,
                    onTrigger = onOpenStorage
                )
            )
            add(
                QuickActionItem(
                    id = "screensaver",
                    label = "Screensaver",
                    subtitle = "Start ambient mode",
                    icon = Icons.Default.Bedtime,
                    onTrigger = onStartScreensaver
                )
            )
            add(
                QuickActionItem(
                    id = "kids_mode",
                    label = "Kids Mode",
                    subtitle = if (kidsModeEnabled) "On" else "Off",
                    icon = Icons.Default.ChildCare,
                    onTrigger = onToggleKidsMode
                )
            )
            add(
                QuickActionItem(
                    id = "night_dim",
                    label = "Night Dimming",
                    subtitle = nightDimmingMode.label,
                    icon = Icons.Default.NightsStay,
                    onTrigger = onCycleNightDimming
                )
            )
            if (!hasMediaAccess) {
                add(
                    QuickActionItem(
                        id = "media_access",
                        label = "Media Access",
                        subtitle = "Enable Now Playing",
                        icon = Icons.Default.MusicNote,
                        onTrigger = onOpenMediaAccess
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = firstFocusRequester,
            isAlreadyFocused = { focusedIndex == 0 }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f),
                        Color.Black.copy(alpha = 0.78f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = resolveBottomOverlayStartPaddingDp(launcherTheme).dp,
                    end = 48.dp,
                    top = 28.dp,
                    bottom = 28.dp
                )
                .testTag("quick_panel_overlay")
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface, RoundedCornerShape(24.dp))
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Quick Controls",
                    style = TVTypography.BodyLarge.copy(
                        color = palette.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val storageLabel = if (storageInfo.totalGb > 0.0) {
                        String.format(
                            Locale.US,
                            "%.1f GB free of %.1f GB",
                            storageInfo.availableGb,
                            storageInfo.totalGb
                        )
                    } else {
                        "Storage unavailable"
                    }
                    Text(
                        text = storageLabel,
                        style = TVTypography.BodySmall.copy(
                            color = if (storageInfo.isLowStorage) Color(0xFFFBBF24) else palette.secondaryText,
                            fontSize = 12.sp
                        )
                    )
                    Box(
                        modifier = Modifier
                            .width(92.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(storageInfo.usedFraction.coerceIn(0.04f, 1f))
                                .fillMaxHeight()
                                .background(
                                    color = if (storageInfo.isLowStorage) Color(0xFFFBBF24) else palette.accent,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusGroup()
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
            ) {
                itemsIndexed(
                    items = actions,
                    key = { _, item -> item.id }
                ) { index, item ->
                    QuickControlTile(
                        item = item,
                        palette = palette,
                        focusRequester = if (index == 0) firstFocusRequester else null,
                        onFocusChanged = { focused ->
                            if (focused) focusedIndex = index
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickControlTile(
    item: QuickActionItem,
    palette: TvOverlayPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "QuickControlTileScale"
    )

    val containerColor = if (isFocused) palette.focusedContainer else palette.cardSurface
    val primaryColor = if (isFocused) palette.focusedContent else palette.primaryText
    val secondaryColor = if (isFocused) palette.focusedContent.copy(alpha = 0.72f) else palette.secondaryText

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .width(178.dp)
            .height(74.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = item.onTrigger)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor, RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = primaryColor.copy(alpha = 0.14f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = primaryColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.label,
                style = TVTypography.BodyLarge.copy(
                    color = primaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = TVTypography.BodySmall.copy(
                    color = secondaryColor,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
