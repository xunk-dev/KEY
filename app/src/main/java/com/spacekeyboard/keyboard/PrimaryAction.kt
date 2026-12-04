package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val DIM_ALPHA = 0.4f

@Composable
internal fun PrimaryAction(text: String, icon: SpaceIcon, onClick: () -> Unit, enabled: Boolean = true, dim: Boolean = !enabled, height: Dp = 52.dp) {
    val look = SpaceTheme.look
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (dim) DIM_ALPHA else 1f)
            .clip(CircleShape)
            .background(look.primary)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(icon, look.onPrimary, size = 20.dp)
        SpaceText(text, SpaceTheme.typography.titleSmall, color = look.onPrimary)
    }
}
