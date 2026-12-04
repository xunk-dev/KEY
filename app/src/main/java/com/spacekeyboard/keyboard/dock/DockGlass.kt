package com.spacekeyboard.keyboard.dock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y
import com.spacekeyboard.keyboard.designsystem.theme.GlassIntensity
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val FALLBACK_ALPHA = 0.7f
private const val SHADOW_STEPS = 6
private const val SHADOW_LAYER_ALPHA = 0.07f
private val ShadowSpread = 20.dp
private val ShadowOffsetY = 8.dp
private val RimInset = 1.5.dp

@Composable
private fun rememberBlurEnabled(): Boolean {
    val quiet = LocalSystemA11y.current.reduceTransparency
    return blurSupported && !quiet && SpaceTheme.glassIntensity != GlassIntensity.Off
}

@Composable
internal fun DockGlass(
    palette: DockPalette,
    backdrop: Backdrop,
    hostOrigin: () -> Offset,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var position by remember { mutableStateOf(Offset.Zero) }
    val blur = rememberBlurEnabled()
    val blurPx = with(LocalDensity.current) { DockMetrics.BlurRadius.toPx() }
    val container = if (blur) palette.container else palette.container.copy(alpha = FALLBACK_ALPHA)
    val sheen = Brush.verticalGradient(0f to palette.sheenTop, 0.5f to palette.sheenBottom, 1f to palette.sheenBottom)
    Box(
        modifier = modifier
            .onGloballyPositioned { position = it.positionInRoot() }
            .drawBehind { drawSoftShadow() }
            .clip(CircleShape),
    ) {
        if (blur) Box(Modifier.matchParentSize().backdropBlur(backdrop, { position - hostOrigin() }, blurPx))
        Box(Modifier.matchParentSize().background(container).background(sheen))
        content()
        Box(Modifier.matchParentSize().border(DockMetrics.DockBorder, palette.border, CircleShape).drawBehind { drawRim(palette) })
    }
}

private fun DrawScope.drawSoftShadow() {
    val radius = size.height / 2f
    val hole = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius))) }
    val dy = ShadowOffsetY.toPx()
    clipPath(hole, ClipOp.Difference) {
        for (i in 1..SHADOW_STEPS) {
            val spread = ShadowSpread.toPx() * i / SHADOW_STEPS
            drawRoundRect(
                color = Color.Black.copy(alpha = SHADOW_LAYER_ALPHA),
                topLeft = Offset(-spread, dy - spread),
                size = Size(size.width + spread * 2, size.height + spread * 2),
                cornerRadius = CornerRadius(radius + spread),
            )
        }
    }
}

private fun DrawScope.drawRim(palette: DockPalette) {
    val inset = RimInset.toPx()
    val brush = Brush.verticalGradient(
        0f to palette.rimTop,
        0.3f to Color.Transparent,
        0.8f to Color.Transparent,
        1f to palette.rimBottom,
    )
    drawRoundRect(
        brush = brush,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        cornerRadius = CornerRadius(size.height / 2f - inset),
        style = Stroke(1.dp.toPx()),
    )
}
