package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.theme.KeyFinish
import com.spacekeyboard.keyboard.core.theme.ThemePalette
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.FinishSwatch
import com.spacekeyboard.keyboard.ime.finishSwatch
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

private val FINISH_TILE_WIDTH = 96.dp
private const val KEYS_PER_ROW = 4
private const val PREVIEW_ROWS = 2
private const val PREVIEW_HEIGHT_DP = 46

internal fun finishLabel(finish: KeyFinish): Int = when (finish) {
    KeyFinish.GLASS -> R.string.finish_glass
    KeyFinish.FLAT -> R.string.finish_flat
    KeyFinish.SOFT -> R.string.finish_soft
    KeyFinish.PAPER -> R.string.finish_paper
    KeyFinish.MECHANICAL -> R.string.finish_mechanical
    KeyFinish.NEON -> R.string.finish_neon
}

@Composable
internal fun FinishCard(theme: ThemeController, layouts: LayoutController) {
    val current = rememberLayoutSnapshot(layouts).prefs.keyFinish
    val palette = rememberThemeSnapshot(theme).palette
    CustomCard {
        CardHeader(stringResource(R.string.cz_finish_title), { layouts.setKeyFinish(KeyFinish.default) })
        TileStrip(KeyFinish.entries, FINISH_TILE_WIDTH) { finish ->
            FinishTile(finish, finish == current, palette) { layouts.setKeyFinish(finish) }
        }
    }
}

@Composable
private fun RowScope.FinishTile(finish: KeyFinish, selected: Boolean, palette: ThemePalette, onClick: () -> Unit) {
    val letter = finishSwatch(finish, palette, enter = false)
    val enter = finishSwatch(finish, palette, enter = true)
    ChoiceTile(selected, onClick) {
        Canvas(Modifier.fillMaxWidth().height(PREVIEW_HEIGHT_DP.dp)) {
            drawRect(Color(palette.background))
            drawKeys(letter, enter, palette)
        }
        SpaceText(
            stringResource(finishLabel(finish)),
            SpaceTheme.typography.label.copy(textAlign = TextAlign.Center),
            color = if (selected) SpaceTheme.colors.onSurface else SpaceTheme.colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

private fun DrawScope.drawKeys(letter: FinishSwatch, enter: FinishSwatch, palette: ThemePalette) {
    val gap = 4.dp.toPx()
    val pad = 5.dp.toPx()
    val keyW = (size.width - pad * 2 - gap * (KEYS_PER_ROW - 1)) / KEYS_PER_ROW
    val keyH = (size.height - pad * 2 - gap * (PREVIEW_ROWS - 1)) / PREVIEW_ROWS
    repeat(PREVIEW_ROWS) { row ->
        repeat(KEYS_PER_ROW) { col ->
            val last = row == PREVIEW_ROWS - 1 && col == KEYS_PER_ROW - 1
            val topLeft = Offset(pad + col * (keyW + gap), pad + row * (keyH + gap))
            drawKey(if (last) enter else letter, topLeft, Size(keyW, keyH), palette)
        }
    }
}

private fun DrawScope.drawKey(swatch: FinishSwatch, topLeft: Offset, keySize: Size, palette: ThemePalette) {
    val radius = if (swatch.pill) keySize.height / 2 else minOf(swatch.radiusDp.dp.toPx() * 0.5f, keySize.height / 2)
    val corner = CornerRadius(radius)
    if (swatch.shadow != 0) drawRoundRect(Color(swatch.shadow), topLeft + Offset(0f, 2.dp.toPx()), keySize, corner)
    if (swatch.halo) drawRoundRect(Color(palette.glow).copy(alpha = 0.35f), topLeft - Offset(1.5.dp.toPx(), 1.5.dp.toPx()), Size(keySize.width + 3.dp.toPx(), keySize.height + 3.dp.toPx()), CornerRadius(radius + 1.5.dp.toPx()))
    val from = swatch.gradientFrom
    if (from != null) {
        val brush = Brush.verticalGradient(listOf(Color(from), Color(swatch.fill)), topLeft.y, topLeft.y + keySize.height)
        drawRoundRect(brush, topLeft, keySize, corner)
    } else {
        drawRoundRect(Color(swatch.fill), topLeft, keySize, corner)
    }
    if (swatch.border != 0) drawRoundRect(Color(swatch.border), topLeft, keySize, corner, style = Stroke(1.dp.toPx()))
}
