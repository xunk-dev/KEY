package com.spacekeyboard.keyboard

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefs
import com.spacekeyboard.keyboard.core.search.SettingsSearch
import com.spacekeyboard.keyboard.core.suggest.ArabicFold
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.ime.layout.LayoutController

internal class SettingItem(val label: Int, val body: @Composable (AnnotatedString) -> Unit)

internal class SettingGroup(val title: Int, val color: Color, val icon: SpaceIcon, val items: List<SettingItem>, val cards: Boolean = false, val plain: Boolean = false)

internal class ShownGroup(val group: SettingGroup, val items: List<SettingItem>)

internal class SettingsEnv(
    val prefs: KeyboardPrefs,
    val layouts: LayoutController,
    val emoji: EmojiController,
    val onOpen: (Screen) -> Unit,
)

internal fun toggleItem(label: Int, checked: Boolean, hint: Int?, preview: PreviewKind? = null, onChange: (Boolean) -> Unit) =
    SettingItem(label) { title -> ToggleRow(title, hint, checked, preview, onChange) }

internal fun levelItem(label: Int, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) =
    SettingItem(label) { title -> LevelRow(title, value, min, max, onChange) }

internal fun <T> chipsItem(label: Int, hint: Int?, items: List<T>, selected: T, name: (T) -> Int, onSelect: (T) -> Unit) =
    SettingItem(label) { title -> ChipsRow(title, hint, items, selected, name, onSelect) }

internal fun navItem(label: Int, preview: PreviewKind? = null, onClick: () -> Unit) =
    SettingItem(label) { title -> NavGlassRow(title, preview, onClick) }

internal fun filterGroups(context: Context, groups: List<SettingGroup>, query: String): List<ShownGroup> =
    groups.mapNotNull { group ->
        val titleHit = SettingsSearch.filter(query, listOf(context.getString(group.title))) { it }.isNotEmpty()
        val items = if (titleHit) group.items else SettingsSearch.filter(query, group.items) { context.getString(it.label) }
        if (items.isEmpty()) null else ShownGroup(group, items)
    }

internal fun highlight(text: String, query: String): AnnotatedString {
    val folded = ArabicFold.fold(text)
    val words = ArabicFold.fold(query).split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty() || folded.length != text.length) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        words.forEach { word ->
            val at = folded.indexOf(word)
            if (at >= 0) addStyle(SpanStyle(background = Glass.Mark), at, at + word.length)
        }
    }
}
