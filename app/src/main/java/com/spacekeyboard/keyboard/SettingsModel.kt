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

internal class SettingItem(
    val label: Int,
    val section: Int? = null,
    val dependsOn: Int? = null,
    val active: Boolean = true,
    val body: @Composable (AnnotatedString) -> Unit,
)

internal class ItemRun(val section: Int?, val items: List<SettingItem>)

internal fun List<SettingItem>.runs(): List<ItemRun> {
    val out = mutableListOf<ItemRun>()
    var current = mutableListOf<SettingItem>()
    var heading: Int? = null
    forEachIndexed { index, item ->
        if (index > 0 && item.section != heading) {
            out += ItemRun(heading, current)
            current = mutableListOf()
        }
        heading = item.section
        current += item
    }
    if (current.isNotEmpty()) out += ItemRun(heading, current)
    return out
}

internal enum class SettingsBand(val title: Int) {
    WRITING(R.string.settings_band_writing),
    FEATURES(R.string.settings_band_features),
    DATA(R.string.settings_band_data),
}

internal class SettingGroup(
    val title: Int,
    val color: Color,
    val icon: SpaceIcon,
    val items: List<SettingItem>,
    val cards: Boolean = false,
    val plain: Boolean = false,
    val band: SettingsBand = SettingsBand.WRITING,
    val summary: (@Composable () -> String)? = null,
)

internal class ShownGroup(val group: SettingGroup, val items: List<SettingItem>)

internal class SettingsEnv(
    val prefs: KeyboardPrefs,
    val layouts: LayoutController,
    val emoji: EmojiController,
    val onOpen: (Screen) -> Unit,
)

internal fun toggleItem(label: Int, checked: Boolean, hint: Int?, preview: PreviewKind? = null, onChange: (Boolean) -> Unit) =
    SettingItem(label) { title -> ToggleRow(title, hint, checked, preview, onChange) }

internal fun alertToggleItem(label: Int, checked: Boolean, hint: Int, onChange: (Boolean) -> Unit) =
    SettingItem(label) { title -> ToggleRow(title, hint, checked, null, onChange, alert = true) }

internal fun levelItem(label: Int, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) =
    SettingItem(label) { title -> LevelRow(title, value, min, max, onChange) }

internal fun <T> chipsItem(label: Int, hint: Int?, items: List<T>, selected: T, name: (T) -> Int, onSelect: (T) -> Unit) =
    SettingItem(label) { title -> ChipsRow(title, hint, items, selected, name, onSelect) }

internal fun navItem(label: Int, preview: PreviewKind? = null, onClick: () -> Unit) =
    SettingItem(label) { title -> NavGlassRow(title, preview, onClick) }

internal fun SettingItem.under(section: Int): SettingItem = SettingItem(label, section, dependsOn, active, body)

internal fun SettingItem.needs(parent: Int, active: Boolean): SettingItem = SettingItem(label, section, parent, active, body)

internal fun List<SettingItem>.under(section: Int): List<SettingItem> = map { it.under(section) }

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
