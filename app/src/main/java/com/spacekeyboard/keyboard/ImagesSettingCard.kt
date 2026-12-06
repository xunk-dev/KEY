package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon

@Composable
internal fun ImagesSettingCard(enabled: Boolean, onChange: (Boolean) -> Unit) {
    val note = if (enabled) R.string.images_suggest_on else R.string.images_suggest_off
    LookCard(Modifier.fillMaxWidth(), radius = 24.dp) {
        ToggleRow(SpaceIcon.CLIPBOARD, stringResource(R.string.typing_image_suggestions), stringResource(note), enabled, onChange)
    }
}
