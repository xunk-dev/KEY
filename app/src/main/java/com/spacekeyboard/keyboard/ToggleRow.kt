package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun ToggleRow(
    icon: SpaceIcon,
    title: String,
    note: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = if (compact) 56.dp else 60.dp)
            .padding(horizontal = if (compact) 14.dp else 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AutoFixTile(icon, size = if (compact) 36.dp else 40.dp)
        Column(Modifier.weight(1f).padding(vertical = if (compact) 4.dp else 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceText(title, SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium))
            SpaceText(note, SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
        }
        KeyToggle(checked)
    }
}
