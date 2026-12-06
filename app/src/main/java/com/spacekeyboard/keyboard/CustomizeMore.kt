package com.spacekeyboard.keyboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.emoji.EmojiController
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot

internal enum class MoreSettings { TYPING, TOUCH, LANGUAGE }

@Composable
internal fun MoreSettingsButton(which: MoreSettings, onOpen: (MoreSettings) -> Unit, help: Int? = null) {
    var open by rememberSaveable { mutableStateOf(false) }
    CustomCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { onOpen(which) },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpaceIconView(SpaceIcon.SLIDERS, SpaceTheme.colors.onSurface, size = 20.dp)
                Column(Modifier.weight(1f)) {
                    SpaceText(stringResource(R.string.cz_more_settings), SpaceTheme.typography.titleSmall, maxLines = 1)
                    SpaceText(which.summary(), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant, maxLines = 1)
                }
                SpaceIconView(SpaceIcon.CHEVRON, SpaceTheme.colors.onSurfaceVariant, size = 20.dp)
            }
            if (help != null) HelpButton(open) { open = !open }
        }
        if (help != null) Reveal(open) { Hint(help) }
    }
}

@Composable
private fun MoreSettings.summary(): String = when (this) {
    MoreSettings.TYPING -> listOf(R.string.settings_typing_title, R.string.settings_group_suggest)
    MoreSettings.TOUCH -> listOf(R.string.settings_touch_title)
    MoreSettings.LANGUAGE -> listOf(R.string.settings_group_language)
}.map { stringResource(it) }.joinToString(" · ")

@Composable
internal fun MoreSettingsSheet(which: MoreSettings, layouts: LayoutController, emoji: EmojiController, onClose: () -> Unit) {
    val env = SettingsEnv(rememberLayoutSnapshot(layouts).prefs, layouts, emoji) {}
    val groups = when (which) {
        MoreSettings.TYPING -> listOf(typingGroup(env), suggestGroup(env))
        MoreSettings.TOUCH -> listOf(touchGroup(env))
        MoreSettings.LANGUAGE -> listOf(languageGroup(env))
    }
    GlassSheet(R.string.cz_more_settings, onClose) {
        groups.forEach { group -> key(group.title) { MoreGroup(group) } }
    }
}

@Composable
private fun MoreGroup(group: SettingGroup) {
    Column(Modifier.fillMaxWidth()) {
        SectionHeader(group)
        SettingRuns(group.items)
    }
}
