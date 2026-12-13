package com.rofiq.launcherly.common.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

/** Returns the theme-matched backdrop color for TV settings screens. */
fun tvSettingsBackgroundColor(launcherTheme: LauncherThemeStyle): Color = when (launcherTheme) {
    LauncherThemeStyle.TIZEN_OS -> Color(0xFF0D0F14)
    LauncherThemeStyle.FIRE_TV -> Color(0xFF0B0E14)
    LauncherThemeStyle.ZEN_MODE -> TVColors.ZenSumiInk
    LauncherThemeStyle.GLASSMORPHISM -> TVColors.Background
}

/**
 * Shared overscan-safe (48dp horizontal, 28dp vertical) screen shell for Settings sub-pages.
 */
@Composable
fun TvSettingsScreenShell(
    title: String,
    subtitle: String,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    trailingHeaderContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tvSettingsBackgroundColor(launcherTheme))
            .padding(horizontal = 48.dp, vertical = 28.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = TVTypography.HeaderLarge.copy(
                            color = TVColors.OnSurface,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = TVTypography.BodyRegular.copy(
                            color = TVColors.OnSurfaceVariant,
                            fontSize = 15.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (trailingHeaderContent != null) {
                    trailingHeaderContent()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
        }
    }
}

/**
 * High-contrast ON/OFF or Visible/Hidden status pill that adapts to light focused surfaces
 * (such as white focused Tizen / Fire TV rows) as well as dark surfaces.
 */
@Composable
fun TvSettingsToggleBadge(
    text: String,
    isActive: Boolean,
    isOnLightSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isOnLightSurface && isActive -> Color(0xFFDCFCE7)
        isOnLightSurface -> Color(0xFFE2E8F0)
        isActive -> Color(0xFF22C55E).copy(alpha = 0.22f)
        else -> TVColors.SurfaceVariant
    }
    val textColor = when {
        isOnLightSurface && isActive -> Color(0xFF166534)
        isOnLightSurface -> Color(0xFF475569)
        isActive -> Color(0xFF4ADE80)
        else -> TVColors.OnSurfaceVariant
    }

    Box(
        modifier = modifier
            .background(color = bgColor, shape = CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = TVTypography.BodySmall.copy(
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

/**
 * Compact `< Value >` stepper indicator signaling inline D-pad Left/Right & OK cycling.
 */
@Composable
fun TvSettingsStepperPill(
    valueLabel: String,
    isFocused: Boolean,
    isOnLightSurface: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        !enabled -> Color.White.copy(alpha = 0.04f)
        isOnLightSurface -> Color(0xFFE2E8F0)
        isFocused -> Color.White.copy(alpha = 0.16f)
        else -> TVColors.SurfaceVariant.copy(alpha = 0.85f)
    }
    val borderColor = when {
        !enabled -> Color.White.copy(alpha = 0.08f)
        isOnLightSurface -> Color(0xFFCBD5E1)
        isFocused -> Color.White.copy(alpha = 0.40f)
        else -> Color.White.copy(alpha = 0.12f)
    }
    val contentColor = when {
        !enabled -> TVColors.OnSurfaceSecondary
        isOnLightSurface -> Color(0xFF0B0E14)
        isFocused -> TVColors.OnSurface
        else -> TVColors.OnSurfaceVariant
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .background(color = bgColor, shape = CircleShape)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = contentColor.copy(alpha = if (enabled) 0.85f else 0.45f),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = valueLabel,
            style = TVTypography.BodySmall.copy(
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = contentColor.copy(alpha = if (enabled) 0.85f else 0.45f),
            modifier = Modifier.size(16.dp)
        )
    }
}
