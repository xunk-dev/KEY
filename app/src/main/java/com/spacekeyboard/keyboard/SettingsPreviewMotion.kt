package com.spacekeyboard.keyboard

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y

private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

private const val GLOW_MS = 2200
private const val BUZZ_MS = 500
private const val TRAIL_MS = 2800
private const val POP_MS = 2400
private const val TILT_MS = 2600
private const val WAVE_MS = 1400
private const val BLINK_MS = 1000
private const val RISE_MS = 2400
private const val TRAIL_LENGTH = 200f

@Composable
internal fun rememberMotion(
    periodMs: Int,
    rest: Float,
    stops: List<Pair<Int, Float>>,
    delayMs: Int = 0,
    stepped: Boolean = false,
): State<Float> {
    if (LocalSystemA11y.current.reduceMotion || !LocalPreviewLive.current) return rememberUpdatedState(rest)
    val easing = if (stepped) LinearEasing else EaseInOut
    val spec = infiniteRepeatable<Float>(
        animation = keyframes<Float> {
            durationMillis = periodMs
            stops.forEach { (percent, value) -> value at percent * periodMs / 100 using easing }
        },
        initialStartOffset = StartOffset(delayMs),
    )
    return rememberInfiniteTransition(label = "settingsPreview")
        .animateFloat(stops.first().second, stops.last().second, spec, "settingsPreviewValue")
}

@Composable
internal fun Modifier.glow(): Modifier {
    val level = rememberMotion(GLOW_MS, 1f, listOf(0 to 0.45f, 50 to 1f, 100 to 0.45f))
    return graphicsLayer { alpha = level.value }
}

@Composable
internal fun Modifier.blink(): Modifier {
    val level = rememberMotion(BLINK_MS, 1f, listOf(0 to 1f, 50 to 1f, 51 to 0f, 100 to 0f), stepped = true)
    return graphicsLayer { alpha = level.value }
}

@Composable
internal fun Modifier.buzz(): Modifier {
    val shift = rememberMotion(BUZZ_MS, 0f, listOf(0 to 0f, 25 to -2f, 75 to 2f, 100 to 0f))
    return graphicsLayer { translationX = shift.value * density }
}

@Composable
internal fun Modifier.pop(): Modifier {
    val t = rememberMotion(POP_MS, 1f, listOf(0 to 0f, 40 to 1f, 70 to 1f, 100 to 0f))
    return graphicsLayer {
        val grow = 0.85f + 0.15f * t.value
        translationY = 4f * (1f - t.value) * density
        scaleX = grow
        scaleY = grow
        alpha = 0.4f + 0.6f * t.value
    }
}

@Composable
internal fun Modifier.tilt(): Modifier {
    val angle = rememberMotion(TILT_MS, 0f, listOf(0 to 0f, 20 to -14f, 40 to 12f, 60 to -8f, 80 to 0f, 100 to 0f))
    return graphicsLayer {
        transformOrigin = TransformOrigin(0.5f, 0.8f)
        rotationZ = angle.value
    }
}

@Composable
internal fun Modifier.wave(delayMs: Int = 0): Modifier {
    val level = rememberMotion(WAVE_MS, 1f, listOf(0 to 0.25f, 50 to 1f, 100 to 0.25f), delayMs)
    return graphicsLayer { alpha = level.value }
}

@Composable
internal fun Modifier.rise(): Modifier {
    val calm = LocalSystemA11y.current.reduceMotion
    val t = rememberMotion(RISE_MS, 0.5f, listOf(0 to 0f, 50 to 1f, 100 to 0f))
    return graphicsLayer {
        translationY = (5f - 10f * t.value) * density
        alpha = if (calm) 1f else 0.5f + 0.5f * t.value
    }
}

@Composable
internal fun rememberTrail(): State<Float> =
    rememberMotion(TRAIL_MS, 0f, listOf(0 to TRAIL_LENGTH, 70 to 0f, 100 to 0f))
