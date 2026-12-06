package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.decorate.DecorStyle
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView

private const val SAMPLE_MAX = 10
private const val TRANSLATE_WIDTH = 200
private const val CLIP_WIDTH = 190
private const val BAR_HOT_ALPHA = 0.7f
private const val BAR_ALPHA = 0.55f

private fun artSample(text: String): String {
    val count = text.codePointCount(0, text.length)
    return if (count <= SAMPLE_MAX) text else text.substring(0, text.offsetByCodePoints(0, SAMPLE_MAX))
}

@Composable
internal fun DecorStage(sample: String, styles: List<DecorStyle>, active: String?) {
    val cut = remember(sample) { artSample(sample) }
    val style = styles.firstOrNull { it.id == active } ?: styles.firstOrNull()
    LookCard(Modifier.fillMaxWidth(), radius = 28.dp) {
        Box(Modifier.padding(12.dp)) {
            ArtStage(R.string.preview_cd_decor) { DecorArt(cut, style?.apply(cut) ?: cut) }
        }
    }
}

@Composable
private fun DecorArt(plain: String, styled: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        PvText(plain, 17f, color = Glass.Mute)
        DownArrow()
        PvText(styled, 22f, Modifier.glow(), Glass.Acc, FontWeight.SemiBold)
    }
}

@Composable
internal fun TranslateArt() {
    Column(Modifier.width(TRANSLATE_WIDTH.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        TextPill(stringResource(R.string.preview_translate_from), 17f, Glass.Fill2, Glass.Fg, 14f, 14f, 6f, Modifier.align(Alignment.Start), FontFamily.SansSerif)
        Box(Modifier.align(Alignment.CenterHorizontally)) { DownArrow() }
        TextPill(stringResource(R.string.preview_translate_to), 17f, Glass.Acc, Glass.OnAcc, 14f, 14f, 6f, Modifier.align(Alignment.End).glow())
    }
}

@Composable
internal fun ClipArt() {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        ClipLine(0.7f, SpaceIcon.PIN, true)
        ClipLine(0.5f, SpaceIcon.LOCK, false)
        ClipLine(0.85f, null, false)
    }
}

@Composable
private fun ClipLine(fraction: Float, mark: SpaceIcon?, hot: Boolean) {
    val ink = if (hot) Glass.OnAcc else Glass.Mute
    val frame = Modifier.width(CLIP_WIDTH.dp)
    Pill(if (hot) Glass.Acc else Glass.Fill2, 10f, 12f, 6f, if (hot) frame.glow() else frame) {
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(ink.copy(alpha = if (hot) BAR_HOT_ALPHA else BAR_ALPHA)),
            )
        }
        if (mark != null) SpaceIconView(mark, ink, size = 12.dp) else Box(Modifier.size(12.dp))
    }
}
