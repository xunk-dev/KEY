package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.suggest.WordStats
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun DictionaryForm(state: DictionaryState) {
    val added = stringResource(R.string.dictionary_added)
    val invalid = stringResource(R.string.dictionary_invalid)
    LookCard(Modifier.fillMaxWidth(), radius = 26.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArtStage(R.string.dictionary_art_cd, height = 130.dp) { DictionaryArt(state.words, state.needle) }
            DictionaryField(state.query, state::type)
            state.notice?.let { text ->
                val tone = if (state.noticeBad) SpaceTheme.colors.error else SpaceTheme.colors.primary
                SpaceText(text, SpaceTheme.typography.bodySmall, Modifier.padding(horizontal = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }, color = tone)
            }
            PrimaryAction(stringResource(R.string.dictionary_add), SpaceIcon.ADD, { state.add(added, invalid) }, enabled = state.query.isNotBlank())
        }
    }
}

@Composable
private fun DictionaryField(value: String, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    ToolField(Modifier.tapToFocus(focus)) {
        Column(modifier = Modifier.padding(12.dp)) {
            SpaceText(stringResource(R.string.dictionary_hint), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
            BasicTextField(
                value = value,
                onValueChange = { if (it.length <= WordStats.MAX_WORD) onChange(it) },
                singleLine = true,
                textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface),
                cursorBrush = SolidColor(SpaceTheme.colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        }
    }
}
