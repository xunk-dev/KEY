package com.spacekeyboard.keyboard

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.theme.lookBackdrop
import com.spacekeyboard.keyboard.designsystem.theme.spaceMaxWidth
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

@Composable
internal fun CustomizeScreen(theme: ThemeController, layouts: LayoutController, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    AppTheme {
        val prefs = rememberLayoutSnapshot(layouts).prefs
        var tab by rememberSaveable { mutableStateOf(CustomizeTab.STYLE) }
        var picked by remember { mutableStateOf(prefs.language) }
        var dragging by remember { mutableStateOf(false) }
        val language = picked.takeIf { it in prefs.languages } ?: prefs.language
        val canUndo = remember { mutableStateOf(false) }
        val undo = rememberPrefsUndo { canUndo.value = it }
        Column(Modifier.fillMaxSize().lookBackdrop().systemBarsPadding()) {
            CustomizeHeader(onBack, canUndo.value) { undo.undo() }
            CustomizeBody(tab, theme, layouts, language, { picked = it }, dragging, { dragging = it }, Modifier.weight(1f))
            CustomizeTabBar(tab) { tab = it }
            CustomizePreview(tab == CustomizeTab.KEYS, theme, layouts, language)
        }
    }
}

@Composable
private fun CustomizeBody(
    tab: CustomizeTab,
    theme: ThemeController,
    layouts: LayoutController,
    language: String,
    onLanguage: (String) -> Unit,
    dragging: Boolean,
    onDragging: (Boolean) -> Unit,
    modifier: Modifier,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(tab) { scroll.scrollTo(0) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scroll, enabled = !dragging)
            .spaceMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TabContent(tab, theme, layouts, language, onLanguage, onDragging)
    }
}

@Composable
private fun TabContent(
    tab: CustomizeTab,
    theme: ThemeController,
    layouts: LayoutController,
    language: String,
    onLanguage: (String) -> Unit,
    onDragging: (Boolean) -> Unit,
) {
    when (tab) {
        CustomizeTab.STYLE -> StyleTab(theme)
        CustomizeTab.COLORS -> ColorsTab(theme)
        CustomizeTab.TRAIL -> TrailTab(theme, layouts)
        CustomizeTab.SHAPE -> ShapeTab(theme, layouts)
        CustomizeTab.FONT -> FontTab(layouts)
        CustomizeTab.ORDER -> OrderTab(theme, layouts)
        CustomizeTab.KEYS -> KeysTab(layouts, language, onLanguage)
        CustomizeTab.TOOLS -> ToolsTab(layouts, onDragging)
        CustomizeTab.TOUCH -> TouchTab(layouts)
        CustomizeTab.SOUND -> SoundTab(layouts)
        CustomizeTab.CLICKS -> ClicksTab(layouts)
    }
}

@Composable
private fun CustomizePreview(editing: Boolean, theme: ThemeController, layouts: LayoutController, language: String) {
    val themeNow = rememberThemeSnapshot(theme)
    val layoutNow = rememberLayoutSnapshot(layouts)
    var held by remember { mutableStateOf(false) }
    val frozen = if (held && !editing) defaultComparison(themeNow, layoutNow) else null
    val dim = (frozen?.second ?: layoutNow).prefs.dim
    Box(Modifier.fillMaxWidth().dimOverlay(dimOverlayAlpha(dim)).holdToCompare(!editing) { held = it }) {
        key(editing, language) {
            KeyboardPreview(
                theme = theme,
                layouts = layouts,
                fixedLayoutId = if (editing) language else null,
                editing = editing,
                onSwap = { a, b -> layouts.swap(language, a, b) },
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                frozen = frozen,
            )
        }
    }
}
