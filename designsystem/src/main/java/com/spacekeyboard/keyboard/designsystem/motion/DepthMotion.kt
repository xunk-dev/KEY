package com.spacekeyboard.keyboard.designsystem.motion

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y
import kotlinx.coroutines.delay

object DepthMotion {
    const val OUT_MS = 180
    const val IN_MS = 340
    const val IN_DELAY_MS = 50
    const val BACK_SCALE = 0.96f
    const val FRONT_SCALE = 1.04f
    const val BLUR_PX = 0f

    const val ITEM_BASE_MS = 40
    const val ITEM_STEP_MS = 28
    const val ITEM_MAX_STEPS = 6
    const val ITEM_SCALE_FROM = 0.94f
    val ItemRise: Dp = 28.dp
    const val ITEM_DAMPING = 0.6f
    const val ITEM_STIFFNESS = 380f

    fun itemDelayMs(index: Int): Int = ITEM_BASE_MS + index.coerceIn(0, ITEM_MAX_STEPS) * ITEM_STEP_MS

    fun transition(backward: Boolean, reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) return fadeIn(tween(160)) togetherWith fadeOut(tween(120))
        val inScale = if (backward) BACK_SCALE else FRONT_SCALE
        val outScale = if (backward) FRONT_SCALE else BACK_SCALE
        val enter = fadeIn(tween(IN_MS, IN_DELAY_MS, FlowEase.Quint)) +
            scaleIn(tween(IN_MS, IN_DELAY_MS, FlowEase.Quint), initialScale = inScale)
        val exit = fadeOut(tween(OUT_MS, easing = FlowEase.Quint)) +
            scaleOut(tween(OUT_MS, easing = FlowEase.Quint), targetScale = outScale)
        return ContentTransform(
            targetContentEnter = enter,
            initialContentExit = exit,
            targetContentZIndex = if (backward) -1f else 1f,
            sizeTransform = SizeTransform(clip = false),
        )
    }
}

@Composable
fun <S> DepthContent(
    targetState: S,
    backward: Boolean,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any? = { it },
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val reduce = LocalSystemA11y.current.reduceMotion
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = { DepthMotion.transition(backward, reduce) },
        contentKey = contentKey,
        label = "depthZ",
    ) { state ->
        val blur by transition.animateFloat(
            transitionSpec = { tween(if (targetState == EnterExitState.Visible) DepthMotion.IN_MS else DepthMotion.OUT_MS, easing = FlowEase.Quint) },
            label = "depthBlur",
        ) { phase -> if (phase == EnterExitState.Visible || reduce) 0f else DepthMotion.BLUR_PX }
        Box(Modifier.depthBlur { blur }) { content(state) }
    }
}

fun Modifier.depthBlur(radiusPx: () -> Float): Modifier =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) this
    else graphicsLayer {
        val r = radiusPx()
        renderEffect = if (r > 0.5f) BlurEffect(r, r, TileMode.Decal) else null
    }

fun Modifier.depthItem(index: Int): Modifier = if (index < 0) this else composed {
    val reduce = LocalSystemA11y.current.reduceMotion
    val p = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (p.value < 1f) {
            delay(DepthMotion.itemDelayMs(index).toLong())
            p.animateTo(1f, spring(DepthMotion.ITEM_DAMPING, DepthMotion.ITEM_STIFFNESS))
        }
    }
    Modifier.graphicsLayer {
        val v = p.value
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * DepthMotion.ItemRise.toPx()
        val s = DepthMotion.ITEM_SCALE_FROM + (1f - DepthMotion.ITEM_SCALE_FROM) * v
        scaleX = s
        scaleY = s
    }
}

class DepthCounter {
    private var n = 0
    private var open = true
    fun next(): Int = if (open) n++ else -1
    fun close() {
        open = false
    }
}

val LocalDepthCounter = compositionLocalOf<DepthCounter?> { null }

@Composable
fun Modifier.depthAuto(): Modifier {
    val counter = LocalDepthCounter.current
    val index = remember { counter?.next() ?: -1 }
    return depthItem(index)
}
