package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.core.sound.ClickSoundChoice
import com.spacekeyboard.keyboard.core.sound.ClickSoundStore
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun ClickPresetGrid(store: ClickSoundStore, choice: ClickSoundChoice, presets: List<ClickPreset>, onPicked: () -> Unit) {
    val context = LocalContext.current
    TileGrid(presets, 2) { preset ->
        val label = stringResource(preset.label)
        PresetTile(label, stringResource(preset.note), choice.custom && choice.name == label) {
            if (installPreset(context, store, preset)) onPicked()
        }
    }
}

@Composable
private fun RowScope.PresetTile(name: String, note: String, selected: Boolean, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else SpaceTheme.look.field)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PresetDot(selected)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            SpaceText(name, SpaceTheme.typography.label, maxLines = 1)
            SpaceText(note, SpaceTheme.typography.bodySmall.copy(fontSize = 10.sp), color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun PresetDot(selected: Boolean) {
    val colors = SpaceTheme.colors
    val ring = if (selected) colors.primary else colors.outline
    Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(colors.primary))
    }
}
