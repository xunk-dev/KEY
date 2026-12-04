package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val GRID = 24f

internal enum class TranslateGlyph(val data: String) {
    PHONE("M9.5 2.5h5A2.5 2.5 0 0 1 17 5v14a2.5 2.5 0 0 1-2.5 2.5h-5A2.5 2.5 0 0 1 7 19V5a2.5 2.5 0 0 1 2.5-2.5ZM11 18.5h2"),
    SPARKLE("M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8z"),
    DOWNLOAD("M12 4v11M7.5 10.5L12 15l4.5-4.5M5 19h14"),
    RETRY("M20 12a8 8 0 1 1-2.6-5.9M20 4v5h-5"),
    INFO("M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0ZM12 11v5M12 8h.01"),
    TRASH_SMALL("M4 7h16M9 7V4.5h6V7M6.5 7l1 13h9l1-13"),
}

@Composable
internal fun TranslateGlyphView(
    glyph: TranslateGlyph,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    pen: Float = 1.75f,
) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.data).toPath() }
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / GRID
        withTransform({ scale(unit, unit, Offset.Zero) }) {
            drawPath(path, tint, style = Stroke(width = pen, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
