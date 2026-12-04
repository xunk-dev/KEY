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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val DoneGradient = Brush.horizontalGradient(listOf(Color(0xFFE879C8), Color(0xFF7AA8FF)))
private val DoneInk = Color(0xFF1C1038)
private const val DISABLED_ALPHA = 0.38f

@Composable
internal fun CustomizeHeader(onBack: () -> Unit, canUndo: Boolean, onUndo: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassBackButton(onBack)
        SpaceText(
            text = stringResource(R.string.customize_title),
            style = SpaceTheme.typography.title,
            modifier = Modifier.weight(1f).semantics { heading() },
            maxLines = 1,
        )
        UndoButton(canUndo, onUndo)
        DoneButton(onBack)
    }
}

@Composable
private fun UndoButton(enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(R.string.cz_undo_cd)
    val ink = SpaceTheme.colors.onSurface.copy(alpha = if (enabled) 1f else DISABLED_ALPHA)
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
        SpaceIconView(SpaceIcon.UNDO, ink, size = 20.dp)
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
