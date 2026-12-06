package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.a11y.LocalSystemA11y
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.lookBackdrop
import com.spacekeyboard.keyboard.designsystem.theme.spaceMaxWidth
import com.spacekeyboard.keyboard.dock.LocalDockInset
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

private val HeaderGuess = 72.dp
private const val SHOW_NEAR_TOP = 24
private const val HIDE_AFTER = 80
private const val SCROLL_STEP = 6
private const val HEADER_MS = 250

@Composable
internal fun SettingsScreen(
    layouts: LayoutController,
    emoji: EmojiController,
    open: Int,
    onOpenGroup: (Int) -> Unit,
    onOpen: (Screen) -> Unit,
    onBack: () -> Unit,
) {
    AppTheme {
        var query by rememberSaveable { mutableStateOf("") }
        var focused by remember { mutableStateOf(false) }
        val search = SearchBarState(query, { query = it }, focused, { focused = it }, remember { FocusRequester() })
        val env = SettingsEnv(rememberLayoutSnapshot(layouts).prefs, layouts, emoji, onOpen)
        val groups = settingGroups(env)
        val shown = filterGroups(LocalContext.current, groups, query)
        val searching = query.isNotBlank()
        val current = groups.getOrNull(open)?.takeIf { !searching }
        BackHandler { if (current != null) onOpenGroup(-1) else onBack() }
        val scroll = key(open) { rememberScrollState() }
        val hidden = rememberHeaderHidden(scroll, focused || searching)
        ReleaseFocusOnScroll(scroll, query)
        var header by remember { mutableStateOf(HeaderGuess) }
        val density = LocalDensity.current
        Box(Modifier.fillMaxSize().lookBackdrop().systemBarsPadding().spaceMaxWidth().clipToBounds()) {
            if (current != null) {
                GroupDetailBody(current, scroll, header)
                GroupHeader(current, { onOpenGroup(-1) }, hidden, Modifier.onSizeChanged { header = with(density) { it.height.toDp() } })
            } else {
                if (searching) SettingsBody(shown, query, scroll, header)
                else GroupListBody(groups, scroll, header) { onOpenGroup(it) }
                SettingsHeader(
                    search = search,
                    count = shown.sumOf { it.items.size },
                    onBack = onBack,
                    hidden = hidden,
                    modifier = Modifier.onSizeChanged { header = with(density) { it.height.toDp() } },
                )
            }
        }
    }
}

@Composable
internal fun Modifier.slideAway(hidden: Boolean): Modifier {
    val calm = LocalSystemA11y.current.reduceMotion
    val spec = if (calm) snap<Float>() else tween<Float>(HEADER_MS)
    val progress by animateFloatAsState(if (hidden) 1f else 0f, spec, label = "settingsHeaderSlide")
    return graphicsLayer { translationY = -progress * (size.height + 16.dp.toPx()) }
}

@Composable
private fun rememberHeaderHidden(scroll: ScrollState, busy: Boolean): Boolean {
    var hidden by remember { mutableStateOf(false) }
    val busyNow by rememberUpdatedState(busy)
    val unit = LocalDensity.current.density
    LaunchedEffect(busy) { if (busy) hidden = false }
    LaunchedEffect(scroll) {
        var last = 0
        snapshotFlow { scroll.value }.collect { y ->
            val up = y < last - SCROLL_STEP * unit
            val down = y > last + SCROLL_STEP * unit
            if (y < SHOW_NEAR_TOP * unit || up) hidden = false
            else if (down && y > HIDE_AFTER * unit && !busyNow) hidden = true
            last = y
        }
    }
    return hidden && !busy
}

@Composable
private fun ReleaseFocusOnScroll(scroll: ScrollState, query: String) {
    val focus = LocalFocusManager.current
    val empty by rememberUpdatedState(query.isBlank())
    LaunchedEffect(scroll) {
        snapshotFlow { scroll.isScrollInProgress }.collect { if (it && empty) focus.clearFocus() }
    }
}

@Composable
private fun SettingsBody(shown: List<ShownGroup>, query: String, scroll: ScrollState, header: Dp) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = header + 6.dp, bottom = LocalDockInset.current + 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        shown.forEach { entry ->
            key(entry.group.title) { SettingsSection(entry, query) }
        }
        if (shown.isEmpty()) {
            BasicText(
                text = stringResource(R.string.search_empty),
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 20.dp),
                style = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurfaceVariant, textAlign = TextAlign.Center),
            )
        }
    }
}

@Composable
private fun SettingsSection(shown: ShownGroup, query: String) {
    val title: ItemTitle = { item -> highlight(stringResource(item.label), query) }
    if (shown.group.plain) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionHeader(shown.group)
            shown.items.forEach { item -> key(item.label) { SettingItemView(item, title(item)) } }
        }
        return
    }
    GlassCard(Modifier.fillMaxWidth()) {
        SectionHeader(shown.group)
        PlainItems(shown.items, if (shown.group.cards) TileInset else 0.dp, title)
    }
}
