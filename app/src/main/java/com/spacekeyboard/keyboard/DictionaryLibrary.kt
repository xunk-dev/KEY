package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.RevealEach
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val MAX_ROWS = 100

@Composable
internal fun DictionaryLibrary(state: DictionaryState) {
    val shown = remember(state.words, state.query) { state.shown() }
    when {
        state.words.isEmpty() -> AutoFixNote(R.string.dictionary_empty)
        shown.isEmpty() -> AutoFixNote(R.string.dictionary_no_match)
        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.selecting) SelectingHeader(state) else CountHeader(state, shown.size)
            WordChips(state, shown.take(MAX_ROWS), animate = state.query.isBlank())
            if (shown.size > MAX_ROWS) {
                SpaceText(stringResource(R.string.dictionary_more, MAX_ROWS), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CountHeader(state: DictionaryState, count: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(stringResource(R.string.dictionary_count, count), SpaceTheme.typography.bodySmall, Modifier.weight(1f), color = SpaceTheme.colors.onSurfaceVariant)
        TextAction(stringResource(R.string.select_action), SpaceIcon.CHECK) { state.startSelecting() }
    }
}

@Composable
private fun SelectingHeader(state: DictionaryState) {
    val count = state.selection.size
    val text = if (count == 0) stringResource(R.string.dictionary_select_prompt) else pluralText(R.plurals.dictionary_selected_count, count)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(text, SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), Modifier.weight(1f))
        TextAction(stringResource(R.string.select_all_action), null) { state.selectAll() }
        TextAction(stringResource(R.string.cancel_action), null) { state.cancel() }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordChips(state: DictionaryState, words: List<String>, animate: Boolean) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RevealEach(words, { it }, animate = animate) { _, word ->
            WordChip(word, state.selecting && word in state.selection, state.selecting) { state.toggle(word) }
        }
    }
}

@Composable
private fun WordChip(word: String, chosen: Boolean, selecting: Boolean, onToggle: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val shape = RoundedCornerShape(14.dp)
    val paint = if (chosen) Modifier.background(look.primary) else Modifier.background(look.field).border(1.dp, colors.outline, shape)
    val ink = if (chosen) look.onPrimary else colors.onSurface
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(shape)
            .then(paint)
            .semantics { selected = chosen }
            .clickable(enabled = selecting, role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (chosen) SpaceIconView(SpaceIcon.CHECK, ink, size = 16.dp)
        SpaceText(word, SpaceTheme.typography.body.copy(fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal), color = ink, maxLines = 1)
    }
}
