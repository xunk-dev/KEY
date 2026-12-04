package com.spacekeyboard.keyboard.dock

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y

private const val LEAD_DAMPING = 0.72f
private const val LEAD_STIFFNESS = 620f
private const val TRAIL_DAMPING = 0.82f
private const val TRAIL_STIFFNESS = 230f
private const val GLOW_ALPHA = 0.16f
private val GlowSpread = 3.dp

@Composable
internal fun Modifier.liquidIndicator(index: Int, count: Int, palette: DockPalette): Modifier {
    val target = index.coerceAtLeast(0)
    val last = remember { mutableIntStateOf(target) }
    val forward = target >= last.intValue
    SideEffect { last.intValue = target }
    val calm = LocalSystemA11y.current.reduceMotion
    val lead: FiniteAnimationSpec<Float> = if (calm) snap() else spring(LEAD_DAMPING, LEAD_STIFFNESS)
    val trail: FiniteAnimationSpec<Float> = if (calm) snap() else spring(TRAIL_DAMPING, TRAIL_STIFFNESS)
    val start by animateFloatAsState(target.toFloat() / count, if (forward) trail else lead, label = "dockBlobStart")
    val end by animateFloatAsState((target + 1f) / count, if (forward) lead else trail, label = "dockBlobEnd")
    val alpha by animateFloatAsState(if (index >= 0) 1f else 0f, label = "dockBlobAlpha")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return drawBehind { drawBlob(palette, minOf(start, end), maxOf(start, end), alpha.coerceIn(0f, 1f), rtl) }
}

private fun DrawScope.drawBlob(palette: DockPalette, from: Float, to: Float, alpha: Float, rtl: Boolean) {
    if (alpha <= 0.01f) return
    val left = if (rtl) size.width * (1f - to) else size.width * from
    val right = if (rtl) size.width * (1f - from) else size.width * to
    val blob = Size(right - left, size.height)
    val radius = CornerRadius(size.height / 2f)
    val spread = GlowSpread.toPx()
    drawRoundRect(
        color = palette.glow.copy(alpha = GLOW_ALPHA * alpha),
        topLeft = Offset(left - spread, -spread),
        size = Size(blob.width + spread * 2, blob.height + spread * 2),
        cornerRadius = CornerRadius(radius.x + spread),
    )
    drawRoundRect(palette.pill.copy(alpha = palette.pill.alpha * alpha), Offset(left, 0f), blob, radius)
    val inset = 0.5.dp.toPx()
    val rim = Brush.verticalGradient(
        0f to palette.pillRimTop.copy(alpha = palette.pillRimTop.alpha * alpha),
        0.35f to palette.pillRim.copy(alpha = palette.pillRim.alpha * alpha),
        1f to palette.pillRim.copy(alpha = palette.pillRim.alpha * alpha),
    )
    drawRoundRect(
        brush = rim,
        topLeft = Offset(left + inset, inset),
        size = Size(blob.width - inset * 2, blob.height - inset * 2),
        cornerRadius = CornerRadius(radius.x - inset),
        style = Stroke(1.dp.toPx()),
    )
}
