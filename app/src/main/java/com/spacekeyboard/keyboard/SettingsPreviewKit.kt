package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val FRAME_WIDTH = 128
private const val FRAME_HEIGHT = 72
private const val FRAME_RADIUS = 18
private const val LINE_FACTOR = 1.25f
private const val VIEW_GRID = 24f

internal const val PREVIEW_SCALE = 0.74f

internal val LocalPreviewLive = compositionLocalOf { true }

@Composable
internal fun PreviewFrame(description: Int, scale: Float, content: @Composable () -> Unit) {
    val text = stringResource(description)
    val screen = LocalView.current
    var live by remember { mutableStateOf(true) }
    Box(
        modifier = Modifier
            .size(FRAME_WIDTH.dp, FRAME_HEIGHT.dp)
            .clip(RoundedCornerShape(FRAME_RADIUS.dp))
            .background(Glass.Dim)
            .onGloballyPositioned {
                val bounds = it.boundsInWindow()
                live = bounds.bottom > 0f && bounds.top < screen.height
            }
            .clearAndSetSemantics { contentDescription = text },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalPreviewLive provides live) {
            Box(Modifier.wrapContentSize(unbounded = true).graphicsLayer { scaleX = scale; scaleY = scale }) { content() }
        }
    }
}

@Composable
private fun fixedSp(size: Float): TextUnit = with(LocalDensity.current) { size.dp.toSp() }

@Composable
internal fun PvText(
    text: String,
    size: Float,
    modifier: Modifier = Modifier,
    color: Color = Glass.Fg,
    weight: FontWeight? = null,
    family: FontFamily? = null,
    tune: (TextStyle) -> TextStyle = { it },
) {
    val unit = fixedSp(size)
    var style = SpaceTheme.typography.body.copy(color = color, fontSize = unit, lineHeight = unit * LINE_FACTOR)
    if (weight != null) style = style.copy(fontWeight = weight)
    if (family != null) style = style.copy(fontFamily = family)
    BasicText(text, modifier, style = tune(style))
}

@Composable
internal fun Pill(
    bg: Color,
    radius: Float,
    padH: Float,
    padV: Float,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(radius.dp)).background(bg).padding(horizontal = padH.dp, vertical = padV.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
internal fun TextPill(
    text: String,
    size: Float,
    bg: Color,
    fg: Color,
    radius: Float,
    padH: Float,
    padV: Float,
    modifier: Modifier = Modifier,
    family: FontFamily? = null,
) {
    Pill(bg, radius, padH, padV, modifier) { PvText(text, size, color = fg, family = family) }
}

@Composable
internal fun AppCard(label: String, chip: String, cardPadH: Float, chipPadH: Float, chipSize: Float, family: FontFamily? = null) {
    Pill(Glass.Fill2, 12f, cardPadH, 7f) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            PvText(label, 12f, color = Glass.Mute)
            TextPill(chip, chipSize, Glass.Acc, Glass.OnAcc, 8f, chipPadH, 2f, family = family)
        }
    }
}

internal class Ink(val color: Color, val width: Float, val fill: Color? = null)

@Composable
internal fun SvgPath(
    data: String,
    ink: Ink,
    width: Float,
    modifier: Modifier = Modifier,
    height: Float = width,
    view: Float = VIEW_GRID,
    viewHeight: Float = view,
    mirror: Boolean = false,
) {
    val path = remember(data) { PathParser().parsePathString(data).toPath() }
    val flip = mirror && LocalLayoutDirection.current == LayoutDirection.Ltr
    Canvas(modifier.size(width.dp, height.dp)) {
        val unit = minOf(size.width / view, size.height / viewHeight)
        val dx = (size.width - view * unit) / 2f
        val dy = (size.height - viewHeight * unit) / 2f
        withTransform({
            translate(if (flip) size.width - dx else dx, dy)
            scale(if (flip) -unit else unit, unit, Offset.Zero)
        }) {
            ink.fill?.let { drawPath(path, it) }
            drawPath(path, ink.color, style = Stroke(ink.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private const val ARROW_DOWN = "M12 4v16M6 14l6 6 6-6"

@Composable
internal fun DownArrow() {
    SvgPath(ARROW_DOWN, Ink(Glass.Acc, 2.4f), width = 16f, height = 14f)
}
