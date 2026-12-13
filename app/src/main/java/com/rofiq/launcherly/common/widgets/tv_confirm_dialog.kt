package com.rofiq.launcherly.common.widgets

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

/**
 * Full-screen TV confirmation overlay for destructive or reset actions.
 * Defaults initial D-pad focus to [cancelLabel] so accidental double-OK never confirms.
 */
@Composable
fun TvConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String = "Cancel",
    isDestructive: Boolean = false,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val cancelFocusRequester = remember { FocusRequester() }
    var isCancelFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = cancelFocusRequester,
            isAlreadyFocused = { isCancelFocused }
        )
    }

    val surfaceColor = when (launcherTheme) {
        LauncherThemeStyle.TIZEN_OS -> Color(0xFF1A1E26)
        LauncherThemeStyle.FIRE_TV -> Color(0xFF141922)
        LauncherThemeStyle.ZEN_MODE -> TVColors.ZenWarmStone
        LauncherThemeStyle.GLASSMORPHISM -> TVColors.Surface
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .testTag("tv_confirm_dialog")
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(20.dp))
                .background(surfaceColor, RoundedCornerShape(20.dp))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                .padding(28.dp)
        ) {
            Text(
                text = title,
                style = TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = TVTypography.BodyRegular.copy(
                    color = TVColors.OnSurfaceVariant,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                DialogPillButton(
                    label = cancelLabel,
                    isDestructive = false,
                    focusRequester = cancelFocusRequester,
                    onFocusChanged = { isCancelFocused = it },
                    onConfirm = onDismiss,
                    modifier = Modifier.testTag("tv_confirm_dialog_cancel")
                )
                DialogPillButton(
                    label = confirmLabel,
                    isDestructive = isDestructive,
                    onConfirm = onConfirm,
                    modifier = Modifier.testTag("tv_confirm_dialog_confirm")
                )
            }
        }
    }
}

@Composable
private fun DialogPillButton(
    label: String,
    isDestructive: Boolean,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ConfirmDialogButtonScale"
    )

    val containerColor = when {
        isFocused && isDestructive -> Color(0xFFEF4444)
        isFocused -> Color.White
        isDestructive -> Color(0xFFEF4444).copy(alpha = 0.18f)
        else -> TVColors.SurfaceVariant
    }
    val textColor = when {
        isFocused && isDestructive -> Color.White
        isFocused -> Color(0xFF0B0E14)
        isDestructive -> Color(0xFFFCA5A5)
        else -> TVColors.OnSurface
    }
    val borderColor = when {
        isFocused -> Color.White
        isDestructive -> Color(0xFFEF4444).copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.16f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(width = if (isFocused) 2.dp else 1.dp, color = borderColor, shape = CircleShape)
            .padding(horizontal = 22.dp)
    ) {
        Text(
            text = label,
            style = TVTypography.BodyLarge.copy(
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
