package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.core.layout.KeyAction
import com.spacekeyboard.keyboard.core.layout.KeyFn
import com.spacekeyboard.keyboard.core.layout.KeySpec
import com.spacekeyboard.keyboard.core.layout.LayoutCatalog
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

private const val FN_PER_ROW = 4

@Composable
internal fun KeysTab(layouts: LayoutController, language: String, onLanguage: (String) -> Unit, onMore: (MoreSettings) -> Unit) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    val entries = LayoutCatalog.entries.filter { it.id in prefs.languages }
    val current = entries.firstOrNull { it.id == language } ?: return
    if (entries.size > 1) SegmentedChoice(entries, current, { it.nameRes }) { onLanguage(it.id) }
    KeyFnCard(layouts, language)
    MoreSettingsButton(MoreSettings.LANGUAGE, onMore)
}

@Composable
private fun KeyFnCard(layouts: LayoutController, language: String) {
    val snapshot = rememberLayoutSnapshot(layouts)
    val rtl = LayoutCatalog.isRtl(language)
    val slots = snapshot.layouts[language]?.rows?.lastOrNull().orEmpty().filter(KeyFn::isSlot)
    var picked by remember(language) { mutableStateOf<String?>(null) }
    val slot = slots.firstOrNull { it.id == picked } ?: slots.firstOrNull() ?: return
    val current = fnOf(slot, rtl)
    val used = slots.filter { it.id != slot.id }.mapNotNull { fnOf(it, rtl) }.toSet()
    CustomCard {
        CardHeader(stringResource(R.string.keyfn_title), { layouts.resetOrder(language) }, help = R.string.cz_keys_hint)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            slots.forEach { key ->
                ChoiceTile(key.id == slot.id, { picked = key.id }, Modifier.heightIn(min = 44.dp)) {
                    SpaceText(slotName(key, rtl), SpaceTheme.typography.label.copy(textAlign = TextAlign.Center), maxLines = 1)
                }
            }
            ResetPill { layouts.setKeyFn(language, slot.id, null) }
        }
        TileGrid(KeyFn.entries, FN_PER_ROW) { fn ->
            FnTile(fn, rtl, fn == current, fn in used) { assign(layouts, language, slots, slot, rtl, fn) }
        }
    }
}

private fun assign(layouts: LayoutController, language: String, slots: List<KeySpec>, slot: KeySpec, rtl: Boolean, fn: KeyFn) {
    val holder = slots.firstOrNull { it.id != slot.id && fnOf(it, rtl) == fn }
    if (holder != null) layouts.setKeyFn(language, holder.id, fnOf(slot, rtl))
    layouts.setKeyFn(language, slot.id, fn)
}

@Composable
private fun RowScope.FnTile(fn: KeyFn, rtl: Boolean, selected: Boolean, used: Boolean, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val ink = if (selected) colors.primary else colors.onSurface
    ChoiceTile(selected, onClick, Modifier.heightIn(min = 56.dp)) {
        val icon = fnIcon(fn)
        if (icon != null) SpaceIconView(icon, ink, size = 22.dp) else SpaceText(fn.label(rtl), SpaceTheme.typography.title.copy(fontSize = 18.sp), color = ink)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            SpaceText(stringResource(fn.labelRes), SpaceTheme.typography.label.copy(textAlign = TextAlign.Center), maxLines = 2)
            if (used && !selected) Box(Modifier.size(6.dp).clip(CircleShape).background(colors.onSurfaceVariant))
        }
    }
}

private fun fnIcon(fn: KeyFn): SpaceIcon? = when (fn) {
    KeyFn.SYMBOLS -> SpaceIcon.SYMBOLS
    KeyFn.NUMBERS -> SpaceIcon.NUMPAD
    KeyFn.LANGUAGE -> SpaceIcon.LANGUAGE
    KeyFn.EMOJI -> SpaceIcon.EMOJI
    KeyFn.CLIPBOARD -> SpaceIcon.CLIPBOARD
    KeyFn.TRANSLATE -> SpaceIcon.TRANSLATE
    KeyFn.COMMA, KeyFn.PERIOD -> null
}

private fun fnOf(key: KeySpec, rtl: Boolean): KeyFn? =
    KeyFn.entries.firstOrNull { it.action == key.action && (it.action != KeyAction.COMMIT || it.label(rtl) == key.label) }

@Composable
private fun slotName(key: KeySpec, rtl: Boolean): String =
    fnOf(key, rtl)?.let { stringResource(it.labelRes) } ?: key.label
