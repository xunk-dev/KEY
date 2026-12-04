package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun AutoFixStatusCard(on: Boolean, onChange: (Boolean) -> Unit) {
    LookCard(Modifier.fillMaxWidth(), radius = 28.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArtStage(R.string.preview_cd_spell, on) { SpellArt() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = on, role = Role.Switch, onValueChange = onChange)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    SpaceText(stringResource(R.string.autofix_main_title), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
                    SpaceText(
                        text = stringResource(if (on) R.string.autofix_on else R.string.autofix_off),
                        style = SpaceTheme.typography.display.copy(fontWeight = FontWeight.Bold),
                    )
                }
                KeyToggle(on)
            }
        }
    }
}
