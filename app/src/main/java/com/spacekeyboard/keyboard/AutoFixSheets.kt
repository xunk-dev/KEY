package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.autofix.ErrorModel
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.LocalSheetDismiss
import com.spacekeyboard.keyboard.designsystem.motion.SheetDialog
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val SheetRadius = 28.dp
private const val MAX_FIELD = 40

@Composable
internal fun AutoFixHowRow(onOpen: () -> Unit) {
    val colors = SpaceTheme.colors
    LookCard(Modifier.fillMaxWidth(), radius = 24.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().height(60.dp).clickable(role = Role.Button, onClick = onOpen).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AutoFixTile(SpaceIcon.INFO)
            SpaceText(
                text = stringResource(R.string.autofix_how_title),
                style = SpaceTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            SpaceIconView(SpaceIcon.CHEVRON, colors.onSurfaceVariant, size = 20.dp)
        }
    }
}

@Composable
internal fun AutoFixSheet(onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = SpaceTheme.colors
    val none = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
    SheetDialog(onClosed = onClose, scrim = Color.Black.copy(alpha = 0.62f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(1.dp, colors.outline, shape)
                .clickable(interactionSource = none, indication = null, onClick = {})
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        ) {
            Box(
                Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp).size(width = 40.dp, height = 4.dp)
                    .background(colors.onSurface.copy(alpha = 0.25f), RoundedCornerShape(2.dp)),
            )
            content()
        }
    }
}

@Composable
internal fun SheetTitle(title: Int, onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val close = stringResource(R.string.autofix_close)
    val leave = LocalSheetDismiss.current ?: onClose
    Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(
            text = stringResource(title),
            style = SpaceTheme.typography.title.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(colors.onSurface.copy(alpha = 0.07f))
                .clickable(role = Role.Button, onClick = leave).semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) { SpaceIconView(SpaceIcon.CLOSE, colors.onSurface, size = 18.dp) }
    }
}

private val steps = listOf(R.string.autofix_how_step1, R.string.autofix_how_step2, R.string.autofix_how_step3)

@Composable
internal fun AutoFixHowSheet(onClose: () -> Unit) {
    val colors = SpaceTheme.colors
    val locale = LocalLocale.current.platformLocale
    AutoFixSheet(onClose) {
        SheetTitle(R.string.autofix_how_title, onClose)
        steps.forEachIndexed { index, text ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(colors.primaryContainer).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                    SpaceText("%d".format(locale, index + 1), SpaceTheme.typography.label, color = colors.primary)
                }
                SpaceText(stringResource(text), SpaceTheme.typography.body, Modifier.weight(1f))
            }
        }
        Box(Modifier.padding(top = 8.dp)) { AutoFixNote(R.string.autofix_area_note) }
        Box(Modifier.fillMaxWidth().padding(vertical = 14.dp).height(1.dp).background(colors.divider))
        AutoFixNote(R.string.autofix_privacy)
    }
}

@Composable
internal fun AutoFixTeachSheet(onClose: () -> Unit, onSave: (String, String) -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    var wrong by remember { mutableStateOf("") }
    var right by remember { mutableStateOf("") }
    val min = ErrorModel.MIN_WORD
    val a = wrong.trim()
    val b = right.trim()
    val valid = a.length >= min && b.isNotEmpty() && a != b && a.none(Char::isWhitespace) && b.none(Char::isWhitespace)
    val tooShort = a.isNotEmpty() && a.length < min
    AutoFixSheet(onClose) {
        SheetTitle(R.string.autofix_teach_title, onClose)
        AutoFixNote(R.string.autofix_teach_note)
        TeachField(R.string.autofix_teach_wrong, wrong, ImeAction.Next, true) { wrong = it }
        if (tooShort) {
            val text = LocalContext.current.resources.getQuantityString(R.plurals.autofix_teach_min, min, min)
            SpaceText(text, SpaceTheme.typography.bodySmall, Modifier.padding(top = 6.dp), color = colors.error)
        }
        TeachField(R.string.autofix_teach_right, right, ImeAction.Done, false) { right = it }
        Box(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .height(52.dp)
                .alpha(if (valid) 1f else 0.4f)
                .clip(CircleShape)
                .background(look.primary)
                .clickable(enabled = valid, role = Role.Button) { onSave(a, b) },
            contentAlignment = Alignment.Center,
        ) { SpaceText(stringResource(R.string.autofix_teach_save), SpaceTheme.typography.titleSmall, color = look.onPrimary) }
    }
}

@Composable
private fun TeachField(label: Int, value: String, ime: ImeAction, first: Boolean, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    Box(Modifier.padding(top = 14.dp)) {
        ToolField(Modifier.tapToFocus(focus)) {
            Column(Modifier.padding(12.dp)) {
                SpaceText(stringResource(label), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
                BasicTextField(
                    value = value,
                    onValueChange = { if (it.length <= MAX_FIELD) onChange(it) },
                    singleLine = true,
                    textStyle = SpaceTheme.typography.body.copy(color = SpaceTheme.colors.onSurface, fontSize = 18.sp),
                    cursorBrush = SolidColor(SpaceTheme.colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ime),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
            }
        }
    }
}
