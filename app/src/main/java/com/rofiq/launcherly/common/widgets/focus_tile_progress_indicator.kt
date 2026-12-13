package com.rofiq.launcherly.common.widgets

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val FocusTileLime = Color(0xFFC8F761)

@Composable
internal fun FocusTileProgressIndicator(
    color: Color = FocusTileLime,
    size: Dp = 26.dp
) {
    val sweep = remember(color) {
        val track = color.copy(alpha = color.alpha * 0.22f)
        Brush.sweepGradient(
            0f to track,
            0.60f to track,
            0.82f to color.copy(alpha = color.alpha * 0.62f),
            0.95f to color,
            1f to track
        )
    }
    val transition = rememberInfiniteTransition(label = "Focus Tile progress")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1440, easing = LinearEasing)),
        label = "Highlight angle"
    )

    Canvas(Modifier.size(size).progressSemantics()) {
        val lineWidth = 2.5.dp.toPx()
        val topLeft = Offset(lineWidth / 2, lineWidth / 2)
        val arcSize = Size(this.size.width - lineWidth, this.size.height - lineWidth)
        val stroke = Stroke(width = lineWidth, cap = StrokeCap.Round)
        val rotation = angle

        rotate(rotation) {
            repeat(4) { segment ->
                drawArc(
                    brush = sweep,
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
