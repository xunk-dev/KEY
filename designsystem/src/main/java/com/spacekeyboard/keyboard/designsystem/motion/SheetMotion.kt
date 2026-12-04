package com.spacekeyboard.keyboard.designsystem.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y

object SheetMotion {
    const val OPEN_DAMPING = RevealMotion.OPEN_DAMPING
    const val OPEN_STIFFNESS = RevealMotion.OPEN_STIFFNESS
    const val FADE_IN_MS = 280
    const val SCALE_FROM = 0.96f
    const val BLUR_PX = 0f
    const val SCRIM_IN_MS = 300
    const val SCRIM_OUT_MS = 220
    const val CLOSE_MS = 260
    const val FADE_OUT_MS = 160
    const val REDUCED_IN_MS = 120
    const val REDUCED_OUT_MS = 100

    fun enter(reduce: Boolean): EnterTransition =
        if (reduce) fadeIn(tween(REDUCED_IN_MS))
        else slideInVertically(spring(OPEN_DAMPING, OPEN_STIFFNESS)) { it } +
            fadeIn(tween(FADE_IN_MS, easing = FlowEase.Quint)) +
            scaleIn(tween(FADE_IN_MS + 120, easing = FlowEase.Quint), SCALE_FROM, TransformOrigin(0.5f, 1f))

    fun exit(reduce: Boolean): ExitTransition =
        if (reduce) fadeOut(tween(REDUCED_OUT_MS))
        else slideOutVertically(tween(CLOSE_MS, easing = FlowEase.Emphasized)) { it } +
            fadeOut(tween(FADE_OUT_MS, delayMillis = CLOSE_MS - FADE_OUT_MS))
}

@Composable
fun AnimatedVisibilityScope.sheetBlur(): Modifier {
    val reduce = LocalSystemA11y.current.reduceMotion
    val blur by transition.animateFloat(
        transitionSpec = { tween(if (targetState == EnterExitState.Visible) SheetMotion.FADE_IN_MS + 120 else SheetMotion.CLOSE_MS, easing = FlowEase.Quint) },
        label = "sheetBlur",
    ) { phase -> if (phase == EnterExitState.Visible || reduce) 0f else SheetMotion.BLUR_PX }
    return Modifier.depthBlur { blur }
}

val LocalSheetDismiss = compositionLocalOf<(() -> Unit)?> { null }

@Composable
fun SheetDialog(
    onClosed: () -> Unit,
    scrim: Color,
    sheet: @Composable BoxWithConstraintsScope.() -> Unit,
) {
    val reduce = LocalSystemA11y.current.reduceMotion
    val closed by rememberUpdatedState(onClosed)
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    val dismiss = remember { { state.targetState = false } }
    LaunchedEffect(state.currentState, state.targetState) {
        if (!state.targetState && !state.currentState) closed()
    }
    val transition = updateTransition(state, label = "sheet")
    val scrimAlpha by transition.animateFloat(
        transitionSpec = { tween(if (targetState) SheetMotion.SCRIM_IN_MS else SheetMotion.SCRIM_OUT_MS) },
        label = "sheetScrim",
    ) { shown -> if (shown) 1f else 0f }
    val none = remember { MutableInteractionSource() }
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind { drawRect(scrim, alpha = scrimAlpha) }
                .clickable(interactionSource = none, indication = null, onClick = dismiss),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val stage = this
            CompositionLocalProvider(LocalSheetDismiss provides dismiss) {
                transition.AnimatedVisibility(visible = { it }, enter = SheetMotion.enter(reduce), exit = SheetMotion.exit(reduce)) {
                    Box(sheetBlur()) { stage.sheet() }
                }
            }
        }
    }
}
