package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val CardRadius = 26.dp

@Composable
internal fun ClipStatusCard(on: Boolean, onChange: (Boolean) -> Unit) {
    val colors = SpaceTheme.colors
    LookCard(Modifier.fillMaxWidth(), radius = CardRadius) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArtStage(R.string.preview_cd_clip, on) { ClipArt() }
            Column(Modifier.padding(horizontal = 6.dp)) {
                SpaceText(stringResource(R.string.clipboard_history_label), SpaceTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(if (on) colors.success else colors.onSurfaceVariant, CircleShape))
                    SpaceText(
                        text = stringResource(if (on) R.string.clipboard_state_on else R.string.clipboard_state_off),
                        style = SpaceTheme.typography.display.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            StatusButton(on) { onChange(!on) }
        }
    }
}

@Composable
private fun StatusButton(on: Boolean, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val paint = if (on) {
        Modifier.background(glassFill()).border(1.dp, glassEdge(), CircleShape)
    } else {
        Modifier.background(look.primary)
    }
    val ink = if (on) colors.onSurface else look.onPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .then(paint)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(if (on) SpaceIcon.PAUSE else SpaceIcon.PLAY, ink, size = 18.dp)
        SpaceText(
            text = stringResource(if (on) R.string.clipboard_btn_stop else R.string.clipboard_btn_start),
            style = SpaceTheme.typography.titleSmall,
            color = ink,
        )
    }
}
