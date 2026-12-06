package com.spacekeyboard.keyboard.ime

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.layout.LayoutCatalog
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutTile
import com.spacekeyboard.keyboard.core.theme.KeyStyle
import com.spacekeyboard.keyboard.core.toolbar.BarArrangement
import com.spacekeyboard.keyboard.core.toolbar.BarSlots
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.theme.SpaceThemeMode
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.LayoutSnapshot
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeController
import com.spacekeyboard.keyboard.ime.theme.ThemeSnapshot
import com.spacekeyboard.keyboard.ime.theme.rememberThemeSnapshot

fun previewToolbarPx(layout: LayoutSnapshot, context: Context): Int =
    toolbarPx(layout, context.resources.displayMetrics.density, context.resources.displayMetrics.heightPixels)

@Composable
fun ToolbarPreview(
    theme: ThemeController,
    layouts: LayoutController,
    editable: Boolean,
    frozen: Pair<ThemeSnapshot, LayoutSnapshot>? = null,
) {
    SpaceTheme(mode = SpaceThemeMode.Dark, steadyPress = true) {
        val themeNow = frozen?.first ?: rememberThemeSnapshot(theme)
        val layoutNow = frozen?.second ?: rememberLayoutSnapshot(layouts)
        val look = ButtonLook(themeNow.palette, KeyStyle.of(themeNow.choice.theme), layoutNow.prefs.feedback.vibrate)
        val metrics = LocalContext.current.resources.displayMetrics
        val base = LocalDensity.current
        val height = with(base) { toolbarPx(layoutNow, metrics.density, metrics.heightPixels).toDp() }
        val scale = toolbarScale(layoutNow, metrics.density, metrics.heightPixels)
        Box(Modifier.fillMaxWidth().height(height)) {
            CompositionLocalProvider(LocalDensity provides Density(base.density * scale, base.fontScale)) {
                Box(Modifier.fillMaxSize().toolsFrame(look)) {
                    PreviewRow(layouts, layoutNow, look, editable)
                }
            }
        }
    }
}

@Composable
private fun PreviewRow(layouts: LayoutController, layout: LayoutSnapshot, look: ButtonLook, editable: Boolean) {
    val prefs = layout.prefs
    val bar = remember(prefs.barLayout, prefs.languages) { prefs.bar() }
    val buttons = previewButtons(bar, layout)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ToolbarBar(bar, buttons, false, look, layouts::setBar, Modifier.fillMaxSize().padding(horizontal = 10.dp), editable) {}
    }
}

@Composable
private fun previewButtons(bar: BarArrangement, layout: LayoutSnapshot): Map<String, BarButton> {
    val mode = layout.prefs.mode
    val switch = stringResource(R.string.toolbar_switch_keyboard)
    val tools = stringResource(R.string.toolbar_shortcuts)
    val inert = {}
    return buildMap {
        put(BarSlots.TOOLS, BarButton(SpaceIcon.TOOLS, "", tools, false, true, inert))
        bar.all.mapNotNull { ShortcutTile.byId(it) }.forEach { tile ->
            put(tile.id, BarButton(tile.glyph(mode), "", tile.title(), false, true, inert))
        }
        put(BarSlots.GLOBE, BarButton(SpaceIcon.LANGUAGE, "", switch, false, true, inert))
        layout.prefs.languages.forEach { id ->
            val on = id == layout.language
            put(BarSlots.language(id), BarButton(null, LayoutCatalog.short(id), LayoutCatalog.title(id), on, true, inert))
        }
    }
}
