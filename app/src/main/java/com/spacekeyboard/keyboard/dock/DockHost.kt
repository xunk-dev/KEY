package com.spacekeyboard.keyboard.dock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.R
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.AppTheme
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y

@Composable
internal fun DockHost(
    selected: DockTab,
    dockVisible: Boolean,
    onSelect: (DockTab) -> Unit,
    content: @Composable () -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val backdrop = remember(layer) { Backdrop(layer) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var hidden by remember { mutableStateOf(false) }
    val hide = remember { { value: Boolean -> hidden = value } }
    val showing = dockVisible && !hidden
    val keyboardUp = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val reserve by animateDpAsState(
        targetValue = if (showing && !keyboardUp) DockMetrics.ContentReserve else 0.dp,
        label = "dockReserve",
    )
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        val sampled = showing && !keyboardUp && !sheetOpen && blurSupported && !LocalSystemA11y.current.reduceTransparency
        Box(Modifier.fillMaxSize().recordBackdrop(backdrop, sampled)) {
            CompositionLocalProvider(LocalDockInset provides reserve, LocalDockHide provides hide) { content() }
        }
        AppTheme {
            DockOverlay(selected, showing && !keyboardUp && !sheetOpen, onSelect, backdrop, { origin }) { sheetOpen = true }
            TrySheet(sheetOpen) { sheetOpen = false }
        }
    }
}

@Composable
private fun BoxScope.DockOverlay(
    selected: DockTab,
    visible: Boolean,
    onSelect: (DockTab) -> Unit,
    backdrop: Backdrop,
    origin: () -> Offset,
    onTryKeyboard: () -> Unit,
) {
    val palette = rememberDockPalette()
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
        enter = slideInVertically(spring(0.8f, 400f)) { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = DockMetrics.BarSideMargin, end = DockMetrics.BarSideMargin, bottom = DockMetrics.BarBottomMargin),
            horizontalArrangement = Arrangement.spacedBy(DockMetrics.BarGap),
            verticalAlignment = Alignment.Top,
        ) {
            LabeledFab(stringResource(R.string.dock_try_short), palette) { KeyboardFab(palette, backdrop, origin, onTryKeyboard) }
            DockBar(selected, onSelect, palette, backdrop, origin, Modifier.weight(1f))
            LabeledFab(stringResource(DockTab.CUSTOMIZE.label), palette) {
                CustomizeFab(palette, selected == DockTab.CUSTOMIZE, { onSelect(DockTab.CUSTOMIZE) })
            }
        }
    }
}

@Composable
private fun LabeledFab(label: String, palette: DockPalette, fab: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(top = (DockMetrics.DockHeight - DockMetrics.CircleSize) / 2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        fab()
        SpaceText(
            label,
            SpaceTheme.typography.label.copy(fontSize = 11.sp, textAlign = TextAlign.Center),
            Modifier.padding(top = 3.dp),
            palette.idle,
            1,
        )
    }
}
