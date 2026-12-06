package com.spacekeyboard.keyboard.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

private val OrbPink = Color(0xFFDB2777)
private val OrbViolet = Color(0xFF7C3AED)
private val OrbBlue = Color(0xFF2563EB)
private const val ORB_ALPHA = 0.5f

@Composable
fun Modifier.lookBackdrop(): Modifier {
    val look = SpaceTheme.look
    val base = this.background(look.canvas)
    if (!look.orbs) return base
    return base.drawBehind {
        orb(OrbPink, Offset(95.dp.toPx(), 75.dp.toPx()), 240.dp.toPx())
        orb(OrbViolet, Offset(size.width - 30.dp.toPx(), 580.dp.toPx()), 240.dp.toPx())
        orb(OrbBlue, Offset(110.dp.toPx(), size.height - 40.dp.toPx()), 220.dp.toPx())
    }
}

private fun DrawScope.orb(color: Color, center: Offset, radius: Float) {
    val brush = Brush.radialGradient(colors = listOf(color.copy(alpha = ORB_ALPHA), Color.Transparent), center = center, radius = radius)
    drawCircle(brush = brush, radius = radius, center = center)
}
