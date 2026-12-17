package com.rofiq.launcherly.features.parental_controls.view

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

/**
 * TV-remote 4-digit PIN entry modal with D-pad keypad and hardware digit key support.
 */
@Composable
fun PinPadOverlay(
    title: String,
    subtitle: String,
    launcherTheme: LauncherThemeStyle,
    errorMessage: String? = null,
    onSubmitPin: (String) -> Boolean,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    var pin by remember(title) { mutableStateOf("") }
    var localError by remember(title, errorMessage) { mutableStateOf(errorMessage) }
    val firstKeyFocusRequester = remember { FocusRequester() }
    var firstKeyFocused by remember { mutableStateOf(false) }

    LaunchedEffect(title) {
        pin = ""
        requestFocusSafely(
            focusRequester = firstKeyFocusRequester,
            isAlreadyFocused = { firstKeyFocused }
        )
    }

    fun appendDigit(digit: String) {
        if (pin.length >= 4) return
        localError = null
        val updated = pin + digit
        pin = updated
        if (updated.length == 4) {
            val accepted = onSubmitPin(updated)
            if (!accepted) {
                localError = "Incorrect PIN. Try again."
                pin = ""
            }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .padding(horizontal = 48.dp, vertical = 28.dp)
            .testTag("pin_pad_overlay")
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    val digit = keyToDigit(event.key)
                    if (digit != null) {
                        appendDigit(digit)
                        return@onPreviewKeyEvent true
                    }
                    if (event.key == Key.Backspace || event.key == Key.Delete) {
                        if (pin.isNotEmpty()) {
                            pin = pin.dropLast(1)
                            localError = null
                        }
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface, RoundedCornerShape(24.dp))
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 28.dp, vertical = 24.dp)
                .focusGroup()
                .focusProperties {
                    onExit = { cancelFocusChange() }
                }
        ) {
            Text(
                text = title,
                style = TVTypography.HeaderLarge.copy(
                    color = palette.primaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = TVTypography.BodySmall.copy(
                    color = palette.secondaryText,
                    fontSize = 13.sp
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { idx ->
                    val filled = idx < pin.length
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = 48.dp, height = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSurface, RoundedCornerShape(12.dp))
                            .border(
                                width = 1.5.dp,
                                color = if (filled) palette.accent else palette.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Text(
                            text = if (filled) "*" else "",
                            style = TVTypography.HeaderLarge.copy(
                                color = palette.primaryText,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            if (localError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = localError.orEmpty(),
                    style = TVTypography.BodySmall.copy(
                        color = Color(0xFFFCA5A5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("Clear", "0", "Delete")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEachIndexed { rowIdx, rowKeys ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowKeys.forEachIndexed { colIdx, keyLabel ->
                            PinKeyButton(
                                label = keyLabel,
                                palette = palette,
                                focusRequester = if (rowIdx == 0 && colIdx == 0) firstKeyFocusRequester else null,
                                onFocusChanged = { focused ->
                                    if (rowIdx == 0 && colIdx == 0) firstKeyFocused = focused
                                },
                                onPress = {
                                    when (keyLabel) {
                                        "Clear" -> {
                                            pin = ""
                                            localError = null
                                        }

                                        "Delete" -> {
                                            if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            localError = null
                                        }

                                        else -> appendDigit(keyLabel)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    palette: TvOverlayPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onPress: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "PinKeyScale"
    )
    val isUtility = label.length > 1

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(92.dp)
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onPress)
            .focusable()
            .clip(RoundedCornerShape(14.dp))
            .background(
                color = if (isFocused) palette.focusedContainer else palette.cardSurface,
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Text(
            text = label,
            style = TVTypography.BodyLarge.copy(
                color = if (isFocused) palette.focusedContent else palette.primaryText,
                fontSize = if (isUtility) 13.sp else 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

private fun keyToDigit(key: Key): String? = when (key) {
    Key.Zero, Key.NumPad0 -> "0"
    Key.One, Key.NumPad1 -> "1"
    Key.Two, Key.NumPad2 -> "2"
    Key.Three, Key.NumPad3 -> "3"
    Key.Four, Key.NumPad4 -> "4"
    Key.Five, Key.NumPad5 -> "5"
    Key.Six, Key.NumPad6 -> "6"
    Key.Seven, Key.NumPad7 -> "7"
    Key.Eight, Key.NumPad8 -> "8"
    Key.Nine, Key.NumPad9 -> "9"
    else -> null
}
