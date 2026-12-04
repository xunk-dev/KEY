package com.spacekeyboard.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import kotlin.math.roundToInt

private const val CYCLE_MS = 6000
private const val LIT_SCALE = 1.1f
private val TileSize = 46.dp
private val HeroSize = 58.dp
private val Kinds = listOf(SpaceIcon.IMAGES, SpaceIcon.FILTER_GIF, SpaceIcon.FILTER_STICKER)

@Composable
internal fun ImagesArt(filled: Boolean) {
    if (filled) PickArt() else EmptyArt()
}

@Composable
private fun PickArt() {
    val phase by rememberMotion(CYCLE_MS, 1f, listOf(0 to 0f, 33 to 0f, 34 to 1f, 66 to 1f, 67 to 2f, 100 to 2f), stepped = true)
    val lit = phase.roundToInt().coerceIn(0, Kinds.lastIndex)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Kinds.forEachIndexed { index, icon -> KindTile(icon, index == lit) }
        }
        DownArrow()
        PickedBubble(Kinds[lit])
    }
}

@Composable
private fun KindTile(icon: SpaceIcon, lit: Boolean) {
    val scale by animateFloatAsState(if (lit) LIT_SCALE else 1f, label = "imagesTile")
    val glowing = if (lit) Modifier.glow() else Modifier
    Box(
        modifier = Modifier
            .size(TileSize)
            .then(glowing)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(14.dp))
            .background(if (lit) Glass.Acc else Glass.Fill2),
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(icon, if (lit) Glass.OnAcc else Glass.Mute, size = 22.dp)
    }
}

@Composable
private fun PickedBubble(icon: SpaceIcon) {
    Pill(Glass.Fill2, 14f, 0f, 0f, Modifier.size(104.dp, 40.dp)) {
        Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Glass.Acc), contentAlignment = Alignment.Center) {
            SpaceIconView(icon, Glass.OnAcc, size = 16.dp)
        }
    }
}

@Composable
private fun EmptyArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(TileSize).dashed(Glass.Mute, 14.dp))
        Box(
            modifier = Modifier.size(HeroSize).rise().glow().clip(RoundedCornerShape(16.dp)).background(Glass.Acc),
            contentAlignment = Alignment.Center,
        ) { SpaceIconView(SpaceIcon.ADD, Glass.OnAcc, size = 26.dp) }
        Box(Modifier.size(TileSize).dashed(Glass.Mute, 14.dp))
    }
}

internal fun Modifier.dashed(color: Color, radius: Dp): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))),
    )
}
