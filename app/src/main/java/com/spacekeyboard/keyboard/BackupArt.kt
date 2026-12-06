package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView

private const val SLIDE_MS = 3600
private const val PHONE_ALPHA = 0.8f
private val PhoneWidth = 34.dp
private val PhoneHeight = 56.dp
private val FileWidth = 48.dp
private val FileHeight = 40.dp
private val TrackWidth = 120.dp
private val TrackHeight = 50.dp

@Composable
internal fun BackupArt(locked: Boolean) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            PhoneFrame()
            Box(Modifier.size(TrackWidth, TrackHeight), contentAlignment = Alignment.CenterStart) { SlidingFile(locked) }
            PhoneFrame()
        }
    }
}

@Composable
private fun SlidingFile(locked: Boolean) {
    val place by rememberMotion(SLIDE_MS, 0.5f, listOf(0 to 0f, 10 to 0f, 90 to 1f, 100 to 1f))
    val fade by rememberMotion(SLIDE_MS, 1f, listOf(0 to 0.3f, 10 to 0.3f, 35 to 1f, 65 to 1f, 90 to 0.3f, 100 to 0.3f))
    val travel = TrackWidth - FileWidth
    val glowing = if (locked) Modifier.glow() else Modifier
    Box(
        modifier = Modifier
            .graphicsLayer { translationX = place * travel.toPx(); alpha = fade }
            .then(glowing)
            .size(FileWidth, FileHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(Glass.Acc),
        contentAlignment = Alignment.Center,
    ) {
        SpaceIconView(if (locked) SpaceIcon.LOCK else SpaceIcon.FILE, Glass.OnAcc, size = 24.dp)
    }
}

@Composable
private fun PhoneFrame() {
    Box(
        modifier = Modifier
            .size(PhoneWidth, PhoneHeight)
            .alpha(PHONE_ALPHA)
            .border(2.dp, Glass.Mute, RoundedCornerShape(12.dp)),
    ) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp)
                .size(12.dp, 3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Glass.Mute),
        )
    }
}
