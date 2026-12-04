package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.core.layout.ArabicStyle
import com.spacekeyboard.keyboard.core.layout.KeyAction
import com.spacekeyboard.keyboard.core.layout.KeySpec
import com.spacekeyboard.keyboard.core.layout.LayoutRepository
import com.spacekeyboard.keyboard.core.layout.LayoutSpec
import com.spacekeyboard.keyboard.core.theme.ThemePalette
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LabelTypefaces
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

private const val STYLES_PER_ROW = 2

@Composable
internal fun OrderTab(theme: ThemeController, layouts: LayoutController) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    val palette = rememberThemeSnapshot(theme).palette
    val context = LocalContext.current
    val repository = remember(context) { LayoutRepository(context) }
    val typefaces = remember(context) { LabelTypefaces(context) }
    val family = remember(prefs.label) { FontFamily(typefaces.resolve(prefs.label)) }
    CustomCard {
        CardHeader(stringResource(R.string.section_arabic_style), { layouts.setArabicStyle(ArabicStyle.ELEVEN) })
        Hint(R.string.arabic_style_hint)
        TileGrid(ArabicStyle.entries, STYLES_PER_ROW) { style ->
            ChoiceTile(style == prefs.arabicStyle, { layouts.setArabicStyle(style) }) {
                MiniKeyboard(remember(style) { repository.base("ar", style) }, palette, family)
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SpaceText(stringResource(style.labelRes), SpaceTheme.typography.label, Modifier.weight(1f), maxLines = 1)
                    Radio(style == prefs.arabicStyle)
                }
            }
        }
    }
}

@Composable
private fun Radio(selected: Boolean) {
    val colors = SpaceTheme.colors
    val ring = if (selected) colors.primary else colors.outline
    Box(Modifier.size(18.dp).clip(CircleShape).border(2.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        if (selected) Box(Modifier.size(8.dp).clip(CircleShape).background(colors.primary))
    }
}

@Composable
private fun MiniKeyboard(spec: LayoutSpec, palette: ThemePalette, family: FontFamily) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(7.dp)).background(Color(palette.background)).padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            spec.rows.forEach { row ->
                Row(Modifier.fillMaxWidth().height(18.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    row.forEach { key -> MiniKey(key, palette, family, Modifier.weight(key.weight).fillMaxHeight()) }
                }
            }
        }
    }
}

@Composable
private fun MiniKey(key: KeySpec, palette: ThemePalette, family: FontFamily, modifier: Modifier) {
    val enter = key.action == KeyAction.ENTER
    val fill = if (enter) palette.glow else palette.keyFill
    val ink = if (enter) palette.background else palette.keyText
    val text = when {
        key.action == KeyAction.SPACE -> ""
        key.pair -> key.letters.joinToString(" ")
        else -> key.label
    }
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier.clip(shape).background(Color(fill)).border(1.dp, Color(if (enter) palette.glow else palette.border).copy(alpha = 0.4f), shape),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text,
            style = TextStyle(fontSize = 9.sp, fontFamily = family, color = Color(ink), textAlign = TextAlign.Center),
            maxLines = 1,
            softWrap = false,
        )
    }
}
