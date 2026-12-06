package com.spacekeyboard.keyboard.ime

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.layout.PanelMode
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutTile
import com.spacekeyboard.keyboard.core.toolbar.BarArrangement
import com.spacekeyboard.keyboard.core.toolbar.BarSlots
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

private const val COLUMNS = 4
private val CellHeight = 64.dp
private val CellGap = 8.dp
private val CellShape = RoundedCornerShape(12.dp)

@Composable
fun BarToolPicker(layouts: LayoutController) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    val bar = remember(prefs.barLayout, prefs.languages) { prefs.bar() }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(CellGap)) {
        val full = bar.movableCount >= BarSlots.MAX_MOVABLE
        SpaceText(
            if (full) stringResource(R.string.bar_picker_full, bar.movableCount, BarSlots.MAX_MOVABLE)
            else stringResource(R.string.bar_picker_count, bar.movableCount, BarSlots.MAX_MOVABLE),
            SpaceTheme.typography.label,
            color = if (full) SpaceTheme.colors.primary else SpaceTheme.colors.onSurfaceVariant,
        )
        ShortcutTile.entries.chunked(COLUMNS).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                row.forEach { PickerCell(it, bar, prefs.mode, layouts, Modifier.weight(1f)) }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PickerCell(tile: ShortcutTile, bar: BarArrangement, mode: PanelMode, layouts: LayoutController, modifier: Modifier) {
    val colors = SpaceTheme.colors
    val on = tile.id in bar.all
    val enabled = on || bar.canBring(tile.id)
    val ink = if (on) colors.primary else colors.onSurface
    val flip = { layouts.setBar(if (on) bar.sendOff(tile.id) else bar.bring(tile.id)) }
    Column(
        modifier = modifier
            .height(CellHeight)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CellShape)
            .background(if (on) colors.primaryContainer else SpaceTheme.look.field, CellShape)
            .border(if (on) 2.dp else 1.dp, if (on) colors.primary else colors.outline, CellShape)
            .toggleable(value = on, enabled = enabled, role = Role.Switch) { flip() }
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ToolbarIcon(tile.glyph(mode), ink)
        SpaceText(tile.title(), SpaceTheme.typography.label.copy(textAlign = TextAlign.Center), Modifier.fillMaxWidth(), ink, 1, TextOverflow.Ellipsis)
    }
}
