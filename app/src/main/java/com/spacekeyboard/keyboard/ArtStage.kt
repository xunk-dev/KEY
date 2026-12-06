package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val ART_SCALE = 1.3f
private const val ART_OFF_ALPHA = 0.3f

@Composable
internal fun ArtStage(description: Int, on: Boolean = true, height: Dp = 120.dp, art: @Composable () -> Unit) {
    val label = stringResource(description)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(Glass.Dim)
            .clearAndSetSemantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .wrapContentSize(unbounded = true)
                .graphicsLayer { scaleX = ART_SCALE; scaleY = ART_SCALE; alpha = if (on) 1f else ART_OFF_ALPHA },
        ) { art() }
    }
}
