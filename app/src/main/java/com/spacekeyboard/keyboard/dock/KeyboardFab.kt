package com.spacekeyboard.keyboard.dock

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.R
import com.spacekeyboard.keyboard.designsystem.haptics.SpaceHaptic
import com.spacekeyboard.keyboard.designsystem.haptics.rememberSpaceHaptics

private const val PRESSED_SCALE = 0.9f

@Composable
private fun Modifier.dockPress(label: String, onOpen: () -> Unit): Modifier {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, spring(0.5f, 600f), label = "dockPress")
    val haptics = rememberSpaceHaptics()
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .pointerInput(onOpen) {
            detectTapGestures(
                onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                onTap = { haptics.perform(SpaceHaptic.Tap); onOpen() },
            )
        }
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = label
            onClick { onOpen(); true }
        }
}

@Composable
internal fun KeyboardFab(
    palette: DockPalette,
    backdrop: Backdrop,
    hostOrigin: () -> Offset,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.dock_keyboard_try)
    val icon = remember { tryIcon() }
    DockGlass(
        palette = palette,
        backdrop = backdrop,
        hostOrigin = hostOrigin,
        modifier = modifier.size(DockMetrics.CircleSize).dockPress(label, onOpen),
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(palette.selected),
            modifier = Modifier.align(Alignment.Center).size(DockMetrics.CircleIconSize),
        )
    }
}

@Composable
internal fun CustomizeFab(
    palette: DockPalette,
    active: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(DockTab.CUSTOMIZE.label)
    val icon = remember { customizeCircleIcon() }
    val aurora = Brush.linearGradient(0f to palette.auroraStart, 0.55f to palette.auroraMid, 1f to palette.auroraEnd)
    val ring = if (active) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.35f)
    Box(
        modifier = modifier
            .size(DockMetrics.CircleSize)
            .dockPress(label, onOpen)
            .drawBehind { drawFabGlow(palette.glow) }
            .clip(CircleShape)
            .background(aurora)
            .drawBehind { drawFabRelief() }
            .border(if (active) 2.dp else 1.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(DockMetrics.CircleIconSize),
        )
    }
}

private fun DrawScope.drawFabRelief() {
    drawCircle(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.45f),
            0.1f to Color.Transparent,
        ),
    )
}

private fun DrawScope.drawFabGlow(glow: Color) {
    val radius = size.minDimension * 0.9f
    drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), center, radius), radius, center)
}
