package com.spacekeyboard.keyboard.ime

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.spacekeyboard.keyboard.core.layout.PanelMode
import com.spacekeyboard.keyboard.core.layout.ToolbarItem
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutTile
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon

internal fun ShortcutTile.glyph(mode: PanelMode): SpaceIcon = when (this) {
    ShortcutTile.MODE -> mode.icon()
    ShortcutTile.THEME -> ToolbarItem.THEME.glyph()
    ShortcutTile.DECORATE -> ToolbarItem.DECORATE.glyph()
    ShortcutTile.EDIT -> ToolbarItem.EDIT.glyph()
    ShortcutTile.RESIZE -> ToolbarItem.RESIZE.glyph()
    ShortcutTile.FLOAT -> SpaceIcon.FLOAT
    ShortcutTile.DIM -> SpaceIcon.MOON
    ShortcutTile.CALCULATOR -> SpaceIcon.CALCULATOR
    ShortcutTile.INCOGNITO -> ToolbarItem.INCOGNITO.glyph()
    ShortcutTile.SETTINGS -> ToolbarItem.SETTINGS.glyph()
    ShortcutTile.EMOJI -> ToolbarItem.EMOJI.glyph()
    ShortcutTile.CLIPBOARD -> ToolbarItem.CLIPBOARD.glyph()
    ShortcutTile.TRANSLATE -> ToolbarItem.TRANSLATE.glyph()
    ShortcutTile.AUTOMATION -> SpaceIcon.AUTOMATION
    ShortcutTile.TEXT -> SpaceIcon.SHORTCUTS
}

@Composable
internal fun ShortcutTile.title(): String = stringResource(
    when (this) {
        ShortcutTile.MODE -> ToolbarItem.MODE.labelRes
        ShortcutTile.THEME -> ToolbarItem.THEME.labelRes
        ShortcutTile.DECORATE -> ToolbarItem.DECORATE.labelRes
        ShortcutTile.EDIT -> ToolbarItem.EDIT.labelRes
        ShortcutTile.RESIZE -> ToolbarItem.RESIZE.labelRes
        ShortcutTile.FLOAT -> R.string.toolbar_float
        ShortcutTile.DIM -> R.string.toolbar_dim
        ShortcutTile.CALCULATOR -> R.string.toolbar_calculator
        ShortcutTile.INCOGNITO -> ToolbarItem.INCOGNITO.labelRes
        ShortcutTile.SETTINGS -> R.string.shortcuts_app_settings
        ShortcutTile.EMOJI -> ToolbarItem.EMOJI.labelRes
        ShortcutTile.CLIPBOARD -> ToolbarItem.CLIPBOARD.labelRes
        ShortcutTile.TRANSLATE -> ToolbarItem.TRANSLATE.labelRes
        ShortcutTile.AUTOMATION -> R.string.macro_title
        ShortcutTile.TEXT -> R.string.snip_title
    },
)
