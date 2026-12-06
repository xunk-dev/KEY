package com.spacekeyboard.keyboard.dock

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.a11y.spaceSelectable
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val IconLift = 8.dp
private val LabelRise = 8.dp
private val LabelBottom = 4.dp
private const val ICON_POP = 0.05f
private const val LABEL_DELAY = 0.25f

@Composable
internal fun RowScope.DockTabItem(tab: DockTab, selected: Boolean, palette: DockPalette, onClick: () -> Unit) {
    val label = stringResource(tab.label)
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(DockMetrics.SpringDamping, DockMetrics.SpringStiffness),
        label = "dockTab",
    )
    val tint = lerp(palette.idle, palette.selected, progress.coerceIn(0f, 1f))
    val vector = remember(tab) { dockIcon(tab) }
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .spaceSelectable(selected, Role.Tab, onClick),
    ) {
        Image(
            imageVector = vector,
            contentDescription = label,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier
                .align(Alignment.Center)
                .size(DockMetrics.TabIconSize)
                .graphicsLayer {
                    translationY = -IconLift.toPx() * progress
                    scaleX = 1f + ICON_POP * progress
                    scaleY = scaleX
                },
        )
        TabLabel(label, progress, tint, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TabLabel(label: String, progress: Float, tint: Color, modifier: Modifier) {
    val reveal = progress.coerceIn(0f, 1f)
    val fade = ((reveal - LABEL_DELAY) / (1f - LABEL_DELAY)).coerceIn(0f, 1f)
    SpaceText(
        text = label,
        style = SpaceTheme.typography.label.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold),
        color = tint,
        maxLines = 1,
        modifier = modifier
            .padding(bottom = LabelBottom)
            .clearAndSetSemantics {}
            .graphicsLayer {
                alpha = fade
                translationY = (1f - progress) * LabelRise.toPx()
            },
    )
}
