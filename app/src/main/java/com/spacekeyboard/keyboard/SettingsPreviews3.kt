package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView

private const val SWAP = "M7 8h11l-3-3M17 16H6l3 3"
private const val BACK = "M15 6l-6 6 6 6"
private const val SIDE_BARS = "M20 30v20M11 26v28M72 30v20M81 26v28"
private const val SPEAKER = "M14 26v16h12l16 12V14L26 26H14Z"
private const val NEAR_WAVE = "M52 25a12 12 0 0 1 0 18"
private const val FAR_WAVE = "M60 16a24 24 0 0 1 0 36"
private const val WAVE_DELAY = 350
private const val SIN_160 = 0.342f
private const val COS_160 = 0.94f
private const val PHONE_BODY = "M38 6h16a8 8 0 0 1 8 8v52a8 8 0 0 1-8 8H38a8 8 0 0 1-8-8V14a8 8 0 0 1 8-8Z"
private const val PHONE_SHAKE = "M14 4h12a8 8 0 0 1 8 8v40a8 8 0 0 1-8 8H14a8 8 0 0 1-8-8V12a8 8 0 0 1 8-8ZM15 12h10"

@Composable
internal fun LangArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        TextPill(stringResource(R.string.preview_lang_from), 17f, Glass.Fill2, Glass.Fg, 12f, 14f, 8f, family = FontFamily.SansSerif)
        SvgPath(SWAP, Ink(Glass.Acc, 2.2f), 22f, Modifier.glow())
        TextPill(stringResource(R.string.preview_lang_to), 17f, Glass.Acc, Glass.OnAcc, 12f, 14f, 8f)
    }
}

@Composable
internal fun RemArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard(stringResource(R.string.preview_app_messages), stringResource(R.string.preview_rem_arabic), 11f, 10f, 13f)
        AppCard(stringResource(R.string.preview_rem_work), stringResource(R.string.preview_rem_latin), 11f, 10f, 13f, FontFamily.SansSerif)
    }
}

@Composable
internal fun ArzArt() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TextPill(stringResource(R.string.preview_arz_from), 14f, Glass.Fill2, Glass.Fg, 12f, 12f, 4f, family = FontFamily.SansSerif)
        DownArrow()
        TextPill(stringResource(R.string.preview_arz_to), 17f, Glass.Acc, Glass.OnAcc, 12f, 14f, 4f)
    }
}

private val KEY_SHAPE = RoundedCornerShape(10.dp)

@Composable
private fun KeyCap(latin: String, arabic: String, pressed: Boolean) {
    Box(Modifier.size(42.dp, 52.dp).offset(y = if (pressed) 3.dp else 0.dp)) {
        Box(
            Modifier
                .offset(y = if (pressed) 1.dp else 4.dp)
                .size(42.dp, 48.dp)
                .clip(KEY_SHAPE)
                .background(if (pressed) Glass.Acc2 else Glass.Edge),
        )
        Box(
            modifier = Modifier
                .size(42.dp, 48.dp)
                .clip(KEY_SHAPE)
                .background(if (pressed) Glass.Acc else Glass.Fill2)
                .border(1.dp, if (pressed) Glass.Acc else Glass.Line, KEY_SHAPE),
            contentAlignment = Alignment.Center,
        ) {
            PvText(latin, 10f, Modifier.align(Alignment.TopStart).offset(6.dp, 4.dp), color = if (pressed) Glass.Mark else Glass.Mute)
            PvText(arabic, 22f, Modifier.offset(y = 6.dp), color = if (pressed) Glass.OnAcc else Glass.Fg)
        }
    }
}

@Composable
internal fun HwArt() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.offset(y = (-2).dp)) {
            KeyCap("Q", "ض", false)
            KeyCap("W", "ص", true)
            KeyCap("E", "ث", false)
        }
    }
}

@Composable
internal fun VibArt() {
    Box(Modifier.buzz().size(84.dp, 76.dp)) {
        SvgPath(PHONE_BODY, Ink(Glass.Fg, 2.4f, Glass.Fill2), 84f, height = 76f, view = 92f, viewHeight = 84f)
        SvgPath(SIDE_BARS, Ink(Glass.Acc, 3.2f), 84f, height = 76f, view = 92f, viewHeight = 84f)
    }
}

@Composable
internal fun SndArt() {
    Box(Modifier.size(84.dp, 68.dp)) {
        SvgPath(SPEAKER, Ink(Glass.Fg, 2.4f, Glass.Fill2), 84f, height = 68f, view = 84f, viewHeight = 68f)
        SvgPath(NEAR_WAVE, Ink(Glass.Acc, 3.2f), 84f, Modifier.wave(), height = 68f, view = 84f, viewHeight = 68f)
        SvgPath(FAR_WAVE, Ink(Glass.Acc, 3.2f), 84f, Modifier.wave(WAVE_DELAY), height = 68f, view = 84f, viewHeight = 68f)
    }
}

private fun Modifier.angledFill(from: Color, to: Color): Modifier = drawBehind {
    val direction = Offset(SIN_160, COS_160)
    val span = size.width * SIN_160 + size.height * COS_160
    val brush = Brush.linearGradient(listOf(from, to), center - direction * (span / 2f), center + direction * (span / 2f))
    drawRect(brush)
}

@Composable
internal fun BubbleArt() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.size(60.dp, 76.dp)) {
            Box(
                modifier = Modifier
                    .offset(8.dp, 0.dp)
                    .pop()
                    .size(44.dp, 50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .angledFill(Glass.Acc, Glass.Acc2),
                contentAlignment = Alignment.Center,
            ) { PvText(stringResource(R.string.preview_bubble), 26f, color = Glass.OnAcc, weight = FontWeight.Bold) }
            Box(
                modifier = Modifier
                    .offset(10.dp, 44.dp)
                    .size(40.dp, 32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Glass.Fill2)
                    .border(1.dp, Glass.Line, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) { PvText(stringResource(R.string.preview_bubble), 16f) }
        }
    }
}

@Composable
internal fun ShakeArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.tilt().size(40.dp, 64.dp)) {
            SvgPath(PHONE_SHAKE, Ink(Glass.Fg, 2.4f, Glass.Fill2), 40f, height = 64f, view = 40f, viewHeight = 64f)
        }
        SvgPath(BACK, Ink(Glass.Acc, 2.4f), 18f, mirror = true)
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Glass.Acc), contentAlignment = Alignment.Center) {
            SpaceIconView(SpaceIcon.CALCULATOR, Glass.OnAcc, size = 24.dp)
        }
    }
}
