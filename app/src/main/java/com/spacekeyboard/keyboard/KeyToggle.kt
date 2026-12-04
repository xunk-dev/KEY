package com.spacekeyboard.keyboard

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceShapes
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val KeyWidth = 70.dp
private val KeyHeight = 40.dp
private val EdgeRest = 5.dp
private val EdgePressed = 2.dp

@Composable
fun KeyToggle(checked: Boolean) {
    val colors = SpaceTheme.colors
    val sink by animateDpAsState(if (checked) EdgeRest - EdgePressed else 0.dp, label = "keySink")
    val edge = if (checked) colors.primary.copy(alpha = 0.55f) else colors.outline
    val face = if (checked) colors.primaryContainer else colors.containerHigh
    val ink = if (checked) colors.primary else colors.onSurfaceVariant
    val label = if (checked) R.string.switch_key_on else R.string.switch_key_off
    Box(Modifier.size(KeyWidth, KeyHeight)) {
        Box(Modifier.fillMaxWidth().height(KeyHeight).clip(SpaceShapes.sm).background(edge))
        Box(
            modifier = Modifier
                .offset(y = sink)
                .fillMaxWidth()
                .height(KeyHeight - EdgeRest)
                .clip(SpaceShapes.sm)
                .background(face),
            contentAlignment = Alignment.Center,
        ) {
            SpaceText(stringResource(label), SpaceTheme.typography.label, color = ink)
        }
    }
}
