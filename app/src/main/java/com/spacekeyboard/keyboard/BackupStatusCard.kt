package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun BackupStatusCard(locked: Boolean, message: Int, onExport: () -> Unit) {
    LookCard(Modifier.fillMaxWidth(), radius = 22.dp) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ArtStage(R.string.backup_art_cd, height = 104.dp) { BackupArt(locked) }
            if (message != 0) MessageLine(message)
            PrimaryAction(stringResource(R.string.backup_export), SpaceIcon.SAVE, onExport, height = 48.dp)
        }
    }
}

@Composable
private fun MessageLine(message: Int) {
    val colors = SpaceTheme.colors
    SpaceText(
        text = stringResource(message),
        style = SpaceTheme.typography.bodySmall,
        modifier = Modifier.padding(horizontal = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
        color = if (BackupView.isError(message)) colors.error else colors.primary,
    )
}
