package com.example.ui.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppDesign

/**
 * A thin ring drawn around a control while its voice is being prepared. It is drawn behind the
 * control and [outset] beyond its bounds, so it never changes the control's size, focus or touch
 * target and never covers text. A turning arc, or a still full ring with reduced motion.
 * Decoration only: the words go to the control's state description.
 */
@Composable
fun Modifier.appPreparingRing(visible: Boolean, color: Color, outset: Dp = 5.dp, stroke: Dp = 2.dp): Modifier {
    if (!visible) return this
    val still = LocalAppDesign.current.reduceMotion || LocalInspectionMode.current
    val turning = if (still) null else rememberInfiniteTransition(label = "preparing_ring")
        .animateFloat(0f, 360f, infiniteRepeatable(tween(1_200, easing = LinearEasing)), label = "preparing_ring_angle")
    return this.drawBehind {
        val width = stroke.toPx()
        val out = outset.toPx() - width / 2
        val angle = turning?.value ?: 0f
        drawArc(
            color = color,
            startAngle = angle - 90f,
            sweepAngle = if (turning == null) 360f else 100f,
            useCenter = false,
            topLeft = Offset(-out, -out),
            size = Size(size.width + 2 * out, size.height + 2 * out),
            style = Stroke(width, cap = StrokeCap.Round)
        )
    }
}
