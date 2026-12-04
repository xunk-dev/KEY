package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun MoreEntry() {
    var open by remember { mutableStateOf(false) }
    PrivacyCard(radius = 24.dp, padding = 0.dp, gap = 0.dp) {
        EntryRow(SpaceIcon.MORE, R.string.privacy_more, { open = true })
    }
    if (open) MoreSheet { open = false }
}

@Composable
private fun MoreSheet(onClose: () -> Unit) {
    val context = LocalContext.current
    var restored by remember { mutableStateOf(false) }
    GlassSheet(R.string.privacy_more, onClose) {
        PrivacyCard(radius = 24.dp, padding = 0.dp, gap = 0.dp) {
            ConfirmRow(SpaceIcon.SET_FEATURES, ForgetApps)
            RowDivider()
            ConfirmRow(SpaceIcon.AUTOMATION, ClearMacros)
            RowDivider()
            EntryRow(SpaceIcon.UNDO, R.string.typing_restore_blocked, { restoreBlockedSuggestions(context); restored = true }) {
                if (restored) SpaceIconView(SpaceIcon.CHECK, Glass.Acc, size = 20.dp)
            }
        }
    }
}

@Composable
private fun ConfirmRow(icon: SpaceIcon, item: ClearItem) {
    val context = LocalContext.current
    var asking by remember { mutableStateOf(false) }
    EntryRow(icon, item.label, { asking = !asking })
    if (!asking) return
    Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicText(stringResource(R.string.settings_clear_ask), style = SpaceTheme.typography.body.copy(color = Glass.Fg))
        DangerButton(R.string.settings_clear_yes, true, true) { asking = false; item.run(context) }
        GlassButton(stringResource(R.string.settings_clear_no), false) { asking = false }
    }
}

@Composable
private fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Glass.Line))
}

@Composable
private fun EntryRow(
    icon: SpaceIcon,
    label: Int,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = { SpaceIconView(SpaceIcon.CHEVRON, Glass.Mute, size = 20.dp) },
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EntryTile(icon)
        BasicText(
            text = stringResource(label),
            modifier = Modifier.weight(1f),
            style = SpaceTheme.typography.body.copy(color = Glass.Fg, fontSize = 16.sp, fontWeight = FontWeight.Medium),
        )
        trailing()
    }
}

@Composable
private fun EntryTile(icon: SpaceIcon) {
    Box(
        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(Glass.Acc2.copy(alpha = 0.32f)),
        contentAlignment = Alignment.Center,
    ) { SpaceIconView(icon, Glass.Acc, size = 22.dp) }
}
