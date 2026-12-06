package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val DoneGradient = Brush.horizontalGradient(listOf(Color(0xFFE879C8), Color(0xFF7AA8FF)))
private val DoneInk = Color(0xFF1C1038)
private const val DISABLED_ALPHA = 0.38f

@Composable
internal fun CustomizeHeader(depth: Int, undone: Boolean, onUndo: () -> Unit, onReset: () -> Unit, onDone: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceText(
            text = stringResource(if (undone) R.string.cz_undone else R.string.customize_title),
            style = SpaceTheme.typography.title,
            color = if (undone) SpaceTheme.colors.primary else SpaceTheme.colors.onSurface,
            modifier = Modifier.weight(1f).semantics {
                heading()
                if (undone) liveRegion = LiveRegionMode.Polite
            },
            maxLines = 1,
        )
        HeaderIconButton(SpaceIcon.BROOM, stringResource(R.string.cz_reset_all_title), true, 0, onReset)
        HeaderIconButton(SpaceIcon.UNDO, stringResource(R.string.cz_undo_cd), depth > 0, depth, onUndo)
        DoneButton(onDone)
    }
}

@Composable
private fun HeaderIconButton(icon: SpaceIcon, label: String, enabled: Boolean, badge: Int, onClick: () -> Unit) {
    val ink = SpaceTheme.colors.onSurface.copy(alpha = if (enabled) 1f else DISABLED_ALPHA)
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(glassFill())
                .border(1.dp, glassEdge(), CircleShape)
                .semantics { contentDescription = label }
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            SpaceIconView(icon, ink, size = 20.dp)
        }
        if (badge > 0) {
            Box(
                Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(SpaceTheme.colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                SpaceText(badge.toString(), SpaceTheme.typography.label.copy(fontSize = 10.sp), color = SpaceTheme.colors.onPrimary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun DoneButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(DoneGradient)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(SpaceIcon.CHECK, DoneInk, size = 18.dp)
        SpaceText(stringResource(R.string.customize_done), SpaceTheme.typography.label, color = DoneInk)
    }
}
