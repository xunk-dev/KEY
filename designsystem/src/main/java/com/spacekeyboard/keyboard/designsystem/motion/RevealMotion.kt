package com.spacekeyboard.keyboard.designsystem.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y

object RevealMotion {
    const val OPEN_DAMPING = 0.82f
    const val OPEN_STIFFNESS = 380f
    const val FADE_IN_MS = 320
    const val FADE_IN_DELAY_MS = 70
    const val CLOSE_MS = 260
    const val FADE_OUT_MS = 150
    const val SCALE_FROM = 0.94f
    const val BLUR_PX = 0f
    const val STEP_MS = 70
    const val MAX_STEPS = 8

    fun enter(delayMs: Int): EnterTransition =
        expandVertically(spring(OPEN_DAMPING, OPEN_STIFFNESS)) +
            fadeIn(tween(FADE_IN_MS, delayMs + FADE_IN_DELAY_MS, FlowEase.Quint)) +
            scaleIn(tween(FADE_IN_MS + 120, delayMs, FlowEase.Quint), SCALE_FROM, TransformOrigin(0.5f, 0f)) +
            slideInVertically(tween(FADE_IN_MS + 120, delayMs, FlowEase.Quint)) { -it / 8 }

    fun exit(): ExitTransition =
        shrinkVertically(tween(CLOSE_MS, easing = FlowEase.Emphasized)) +
            fadeOut(tween(FADE_OUT_MS)) +
            scaleOut(tween(CLOSE_MS, easing = FlowEase.Emphasized), 0.97f, TransformOrigin(0.5f, 0f))

    fun enterReduced(): EnterTransition = fadeIn(tween(120))
    fun exitReduced(): ExitTransition = fadeOut(tween(100))
}

@Composable
fun Reveal(
    visible: Boolean,
    modifier: Modifier = Modifier,
    delayMs: Int = 0,
    appear: Boolean = false,
    onGone: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val reduce = LocalSystemA11y.current.reduceMotion
    val state = remember { MutableTransitionState(visible && !appear) }
    state.targetState = visible
    LaunchedEffect(visible, state.isIdle, state.currentState) {
        if (!visible && state.isIdle && !state.currentState) onGone()
    }
    if (!state.currentState && !state.targetState) return
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = if (reduce) RevealMotion.enterReduced() else RevealMotion.enter(delayMs),
        exit = if (reduce) RevealMotion.exitReduced() else RevealMotion.exit(),
    ) {
        val blur by transition.animateFloat(
            transitionSpec = { tween(RevealMotion.FADE_IN_MS + 120, delayMillis = if (targetState == EnterExitState.Visible) delayMs else 0, easing = FlowEase.Quint) },
            label = "revealBlur",
        ) { phase -> if (phase == EnterExitState.Visible || reduce) 0f else RevealMotion.BLUR_PX }
        Box(Modifier.depthBlur { blur }) { content() }
    }
}

internal class RevealSlot<T>(val key: Any, var item: T, val appear: Boolean, val delayMs: Int) {
    var visible = true
}

internal class RevealBook<T> {
    private var slots = listOf<RevealSlot<T>>()
    private var first = true

    fun merge(items: List<T>, keyOf: (T) -> Any, animate: Boolean = true): List<RevealSlot<T>> {
        if (!animate) return settle(items, keyOf)
        val old = slots
        val byKey = old.associateBy { it.key }
        var fresh = 0
        val out = ArrayList<RevealSlot<T>>(items.size)
        for (item in items) {
            val k = keyOf(item)
            val known = byKey[k]
            if (known != null) {
                known.item = item
                known.visible = true
                out += known
            } else {
                val delay = if (first) 0 else minOf(fresh++, RevealMotion.MAX_STEPS) * RevealMotion.STEP_MS
                out += RevealSlot(k, item, appear = !first, delayMs = delay)
            }
        }
        for ((index, slot) in old.withIndex()) {
            if (out.any { it === slot }) continue
            slot.visible = false
            val before = old.subList(0, index).lastOrNull { p -> out.any { it === p } }
            out.add(if (before == null) 0 else out.indexOfFirst { it === before } + 1, slot)
        }
        first = false
        slots = out
        return out
    }

    private fun settle(items: List<T>, keyOf: (T) -> Any): List<RevealSlot<T>> {
        val byKey = slots.associateBy { it.key }
        val out = items.map { item ->
            val k = keyOf(item)
            byKey[k]?.also { it.item = item; it.visible = true } ?: RevealSlot(k, item, appear = false, delayMs = 0)
        }
        first = false
        slots = out
        return out
    }

    fun drop(slot: RevealSlot<T>): Boolean {
        if (slot.visible || slots.none { it === slot }) return false
        slots = slots.filter { it !== slot }
        return true
    }
}

@Composable
fun <T> RevealEach(items: List<T>, keyOf: (T) -> Any, animate: Boolean = true, content: @Composable (index: Int, item: T) -> Unit) {
    val book = remember { RevealBook<T>() }
    var tick by remember { mutableIntStateOf(0) }
    val slots = book.merge(items, keyOf, animate).also { tick.hashCode() }
    slots.forEachIndexed { index, slot ->
        key(slot.key) {
            Reveal(
                visible = slot.visible,
                delayMs = slot.delayMs,
                appear = slot.appear,
                onGone = { if (book.drop(slot)) tick++ },
            ) { content(index, slot.item) }
        }
    }
}

@Composable
fun LazyItemScope.revealItem(): Modifier {
    val reduce = LocalSystemA11y.current.reduceMotion
    return if (reduce) {
        Modifier.animateItem(fadeInSpec = tween(120), placementSpec = null, fadeOutSpec = tween(100))
    } else {
        Modifier.animateItem(
            fadeInSpec = tween(RevealMotion.FADE_IN_MS, RevealMotion.FADE_IN_DELAY_MS, FlowEase.Quint),
            placementSpec = spring(RevealMotion.OPEN_DAMPING, RevealMotion.OPEN_STIFFNESS, IntOffset.VisibilityThreshold),
            fadeOutSpec = tween(RevealMotion.FADE_OUT_MS),
        )
    }
}
