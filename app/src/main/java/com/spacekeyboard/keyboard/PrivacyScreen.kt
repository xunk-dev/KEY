package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val notes = listOf(
    R.string.privacy_typing,
    R.string.privacy_passwords,
    R.string.privacy_network,
    R.string.privacy_voice,
    R.string.privacy_auto_language,
    R.string.privacy_apps,
    R.string.privacy_app_suggestions,
    R.string.privacy_offers,
    R.string.privacy_shake,
    R.string.privacy_backup,
    R.string.privacy_delete,
)

@Composable
internal fun PrivacyNotesSheet(onClose: () -> Unit) {
    GlassSheet(R.string.settings_group_privacy, onClose) {
        PrivacyCard(radius = 24.dp, padding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                notes.forEach { BasicText(stringResource(it), style = SpaceTheme.typography.body.copy(color = Glass.Fg, fontSize = GlassType.RowTitle)) }
            }
        }
    }
}
