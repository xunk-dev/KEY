package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun HexRow(argb: Int, onApply: (Int) -> Unit) {
    val current = HexInput.format(argb)
    var text by remember(argb) { mutableStateOf(current) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        HexPill(current)
        HexField(
            text = text,
            modifier = Modifier.weight(1f),
            onChange = { raw ->
                val clean = HexInput.sanitize(raw)
                text = clean
                val parsed = HexInput.parse(clean)
                if (parsed != null && parsed != argb) onApply(parsed)
            },
            onLeave = { if (HexInput.parse(text) == null) text = current },
        )
    }
}

@Composable
private fun HexField(text: String, modifier: Modifier, onChange: (String) -> Unit, onLeave: () -> Unit) {
    val focus = remember { FocusRequester() }
    val manager = LocalFocusManager.current
    val description = stringResource(R.string.cz_hex_field_cd)
    val colors = SpaceTheme.colors
    ToolField(modifier.tapToFocus(focus)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceText("#", SpaceTheme.typography.body, color = colors.onSurfaceVariant)
            BasicTextField(
                value = text,
                onValueChange = onChange,
                singleLine = true,
                textStyle = SpaceTheme.typography.body.copy(color = colors.onSurface, textDirection = TextDirection.Ltr),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { manager.clearFocus() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focus)
                    .onFocusChanged { if (!it.isFocused) onLeave() }
                    .semantics { contentDescription = description },
            )
        }
    }
}

@Composable
private fun HexPill(hex: String) {
    val shape = RoundedCornerShape(percent = 50)
    val description = stringResource(R.string.cz_hex_cd, "#$hex")
    Box(
        modifier = Modifier
            .clip(shape)
            .background(SpaceTheme.look.field)
            .border(1.dp, SpaceTheme.colors.outline, shape)
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .semantics { contentDescription = description },
    ) {
        SpaceText("#$hex", SpaceTheme.typography.label, color = SpaceTheme.colors.onSurfaceVariant, maxLines = 1)
    }
}
