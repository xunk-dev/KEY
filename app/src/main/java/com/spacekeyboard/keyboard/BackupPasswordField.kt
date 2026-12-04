package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

internal val EyeSize = 44.dp
private val InputHeight = 30.dp

@Composable
internal fun BackupPasswordField(
    label: Int,
    value: String,
    shown: Boolean,
    ime: ImeAction,
    onChange: (String) -> Unit,
    trailing: @Composable BoxScope.() -> Unit = {},
) {
    val description = stringResource(label)
    val focus = remember { FocusRequester() }
    val colors = SpaceTheme.colors
    val side = if (LocalLayoutDirection.current == LayoutDirection.Rtl) TextAlign.Right else TextAlign.Left
    ToolField(Modifier.tapToFocus(focus)) {
        Box(Modifier.fillMaxWidth().heightIn(min = EyeSize)) {
            Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = EyeSize, top = 6.dp, bottom = 6.dp)) {
                SpaceText(description, SpaceTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp), color = colors.onSurfaceVariant)
                BasicTextField(
                    value = value,
                    onValueChange = onChange,
                    singleLine = true,
                    textStyle = SpaceTheme.typography.body.copy(
                        color = colors.onSurface,
                        fontSize = 15.sp,
                        textDirection = TextDirection.Ltr,
                        textAlign = side,
                    ),
                    cursorBrush = SolidColor(colors.primary),
                    visualTransformation = if (shown) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = ime),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth().heightIn(min = InputHeight), contentAlignment = Alignment.CenterStart) { inner() }
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = description },
                )
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 2.dp), content = trailing)
        }
    }
}
