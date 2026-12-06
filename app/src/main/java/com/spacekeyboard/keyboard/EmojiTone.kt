package com.spacekeyboard.keyboard

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceButton
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.glass.GlassSurface
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.emoji.model.SkinTone
import com.spacekeyboard.keyboard.emoji.ui.EmojiGlyph
import com.spacekeyboard.keyboard.emoji.ui.EmojiLabels

private const val MAX_RECENTS_SHOWN = 8

@Composable
fun ToneRow(current: SkinTone, onSelect: (SkinTone) -> Unit) {
    val colors = SpaceTheme.colors
    GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(32.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkinTone.entries.forEach { tone ->
                val selected = tone == current
                val description = stringResource(EmojiLabels.tone(tone))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .then(if (selected) Modifier.border(2.dp, colors.primary, CircleShape) else Modifier)
                        .semantics { contentDescription = description }
                        .selectable(selected = selected, role = Role.RadioButton) { onSelect(tone) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(Color(tone.swatch)))
                }
            }
        }
    }
}

@Composable
fun RecentsSection(recents: List<String>, typeface: Typeface?, onClear: () -> Unit) {
    var asking by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmojiSectionHeader(R.string.emoji_recents_title) {
            if (recents.isNotEmpty() && !asking) ClearChip { asking = true }
        }
        if (asking) {
            SpaceText(stringResource(R.string.emoji_settings_clear_ask), SpaceTheme.typography.body)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpaceButton(stringResource(R.string.emoji_settings_clear_yes), { asking = false; onClear() }, Modifier.weight(1f))
                SpaceButton(stringResource(R.string.emoji_settings_clear_no), { asking = false }, Modifier.weight(1f))
            }
        }
        GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(30.dp)) {
            if (recents.isEmpty()) {
                Box(Modifier.fillMaxWidth().heightIn(min = 58.dp), contentAlignment = Alignment.Center) {
                    SpaceText(stringResource(R.string.emoji_recents_none), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    recents.take(MAX_RECENTS_SHOWN).forEach { EmojiGlyph(it, typeface, 28.dp) }
                }
            }
        }
    }
}

@Composable
private fun ClearChip(onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    Row(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .border(1.dp, colors.outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(SpaceIcon.TRASH, colors.onSurface, size = 20.dp)
        SpaceText(stringResource(R.string.emoji_clear_short), SpaceTheme.typography.bodySmall)
    }
}
