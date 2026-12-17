package com.rofiq.launcherly.features.now_playing.view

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.now_playing.model.NowPlayingState

/**
 * Compact floating media pill rendered on Home only when background audio/media playback is active.
 */
@Composable
fun NowPlayingPill(
    state: NowPlayingState,
    launcherTheme: LauncherThemeStyle,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!state.isActive) return

    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .testTag("now_playing_pill")
            .widthIn(max = 360.dp)
            .clip(CircleShape)
            .background(palette.surface, CircleShape)
            .border(1.dp, palette.border, CircleShape)
            .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(16.dp)
        )

        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = state.title,
                style = TVTypography.BodySmall.copy(
                    color = palette.primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val sub = state.artist.ifBlank { state.appLabel }
            if (sub.isNotBlank()) {
                Text(
                    text = sub,
                    style = TVTypography.BodySmall.copy(
                        color = palette.secondaryText,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NowPlayingControlButton(
                icon = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (state.isPlaying) "Pause" else "Play",
                palette = palette,
                onClick = onTogglePlayPause
            )
            NowPlayingControlButton(
                icon = Icons.Default.SkipNext,
                contentDescription = "Next track",
                palette = palette,
                onClick = onSkipNext
            )
        }
    }
}

@Composable
private fun NowPlayingControlButton(
    icon: ImageVector,
    contentDescription: String,
    palette: TvOverlayPalette,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "NowPlayingBtnScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(CircleShape)
            .background(
                color = if (isFocused) palette.focusedContainer else Color.White.copy(alpha = 0.10f),
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isFocused) palette.focusedContent else palette.primaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}
