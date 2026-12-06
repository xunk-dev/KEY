package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.lookBackdrop
import com.spacekeyboard.keyboard.designsystem.theme.spaceMaxWidth
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.previewToolbarPx
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

private const val UNDONE_MS = 1400L

@Composable
internal fun CustomizeScreen(theme: ThemeController, layouts: LayoutController, emoji: EmojiController, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    AppTheme {
        val prefs = rememberLayoutSnapshot(layouts).prefs
        val context = LocalContext.current
        val memory = remember { CoachStore(context) }
        var tab by rememberSaveable { mutableStateOf(memory.lastCustomizeTab()) }
        LaunchedEffect(tab) { memory.saveCustomizeTab(tab) }
        var picked by remember { mutableStateOf(prefs.language) }
        var more by rememberSaveable { mutableStateOf<MoreSettings?>(null) }
        val language = picked.takeIf { it in prefs.languages } ?: prefs.language
        var historyTick by remember { mutableStateOf(0) }
        val undo = rememberPrefsUndo { historyTick++ }
        val depth = remember(historyTick) { undo.depth }
        var askReset by rememberSaveable { mutableStateOf(false) }
        var undone by remember { mutableStateOf(0) }
        LaunchedEffect(undone) {
            if (undone > 0) {
                delay(UNDONE_MS)
                undone = 0
            }
        }
        Column(Modifier.fillMaxSize().lookBackdrop().systemBarsPadding()) {
            CustomizeHeader(depth, undone > 0, { if (undo.undo()) undone++ }, { askReset = !askReset }, onBack)
            if (askReset) ResetAllStrip(
                onConfirm = { askReset = false; resetEverything(layouts::resetAll, theme::resetColors) },
                onCancel = { askReset = false },
            )
            CustomizeBody(tab, theme, layouts, language, { picked = it }, { more = it }, Modifier.weight(1f))
            CustomizeTabBar(tab, { tab = it })
            CustomizePreview(tab, theme, layouts, language)
        }
        more?.let { MoreSettingsSheet(it, layouts, emoji) { more = null } }
    }
}

@Composable
private fun CustomizeBody(
    tab: CustomizeTab,
    theme: ThemeController,
    layouts: LayoutController,
    language: String,
    onLanguage: (String) -> Unit,
    onMore: (MoreSettings) -> Unit,
    modifier: Modifier,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(tab) { scroll.scrollTo(0) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .spaceMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TabContent(tab, theme, layouts, language, onLanguage, onMore)
    }
}

@Composable
private fun TabContent(
    tab: CustomizeTab,
    theme: ThemeController,
    layouts: LayoutController,
    language: String,
    onLanguage: (String) -> Unit,
    onMore: (MoreSettings) -> Unit,
) {
    when (tab) {
        CustomizeTab.STYLE -> StyleTab(theme)
        CustomizeTab.COLORS -> ColorsTab(theme)
        CustomizeTab.TRAIL -> TrailTab(theme, layouts)
        CustomizeTab.SHAPE -> ShapeTab(theme, layouts)
        CustomizeTab.FONT -> FontTab(layouts)
        CustomizeTab.ORDER -> OrderTab(theme, layouts)
        CustomizeTab.KEYS -> KeysTab(layouts, language, onLanguage, onMore)
        CustomizeTab.TOOLS -> ToolsTab(layouts, onMore)
        CustomizeTab.TOUCH -> TouchTab(onMore)
        CustomizeTab.SOUND -> SoundTab(layouts, onMore)
        CustomizeTab.CLICKS -> ClicksTab(layouts, onMore)
    }
}

@Composable
private fun CustomizePreview(tab: CustomizeTab, theme: ThemeController, layouts: LayoutController, language: String) {
    val editing = tab == CustomizeTab.KEYS
    val arranging = tab == CustomizeTab.TOOLS
    val themeNow = rememberThemeSnapshot(theme)
    val layoutNow = rememberLayoutSnapshot(layouts)
    var held by remember { mutableStateOf(false) }
    val coach = rememberCoach(tab, layoutNow.prefs, held)
    val frozen = if (held && !editing && !arranging) defaultComparison(themeNow, layoutNow) else null
    val dim = (frozen?.second ?: layoutNow).prefs.dim
    CoachStrip(coach.tab, coach.active, coach.finish, coach.replay)
    Box(Modifier.fillMaxWidth().dimOverlay(dimOverlayAlpha(dim)).holdToCompare(!editing && !arranging) { held = it }) {
        key(editing, language) {
            KeyboardPreview(
                theme = theme,
                layouts = layouts,
                fixedLayoutId = if (editing) language else null,
                editing = editing,
                onSwap = { a, b -> layouts.swap(language, a, b) },
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                frozen = frozen,
                toolbar = true,
                toolbarEditable = arranging,
            )
        }
        val barPx = previewToolbarPx(layoutNow, LocalContext.current).toFloat()
        if (coach.active) CoachOverlay(coach.tab, barPx, coach.celebrate, coach.finish)
        else if (arranging) BarFlash(layoutNow.prefs.barLayout, barPx)
    }
}

@Composable
private fun ResetAllStrip(onConfirm: () -> Unit, onCancel: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SpaceTheme.colors.primaryContainer)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ConfirmReset(onConfirm, onCancel)
    }
}
