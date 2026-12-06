package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.VoicePrefs

private val ChipShape = RoundedCornerShape(22.dp)

@Composable
internal fun VoiceDialectRow(title: AnnotatedString) {
    val context = LocalContext.current
    val prefs = remember(context) { VoicePrefs(context) }
    var tag by remember { mutableStateOf(prefs.arabicTag) }
    var open by remember { mutableStateOf(false) }
    val selected = dialects.firstOrNull { it.first == tag } ?: dialects.first()
    GlassRow(title = title, hint = null, modifier = Modifier.clickable(role = Role.Button) { open = true }) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = stringResource(selected.second),
                style = SpaceTheme.typography.bodySmall.copy(color = Glass.Acc, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            )
            SpaceIconView(SpaceIcon.CHEVRON, Glass.Mute, size = 20.dp)
        }
    }
    if (open) {
        DialectSheet(tag, { open = false }) {
            tag = it
            prefs.arabicTag = it
            open = false
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialectSheet(selected: String, onClose: () -> Unit, onPick: (String) -> Unit) {
    GlassSheet(R.string.section_voice, onClose) {
        BasicText(
            text = stringResource(R.string.voice_hint),
            modifier = Modifier.padding(horizontal = 4.dp),
            style = SpaceTheme.typography.body.copy(color = Glass.Note, fontSize = GlassType.RowTitle),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            dialects.forEach { (code, name) -> DialectChip(stringResource(name), code == selected) { onPick(code) } }
        }
    }
}

@Composable
private fun DialectChip(text: String, selected: Boolean, onClick: () -> Unit) {
    BasicText(
        text = text,
        modifier = Modifier
            .heightIn(min = 46.dp)
            .clip(ChipShape)
            .background(if (selected) Glass.Acc else Glass.Fill2)
            .border(1.dp, if (selected) Color.Transparent else Glass.Line, ChipShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        style = SpaceTheme.typography.label.copy(
            color = if (selected) Glass.OnAcc else Glass.Fg,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
    )
}
