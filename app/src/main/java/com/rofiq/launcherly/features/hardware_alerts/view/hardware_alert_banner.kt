package com.rofiq.launcherly.features.hardware_alerts.view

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Usb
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlert
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlertKind
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

/**
 * Floating TV banner shown briefly when a USB storage drive or gamepad controller connects.
 */
@Composable
fun HardwareAlertBanner(
    alert: HardwareAlert,
    launcherTheme: LauncherThemeStyle,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    val icon = when (alert.kind) {
        HardwareAlertKind.USB_STORAGE -> Icons.Default.Usb
        HardwareAlertKind.GAMEPAD -> Icons.Default.SportsEsports
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .testTag("hardware_alert_banner")
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface, RoundedCornerShape(20.dp))
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .background(palette.accent.copy(alpha = 0.16f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = alert.title,
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Column {
            Text(
                text = alert.title,
                style = TVTypography.BodyLarge.copy(
                    color = palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = alert.subtitle,
                style = TVTypography.BodySmall.copy(
                    color = palette.secondaryText,
                    fontSize = 12.sp
                )
            )
        }

        BannerPillButton(
            label = alert.actionLabel,
            isPrimary = true,
            palette = palette,
            onClick = onAction
        )
        BannerPillButton(
            label = "Dismiss",
            isPrimary = false,
            palette = palette,
            onClick = onDismiss
        )
    }
}

@Composable
private fun BannerPillButton(
    label: String,
    isPrimary: Boolean,
    palette: TvOverlayPalette,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "HardwareAlertBtnScale"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(34.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(CircleShape)
            .background(
                color = when {
                    isFocused -> palette.focusedContainer
                    isPrimary -> palette.accent.copy(alpha = 0.22f)
                    else -> Color.White.copy(alpha = 0.08f)
                },
                shape = CircleShape
            )
            .padding(horizontal = 14.dp)
    ) {
        Text(
            text = label,
            style = TVTypography.BodySmall.copy(
                color = if (isFocused) palette.focusedContent else palette.primaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
