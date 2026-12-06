package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.core.layout.LabelFont
import com.spacekeyboard.keyboard.core.layout.LabelStyle
import com.spacekeyboard.keyboard.core.layout.Limits
import com.spacekeyboard.keyboard.core.layout.PanelMode
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LabelTypefaces
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController

private val FONT_TILE_WIDTH = 92.dp
private const val DEFAULT_PERCENT = 100
private const val DEFAULT_ONE_HAND = 80
private const val DEFAULT_SPLIT_GAP = 16

@Composable
internal fun ShapeTab(theme: ThemeController, layouts: LayoutController) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PanelMode.selectable.forEach { mode ->
            ChoiceTile(mode == prefs.mode, { layouts.setMode(mode) }, Modifier.heightIn(min = 64.dp)) {
                val ink = if (mode == prefs.mode) SpaceTheme.colors.primary else SpaceTheme.colors.onSurface
                SpaceIconView(modeIcon(mode), ink, size = 22.dp)
                SpaceText(stringResource(mode.labelRes), SpaceTheme.typography.label.copy(textAlign = TextAlign.Center))
            }
        }
    }
    CustomCard {
        CardHeader(stringResource(R.string.cz_dimensions), { resetDimensions(layouts) })
        ValueSlider(stringResource(R.string.key_size), prefs.keySizePercent, Limits.KEY_MIN, Limits.KEY_MAX, layouts::setKeySize)
        ValueSlider(stringResource(R.string.panel_height), prefs.heightPercent, Limits.HEIGHT_MIN, Limits.HEIGHT_MAX, layouts::setHeight)
        ModeSliders(prefs, layouts)
    }
    FinishCard(theme, layouts)
    MoreToggle(stringResource(R.string.cz_dim_title) + " · " + stringResource(R.string.cz_reset_all_title)) {
        DimCard(layouts)
        ResetAllCard(theme, layouts)
    }
}

private fun modeIcon(mode: PanelMode): SpaceIcon = when (mode) {
    PanelMode.NORMAL -> SpaceIcon.MODE_NORMAL
    PanelMode.ONE_HAND_RIGHT -> SpaceIcon.MODE_ONE_RIGHT
    PanelMode.ONE_HAND_LEFT -> SpaceIcon.MODE_ONE_LEFT
    PanelMode.SPLIT -> SpaceIcon.MODE_SPLIT
    PanelMode.FLOAT -> SpaceIcon.FLOAT
}

@Composable
internal fun FontTab(layouts: LayoutController) {
    val style = rememberLayoutSnapshot(layouts).prefs.label
    val context = LocalContext.current
    val typefaces = remember(context) { LabelTypefaces(context) }
    TileStrip(LabelFont.entries, FONT_TILE_WIDTH) { font ->
        val family = remember(font) { FontFamily(typefaces.resolve(LabelStyle(font = font))) }
        ChoiceTile(font == style.font, { layouts.setFont(font) }, Modifier.heightIn(min = 64.dp)) {
            SpaceText(
                stringResource(R.string.cz_font_sample),
                SpaceTheme.typography.title.copy(fontFamily = family, fontSize = 24.sp, textAlign = TextAlign.Center),
                maxLines = 1,
            )
            SpaceText(
                stringResource(font.labelRes),
                SpaceTheme.typography.label.copy(textAlign = TextAlign.Center),
                color = SpaceTheme.colors.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
    CustomCard {
        CardHeader(stringResource(R.string.cz_letters), { resetFont(layouts) }, help = R.string.cz_font_note)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SquareToggle("B", stringResource(R.string.label_bold), style.bold, SpaceTheme.typography.title.copy(fontWeight = FontWeight.Bold), layouts::setBold)
            SquareToggle("I", stringResource(R.string.label_italic), style.italic, SpaceTheme.typography.title.copy(fontStyle = FontStyle.Italic), layouts::setItalic)
            GlyphSlider(stringResource(R.string.label_size), style.scalePercent, Limits.LABEL_MIN, Limits.LABEL_MAX, layouts::setLabelScale)
        }
    }
}

private fun resetFont(layouts: LayoutController) {
    layouts.setFont(LabelFont.PLEX)
    layouts.setBold(false)
    layouts.setItalic(false)
    layouts.setLabelScale(Limits.LABEL_DEFAULT)
}

private fun resetDimensions(layouts: LayoutController) {
    layouts.setKeySize(DEFAULT_PERCENT)
    layouts.setHeight(DEFAULT_PERCENT)
    layouts.setOneHand(DEFAULT_ONE_HAND)
    layouts.setSplitGap(DEFAULT_SPLIT_GAP)
    layouts.setFloatWidth(Limits.FLOAT_WIDTH_DEFAULT)
}
