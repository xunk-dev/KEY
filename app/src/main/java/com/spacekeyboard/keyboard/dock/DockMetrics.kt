package com.spacekeyboard.keyboard.dock

import androidx.compose.ui.unit.dp

internal object DockMetrics {
    val DockHeight = 56.dp
    val DockBorder = 1.dp
    val DockPadding = 4.dp
    val CircleSize = 48.dp
    val BarGap = 8.dp
    val BarSideMargin = 16.dp
    val BarBottomMargin = 8.dp
    val FabLabelRise = 12.dp
    val ContentReserve = BarBottomMargin + DockHeight + 12.dp + FabLabelRise
    val BlurRadius = 18.dp
    val TabIconSize = 24.dp
    val CircleIconSize = 24.dp
    const val SpringDamping = 0.46f
    const val SpringStiffness = 300f
}
