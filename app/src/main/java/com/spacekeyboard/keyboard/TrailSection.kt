package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.layout.TrailLimits
import com.spacekeyboard.keyboard.core.layout.TrailPrefs
import com.spacekeyboard.keyboard.designsystem.components.SpaceButton
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import kotlin.math.PI
import kotlin.math.sin
import com.spacekeyboard.keyboard.designsystem.motion.Reveal

private const val SAMPLES = 120
private const val RAINBOW_STRIDE = 3

@Composable
internal fun TrailPreview(trail: TrailPrefs, glow: Int) {
    val description = stringResource(R.string.trail_preview_cd)
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SpaceTheme.look.field)
            .semantics { contentDescription = description },
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = trail.alpha() / 255f
                    compositingStrategy = CompositingStrategy.Offscreen
                },
        ) {
            drawTrailSample(trail, glow)
        }
    }
}

private fun DrawScope.drawTrailSample(trail: TrailPrefs, glow: Int) {
    val inset = 24.dp.toPx()
    val span = size.width - inset * 2
    val mid = size.height / 2f
    val amp = size.height * 0.26f
    val points = List(SAMPLES) { i ->
        val t = i / (SAMPLES - 1f)
        Offset(inset + span * t, mid - sin(t * 2f * PI.toFloat()) * amp)
    }
    val stroke = Stroke(trail.widthDp().dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    if (trail.rainbow) {
        for (i in 1 until points.size) {
            drawLine(Color(trail.rainbowAt(i / RAINBOW_STRIDE)), points[i - 1], points[i], stroke.width, StrokeCap.Round)
        }
    } else {
        val path = Path().apply {
            moveTo(points[0].x, points[0].y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(path, Color(trail.solid(glow)), style = stroke)
    }
}
