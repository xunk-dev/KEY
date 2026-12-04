package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceButton
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun ClipWipeButton(onWipe: () -> Unit) {
    WipeAction(R.string.clipboard_wipe, R.string.clipboard_wipe_ask, R.string.clipboard_wipe_yes, R.string.clipboard_wipe_no, onWipe)
}

@Composable
internal fun WipeAction(label: Int, ask: Int, yes: Int, no: Int, onWipe: () -> Unit) {
    var asking by remember { mutableStateOf(false) }
    if (!asking) {
        DangerPill(label, SpaceIcon.TRASH, filled = false) { asking = true }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SpaceText(stringResource(ask), SpaceTheme.typography.body)
        DangerPill(yes, SpaceIcon.TRASH, filled = true) { asking = false; onWipe() }
        SpaceButton(stringResource(no), { asking = false })
    }
}

@Composable
private fun DangerPill(label: Int, icon: SpaceIcon, filled: Boolean, onClick: () -> Unit) {
    val tone = SpaceTheme.colors.error
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(if (filled) tone.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, tone.copy(alpha = 0.4f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(icon, tone, size = 20.dp)
        SpaceText(stringResource(label), SpaceTheme.typography.titleSmall, color = tone)
    }
}
