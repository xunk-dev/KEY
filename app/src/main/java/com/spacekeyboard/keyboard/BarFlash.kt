package com.spacekeyboard.keyboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun BoxScope.BarFlash(change: Any?, barPx: Float) {
    val glow = remember { Animatable(0f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(change) {
        if (first[0]) {
            first[0] = false
            return@LaunchedEffect
        }
        glow.snapTo(1f)
        glow.animateTo(0f, tween(FLASH_MS))
    }
    val accent = SpaceTheme.colors.primary
    Spacer(
        Modifier.matchParentSize().drawBehind {
            val a = glow.value
            if (a > 0f) {
                val radius = CornerRadius(12.dp.toPx())
                drawRoundRect(accent.copy(alpha = 0.22f * a), size = Size(size.width, barPx), cornerRadius = radius)
                drawRoundRect(accent.copy(alpha = a), size = Size(size.width, barPx), cornerRadius = radius, style = Stroke(2.5.dp.toPx()))
            }
        },
    )
}

private const val FLASH_MS = 900
