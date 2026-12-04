package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.spacekeyboard.keyboard.decorate.Language
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val MenuButtonHeight = 56.dp

@Composable
private fun fieldShape() = RoundedCornerShape(SpaceTheme.look.fieldRadius.coerceAtMost(18.dp))

@Composable
internal fun LanguageButton(current: Language, onSelect: (Language) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val look = SpaceTheme.look
    val label = stringResource(R.string.decorate_language)
    val shape = fieldShape()
    Box {
        Row(
            modifier = Modifier
                .height(MenuButtonHeight)
                .clip(shape)
                .background(look.field)
                .border(look.fieldEdgeWidth, look.fieldEdge, shape)
                .clickable(role = Role.Button) { open = true }
                .semantics { contentDescription = label }
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceIconView(SpaceIcon.LANGUAGE, SpaceTheme.colors.primary, size = 22.dp)
            SpaceText(current.name, SpaceTheme.typography.titleSmall, maxLines = 1)
        }
        if (open) LanguageMenu(current, onDismiss = { open = false }, onSelect = onSelect)
    }
}

@Composable
private fun LanguageMenu(current: Language, onDismiss: () -> Unit, onSelect: (Language) -> Unit) {
    val colors = SpaceTheme.colors
    val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
    val below = remember(gap) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                val x = if (layoutDirection == LayoutDirection.Ltr) anchorBounds.right - popupContentSize.width else anchorBounds.left
                return IntOffset(x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)), anchorBounds.bottom + gap)
            }
        }
    }
    val shape = RoundedCornerShape(18.dp)
    Popup(popupPositionProvider = below, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
        Column(
            Modifier.widthIn(min = 190.dp).clip(shape).background(colors.containerHigh).border(1.dp, colors.outline, shape).padding(6.dp),
        ) {
            Language.entries.forEach { language ->
                val selected = language == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.primaryContainer else Color.Transparent)
                        .selectable(selected = selected, role = Role.RadioButton) { onSelect(language); onDismiss() }
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SpaceText(stringResource(nativeName(language)), SpaceTheme.typography.titleSmall, Modifier.weight(1f), maxLines = 1)
                    if (selected) SpaceIconView(SpaceIcon.CHECK, colors.primary, size = 18.dp)
                }
            }
        }
    }
}

private fun nativeName(language: Language): Int = when (language) {
    Language.EN -> R.string.decorate_lang_native_en
    Language.AR -> R.string.decorate_lang_native_ar
}
