package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val TileRadius = 12.dp

@Composable
internal fun AutoFixTile(icon: SpaceIcon, size: Dp = 40.dp) {
    val colors = SpaceTheme.colors
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(TileRadius)).background(colors.primaryContainer).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(icon, colors.primary, size = 22.dp)
    }
}

@Composable
internal fun AutoFixDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(SpaceTheme.colors.divider))
}
