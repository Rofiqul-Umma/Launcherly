package com.rofiq.launcherly.features.check_login.view

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

private val FocusTileLime = Color(0xFFC8F761)
private val FocusRingTrack = FocusTileLime.copy(alpha = 0.22f)
private val FocusRingSweep = Brush.sweepGradient(
    0f to FocusRingTrack,
    0.60f to FocusRingTrack,
    0.82f to FocusTileLime.copy(alpha = 0.62f),
    0.95f to FocusTileLime,
    1f to FocusRingTrack
)

@Composable
internal fun FocusTileProgressIndicator() {
    val transition = rememberInfiniteTransition(label = "Focus Tile progress")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1440, easing = LinearEasing)),
        label = "Highlight angle"
    )

    Canvas(Modifier.size(26.dp).progressSemantics()) {
        val lineWidth = 2.5.dp.toPx()
        val topLeft = Offset(lineWidth / 2, lineWidth / 2)
        val arcSize = Size(size.width - lineWidth, size.height - lineWidth)
        val stroke = Stroke(width = lineWidth, cap = StrokeCap.Round)
        val rotation = angle

        rotate(rotation) {
            repeat(4) { segment ->
                drawArc(
                    brush = FocusRingSweep,
                    startAngle = segment * 90f + 12f - rotation,
                    sweepAngle = 66f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
            }
        }
    }
}
