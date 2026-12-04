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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.dock.LocalDockInset

private const val OFF_ALPHA = 0.4f

@Composable
internal fun SelectionBar(count: Int, onDelete: () -> Unit) {
    val colors = SpaceTheme.colors
    val tone = colors.error
    val enabled = count > 0
    Column(Modifier.fillMaxWidth().background(colors.surface)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.divider))
        Box(Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .alpha(if (enabled) 1f else OFF_ALPHA)
                    .clip(CircleShape)
                    .background(tone.copy(alpha = 0.16f))
                    .border(1.dp, tone.copy(alpha = 0.4f), CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onDelete)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpaceIconView(SpaceIcon.TRASH, tone, size = 20.dp)
                SpaceText(stringResource(R.string.delete_selected_action, count), SpaceTheme.typography.titleSmall, color = tone)
            }
        }
    }
}

@Composable
internal fun UndoToast(text: String, onUndo: () -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(22.dp)
    val lift = LocalDockInset.current.coerceAtLeast(16.dp)
    Box(Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = lift)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.containerHigh)
                .border(1.dp, colors.outline, shape)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceText(text, SpaceTheme.typography.body, Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onUndo)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                SpaceText(stringResource(R.string.undo_action), SpaceTheme.typography.titleSmall, color = colors.primary)
            }
        }
    }
}
