package com.spacekeyboard.keyboard.dock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.AppTheme
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
private fun DockPreviewFrame(selected: DockTab) {
    AppTheme {
        val palette = rememberDockPalette()
        val layer = rememberGraphicsLayer()
        val backdrop = remember(layer) { Backdrop(layer) }
        Row(
            modifier = Modifier.fillMaxWidth().background(SpaceTheme.colors.background).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(DockMetrics.BarGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyboardFab(palette, backdrop, { Offset.Zero }, {})
            DockBar(selected, {}, palette, backdrop, { Offset.Zero }, Modifier.weight(1f))
            CustomizeFab(palette, selected == DockTab.CUSTOMIZE, {})
        }
    }
}

@Preview(widthDp = 393, heightDp = 100, showBackground = true)
@Composable
private fun DockHomePreview() = DockPreviewFrame(DockTab.HOME)

@Preview(widthDp = 393, heightDp = 100, showBackground = true)
@Composable
private fun DockCustomizePreview() = DockPreviewFrame(DockTab.CUSTOMIZE)

@Preview(widthDp = 393, heightDp = 100, showBackground = true)
@Composable
private fun DockSettingsPreview() = DockPreviewFrame(DockTab.SETTINGS)
