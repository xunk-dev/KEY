package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutCheck
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutStore
import com.spacekeyboard.keyboard.core.shortcuts.ShortcutVars
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val OFF_ALPHA = 0.4f
private const val LTR_ISOLATE = "\u2066"
private const val ISOLATE_END = "\u2069"

@Composable
internal fun ShortcutForm(
    trigger: String,
    text: String,
    latest: Pair<String, String>?,
    check: ShortcutCheck,
    onTrigger: (String) -> Unit,
    onText: (String) -> Unit,
    onAdd: () -> Unit,
) {
    LookCard(Modifier.fillMaxWidth(), radius = 26.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArtStage(R.string.shortcuts_art_cd, height = 130.dp) { ShortcutsArt(trigger, text, latest) }
            ShortcutField(trigger, stringResource(R.string.shortcuts_trigger), ShortcutStore.MAX_TRIGGER, true, onTrigger)
            ShortcutField(text, stringResource(R.string.shortcuts_text), ShortcutStore.MAX_TEXT, false, onText)
            VariableChips { token -> if (text.length + token.length <= ShortcutStore.MAX_TEXT) onText(text + token) }
            if (check == ShortcutCheck.FULL) {
                SpaceText(
                    stringResource(R.string.shortcuts_full, ShortcutStore.MAX_ENTRIES),
                    SpaceTheme.typography.bodySmall,
                    Modifier.padding(horizontal = 6.dp),
                    color = SpaceTheme.colors.error,
                )
            }
            PrimaryAction(stringResource(R.string.shortcuts_add), SpaceIcon.ADD, onAdd, enabled = check == ShortcutCheck.OK)
        }
    }
}

@Composable
private fun ShortcutField(value: String, hint: String, limit: Int, single: Boolean, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    ToolField(Modifier.tapToFocus(focus)) {
        Column(Modifier.padding(12.dp)) {
            SpaceText(hint, SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
            BasicTextField(
                value = value,
                onValueChange = { if (it.length <= limit) onChange(it) },
                singleLine = single,
                minLines = if (single) 1 else 2,
                textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface),
                cursorBrush = SolidColor(SpaceTheme.colors.primary),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        }
    }
}

@Composable
private fun VariableChips(onPick: (String) -> Unit) {
    val colors = SpaceTheme.colors
    val label = stringResource(R.string.shortcuts_vars_label)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(label, SpaceTheme.typography.bodySmall, Modifier.padding(horizontal = 6.dp), color = colors.onSurfaceVariant, maxLines = 1)
        ShortcutVars.NAMES.forEach { name ->
            val token = "{$name}"
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(glassFill())
                    .border(1.dp, glassEdge(), CircleShape)
                    .clickable(role = Role.Button) { onPick(token) }
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpaceIconView(SpaceIcon.ADD, colors.primary, size = 14.dp)
                SpaceText(LTR_ISOLATE + token + ISOLATE_END, SpaceTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}
