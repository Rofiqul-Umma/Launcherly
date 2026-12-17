package com.rofiq.launcherly.common.input

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** Returns true when [this] is a standard Android TV D-pad or gamepad confirm key. */
fun Key.isTvConfirmKey(): Boolean =
    this == Key.DirectionCenter ||
        this == Key.Enter ||
        this == Key.NumPadEnter ||
        this == Key.ButtonA

/**
 * Retries [FocusRequester.requestFocus] across frames until [isAlreadyFocused] is true
 * or [maxAttempts] is exhausted, preventing crashes and dropped initial focus in lazy lists.
 */
suspend fun requestFocusSafely(
    focusRequester: FocusRequester,
    isAlreadyFocused: () -> Boolean,
    maxAttempts: Int = 10,
) {
    repeat(maxAttempts) {
        withFrameNanos { }
        if (isAlreadyFocused()) return
        runCatching { focusRequester.requestFocus() }
        withFrameNanos { }
        if (isAlreadyFocused()) return
        delay(50.milliseconds)
    }
}

/**
 * Handles TV confirm key presses safely across focus changes and screen transitions.
 *
 * Requires a matching non-repeat KeyDown on this focused node before triggering [onConfirm]
 * on KeyUp, preventing leaked KeyUp events from a previous screen or long-press key repeats.
 */
fun Modifier.onTvConfirm(
    enabled: Boolean = true,
    onConfirm: () -> Unit,
): Modifier = composed {
    var isConfirmPressed by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { isConfirmPressed = false }
    }

    this
        .onFocusChanged { focusState ->
            if (!focusState.isFocused) {
                isConfirmPressed = false
            }
        }
        .onKeyEvent { event ->
            if (!enabled || !event.key.isTvConfirmKey()) return@onKeyEvent false
            when (event.type) {
                KeyEventType.KeyDown -> {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        isConfirmPressed = true
                    }
                    true
                }

                KeyEventType.KeyUp -> {
                    val shouldTrigger = isConfirmPressed
                    isConfirmPressed = false
                    if (shouldTrigger) {
                        onConfirm()
                    }
                    true
                }

                else -> false
            }
        }
}

/**
 * Handles both normal TV confirm presses and long-press OK / Menu key actions on app tiles.
 * Triggers [onLongPress] on [Key.Menu] or when a confirm key is held (>= 4 repeats or >= 450ms),
 * suppressing [onConfirm] on the subsequent KeyUp.
 */
fun Modifier.onTvConfirmOrLongPress(
    enabled: Boolean = true,
    onConfirm: () -> Unit,
    onLongPress: () -> Unit,
): Modifier = composed {
    var isConfirmPressed by remember { mutableStateOf(false) }
    var longPressTriggered by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            isConfirmPressed = false
            longPressTriggered = false
        }
    }

    this
        .onFocusChanged { focusState ->
            if (!focusState.isFocused) {
                isConfirmPressed = false
                longPressTriggered = false
            }
        }
        .onKeyEvent { event ->
            if (!enabled) return@onKeyEvent false

            if (event.key == Key.Menu) {
                if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                    onLongPress()
                }
                return@onKeyEvent true
            }

            if (!event.key.isTvConfirmKey()) return@onKeyEvent false
            when (event.type) {
                KeyEventType.KeyDown -> {
                    val native = event.nativeKeyEvent
                    if (native.repeatCount == 0) {
                        isConfirmPressed = true
                        longPressTriggered = false
                    } else if (isConfirmPressed && !longPressTriggered) {
                        val heldMs = native.eventTime - native.downTime
                        if (native.repeatCount >= 4 || heldMs >= 450L) {
                            longPressTriggered = true
                            isConfirmPressed = false
                            onLongPress()
                        }
                    }
                    true
                }

                KeyEventType.KeyUp -> {
                    val shouldConfirm = isConfirmPressed && !longPressTriggered
                    isConfirmPressed = false
                    longPressTriggered = false
                    if (shouldConfirm) {
                        onConfirm()
                    }
                    true
                }

                else -> false
            }
        }
}
