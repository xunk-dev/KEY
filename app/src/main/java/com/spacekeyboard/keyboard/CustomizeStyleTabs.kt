package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.theme.ThemeCatalog
import com.spacekeyboard.keyboard.core.theme.ThemeDef
import com.spacekeyboard.keyboard.core.theme.ThemePalette
import com.spacekeyboard.keyboard.core.theme.ThemeResolver
import com.spacekeyboard.keyboard.core.theme.ThemeSlot
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot
import java.util.Locale

private const val THEMES_PER_ROW = 4
private const val SWATCHES_PER_ROW = 8
private val SWATCHES = listOf(
    0xFF7AA8FF, 0xFFE879C8, 0xFFFFD27A, 0xFF5EEAD4, 0xFFA78BFA, 0xFFFB7185, 0xFF34D399, 0xFFFFFFFF,
    0xFF38BDF8, 0xFFF97316, 0xFFFACC15, 0xFF84CC16, 0xFFC084FC, 0xFFF43F5E, 0xFF94A3B8, 0xFF1B2130,
).map { it.toInt() }

@Composable
internal fun StyleTab(theme: ThemeController) {
    val choice = rememberThemeSnapshot(theme).choice
    TileGrid(ThemeCatalog.all, THEMES_PER_ROW) { ThemeTile(it, it.id == choice.themeId, theme::select) }
    WallpaperSection(theme)
    CustomCard {
        SwitchRow(stringResource(R.string.themes_follow_system), choice.followSystem, theme::setFollowSystem)
        SwitchRow(stringResource(R.string.animated_backgrounds), choice.animated, theme::setAnimated)
        Hint(R.string.themes_follow_note)
    }
}

@Composable
internal fun ColorsTab(theme: ThemeController) {
    val snapshot = rememberThemeSnapshot(theme)
    var slot by remember { mutableStateOf(ThemeSlot.GLOW) }
    val requested = snapshot.choice.requested()
    SlotTabs(slot, requested) { slot = it }
    CustomCard {
        CardHeader(stringResource(slotName(slot)), theme::resetColors)
        key(slot) { HexRow(requested[slot]) { theme.setColor(slot, it) } }
        ColorSliders(requested[slot]) { theme.setColor(slot, it) }
        Swatches { theme.setColor(slot, it) }
    }
    if (snapshot.palette.adjusted) Notice(R.string.colors_adjusted)
}

private fun slotName(slot: ThemeSlot): Int = when (slot) {
    ThemeSlot.BACKGROUND -> R.string.slot_background
    ThemeSlot.KEYS -> R.string.slot_keys
    ThemeSlot.GLOW -> R.string.slot_glow
    ThemeSlot.BORDER -> R.string.slot_border
}

@Composable
private fun RowScope.ThemeTile(theme: ThemeDef, selected: Boolean, onSelect: (String) -> Unit) {
    val palette = ThemeResolver.resolve(theme.colors)
    val shape = RoundedCornerShape(14.dp)
    val name = stringResource(theme.nameRes)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(72.dp)
            .clip(shape)
            .background(Color(palette.background))
            .border(if (selected) 2.dp else 1.dp, Color(palette.glow).copy(alpha = if (selected) 1f else 0.4f), shape)
            .selectable(selected = selected, role = Role.RadioButton) { onSelect(theme.id) }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MiniMarks(palette)
            SpaceText(name, SpaceTheme.typography.label.copy(textAlign = TextAlign.Center), color = Color(palette.label), maxLines = 1)
        }
        if (selected) CheckBadge(palette, Modifier.align(Alignment.TopEnd).padding(3.dp))
    }
}

@Composable
private fun CheckBadge(palette: ThemePalette, modifier: Modifier) {
    Box(modifier.size(16.dp).clip(CircleShape).background(Color(palette.glow)), contentAlignment = Alignment.Center) {
        SpaceIconView(SpaceIcon.CHECK, Color(palette.background), size = 11.dp)
    }
}

@Composable
private fun MiniMarks(palette: ThemePalette) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
        repeat(2) { MarkRow(palette, List(5) { 1f }) }
        MarkRow(palette, listOf(1.6f, 4f), Color(palette.glow))
    }
}

@Composable
private fun MarkRow(palette: ThemePalette, weights: List<Float>, tail: Color? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
        weights.forEach { Mark(Modifier.weight(it), Color(palette.keyFill), Color(palette.border).copy(alpha = 0.35f)) }
        if (tail != null) Mark(Modifier.weight(1f), tail, tail)
    }
}

@Composable
private fun Mark(modifier: Modifier, fill: Color, edge: Color) {
    val shape = RoundedCornerShape(2.5.dp)
    Box(modifier.height(9.dp).clip(shape).background(fill).border(1.dp, edge, shape))
}

@Composable
private fun Swatches(onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SWATCHES.chunked(SWATCHES_PER_ROW).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                group.forEach { Swatch(it, onPick) }
            }
        }
    }
}

@Composable
private fun Swatch(argb: Int, onPick: (Int) -> Unit) {
    val hex = String.format(Locale.ROOT, "#%06X", argb and 0xFFFFFF)
    val label = stringResource(R.string.cz_preset_cd, hex)
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(argb))
            .border(2.dp, SpaceTheme.colors.outline, CircleShape)
            .clickable(role = Role.Button, onClickLabel = label) { onPick(argb) }
            .semantics { contentDescription = label },
    )
}
