package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val CHECK = "M5 12.5l4.5 4.5L19 7"
private const val RING_START = 30
private val GlideDots = listOf(
    20f to 16f, 50f to 16f, 80f to 16f, 110f to 16f, 130f to 16f,
    35f to 42f, 65f to 42f, 95f to 42f, 125f to 42f,
    50f to 66f, 80f to 66f, 110f to 66f,
)

@Composable
internal fun DspArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            PvText(stringResource(R.string.preview_hello), 15f)
            repeat(2) { Box(Modifier.size(14.dp, 6.dp).clip(RoundedCornerShape(3.dp)).background(Glass.Mute)) }
        }
        DownArrow()
        Row(verticalAlignment = Alignment.CenterVertically) {
            PvText(stringResource(R.string.preview_hello), 15f)
            PvText(stringResource(R.string.preview_period), 24f, Modifier.glow(), Glass.Acc, FontWeight.Bold)
        }
    }
}

@Composable
internal fun CapArt() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PvText(stringResource(R.string.preview_cap_first), 15f, family = FontFamily.SansSerif)
                PvText(stringResource(R.string.preview_cap_low), 15f, color = Glass.Mute, family = FontFamily.SansSerif)
            }
            DownArrow()
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PvText(stringResource(R.string.preview_cap_first), 15f, family = FontFamily.SansSerif)
                Row {
                    PvText(stringResource(R.string.preview_cap_up), 15f, Modifier.glow(), Glass.Acc, FontWeight.Bold, FontFamily.SansSerif)
                    PvText(stringResource(R.string.preview_cap_rest), 15f, family = FontFamily.SansSerif)
                }
            }
        }
    }
}

private fun Modifier.wavyUnderline(color: Color): Modifier = drawWithContent {
    drawContent()
    val base = size.height - 1.dp.toPx()
    val step = 2.dp.toPx()
    val swing = 1.2.dp.toPx()
    val path = Path().apply {
        moveTo(0f, base)
        var x = 0f
        var up = true
        while (x < size.width) {
            x += step
            lineTo(x, base + if (up) -swing else swing)
            up = !up
        }
    }
    drawPath(path, color, style = Stroke(1.dp.toPx()))
}

@Composable
internal fun SpellArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        PvText(stringResource(R.string.preview_spell_wrong), 17f, Modifier.wavyUnderline(SpaceTheme.colors.error))
        DownArrow()
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            PvText(stringResource(R.string.preview_spell_right), 17f)
            SvgPath(CHECK, Ink(SpaceTheme.colors.success, 3f), 16f)
        }
    }
}

@Composable
internal fun ConvArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        PvText(stringResource(R.string.preview_conv_from), 20f, weight = FontWeight.SemiBold, family = FontFamily.SansSerif)
        DownArrow()
        PvText(stringResource(R.string.preview_conv_to), 20f, Modifier.glow(), Glass.Acc, FontWeight.SemiBold)
    }
}

@Composable
private fun Letter(text: String, hot: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(36.dp, 44.dp).clip(RoundedCornerShape(10.dp)).background(if (hot) Glass.Acc else Glass.Fill2),
        contentAlignment = Alignment.Center,
    ) {
        PvText(text, 17f, color = if (hot) Glass.OnAcc else Glass.Fg, weight = if (hot) FontWeight.Bold else null)
    }
}

@Composable
internal fun AssistArt() {
    Box {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Letter(stringResource(R.string.preview_assist_a), false)
            Letter(stringResource(R.string.preview_assist_b), true, Modifier.glow())
            Letter(stringResource(R.string.preview_assist_c), false)
        }
        Box(Modifier.align(Alignment.TopStart).offset(RING_START.dp, 20.dp).size(16.dp).border(2.dp, Glass.Fg, CircleShape))
    }
}

@Composable
internal fun GlideArt() {
    val trail = rememberTrail()
    val density = LocalDensity.current.density
    val path = remember(density) { glidePath(density) }
    Canvas(Modifier.size(150.dp, 76.dp)) {
        GlideDots.forEach { (x, y) -> drawCircle(Glass.Mute, 4.dp.toPx(), Offset(x.dp.toPx(), y.dp.toPx())) }
        val dash = 200.dp.toPx()
        drawPath(
            path = path,
            color = Glass.Acc,
            style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), trail.value.dp.toPx())),
        )
    }
}

private fun glidePath(d: Float): Path = Path().apply {
    moveTo(126f * d, 42f * d)
    cubicTo(110f * d, 20f * d, 100f * d, 20f * d, 82f * d, 40f * d)
    cubicTo(64f * d, 60f * d, 60f * d, 66f * d, 50f * d, 66f * d)
    cubicTo(40f * d, 66f * d, 36f * d, 50f * d, 20f * d, 16f * d)
}
