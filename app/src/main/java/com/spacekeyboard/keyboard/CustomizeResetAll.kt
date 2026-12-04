package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.theme.ThemeController

internal fun resetEverything(resetLayouts: () -> Unit, resetColors: () -> Unit) {
    resetLayouts()
    resetColors()
}

@Composable
internal fun ResetAllCard(theme: ThemeController, layouts: LayoutController) {
    var asking by rememberSaveable { mutableStateOf(false) }
    CustomCard {
        CardHeader(stringResource(R.string.cz_reset_all_title))
        Hint(R.string.cz_reset_all_note)
        if (asking) {
            ConfirmReset(
                onConfirm = {
                    asking = false
                    resetEverything(layouts::resetAll, theme::resetColors)
                },
                onCancel = { asking = false },
            )
        } else {
            val error = SpaceTheme.colors.error
            PillButton(stringResource(R.string.cz_reset_all_button), error, Modifier.fillMaxWidth()) { asking = true }
        }
    }
}

@Composable
private fun ConfirmReset(onConfirm: () -> Unit, onCancel: () -> Unit) {
    val error = SpaceTheme.colors.error
    SpaceText(
        stringResource(R.string.cz_reset_all_confirm),
        SpaceTheme.typography.body,
        Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = error,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton(stringResource(R.string.cz_reset_all_cancel), SpaceTheme.colors.onSurface, Modifier.weight(1f), onClick = onCancel)
        PillButton(stringResource(R.string.cz_reset_all_yes), error, Modifier.weight(1f), onClick = onConfirm)
    }
}

@Composable
private fun PillButton(text: String, ink: Color, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(ink.copy(alpha = 0.12f))
            .border(1.dp, ink.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        SpaceText(text, SpaceTheme.typography.label.copy(textAlign = TextAlign.Center), color = ink, maxLines = 2)
    }
}
