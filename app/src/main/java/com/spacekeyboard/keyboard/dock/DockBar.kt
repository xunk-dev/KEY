package com.spacekeyboard.keyboard.dock

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.spacekeyboard.keyboard.R

private val BarTabs = DockTab.entries.filter { it != DockTab.CUSTOMIZE }

@Composable
internal fun DockBar(
    selected: DockTab,
    onSelect: (DockTab) -> Unit,
    palette: DockPalette,
    backdrop: Backdrop,
    hostOrigin: () -> Offset,
    modifier: Modifier = Modifier,
) {
    val navLabel = stringResource(R.string.dock_navigation)
    DockGlass(
        palette = palette,
        backdrop = backdrop,
        hostOrigin = hostOrigin,
        modifier = modifier.height(DockMetrics.DockHeight).semantics { contentDescription = navLabel },
    ) {
        val index = BarTabs.indexOf(selected)
        Row(Modifier.fillMaxSize().padding(DockMetrics.DockPadding).liquidIndicator(index, BarTabs.size, palette).selectableGroup()) {
            BarTabs.forEach { tab -> DockTabItem(tab, tab == selected, palette) { onSelect(tab) } }
        }
    }
}
