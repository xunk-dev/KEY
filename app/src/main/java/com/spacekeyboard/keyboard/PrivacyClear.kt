package com.spacekeyboard.keyboard

import android.widget.Toast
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.emoji.EmojiController

private val Danger = Color(0xFFFF8FA5)
private val TileShape = RoundedCornerShape(22.dp)
private const val DISABLED_ALPHA = 0.45f

@Composable
internal fun ClearCard(emoji: EmojiController) {
    val context = LocalContext.current
    val all = remember(emoji) { clearItems(emoji) }
    var picked by remember { mutableStateOf(emptySet<Int>()) }
    var asking by remember { mutableStateOf(false) }
    PrivacyCard {
        BasicText(
            text = stringResource(R.string.settings_clear_title),
            modifier = Modifier.semantics { heading() },
            style = SpaceTheme.typography.bodySmall.copy(color = Glass.Mute, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
        )
        ClearChoices.chunked(2).forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                line.forEach { choice ->
                    val on = choice.source in picked
                    ClearTile(choice, on, Modifier.weight(1f)) {
                        picked = if (on) picked - choice.source else picked + choice.source
                        asking = false
                    }
                }
            }
        }
        ClearAction(picked.isNotEmpty(), asking, { asking = true }, {
            all.filter { it.label in picked }.forEach { it.run(context) }
            Toast.makeText(context, R.string.settings_clear_done, Toast.LENGTH_SHORT).show()
            picked = emptySet()
            asking = false
        }, { asking = false })
    }
}

@Composable
private fun ClearTile(choice: ClearChoice, selected: Boolean, modifier: Modifier, onToggle: () -> Unit) {
    Row(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(TileShape)
            .background(if (selected) Glass.Acc.copy(alpha = 0.2f) else Glass.Fill)
            .border(1.dp, if (selected) Glass.Acc else Glass.Line, TileShape)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceIconView(choice.icon, if (selected) Glass.Acc else Glass.Mute, size = 22.dp)
        BasicText(
            text = stringResource(choice.label),
            modifier = Modifier.weight(1f),
            style = SpaceTheme.typography.label.copy(color = Glass.Fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
        )
        CheckCircle(selected)
    }
}

@Composable
private fun CheckCircle(on: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (on) Glass.Acc else Color.Transparent)
            .border(2.dp, if (on) Glass.Acc else Glass.Hi, CircleShape),
        contentAlignment = Alignment.Center,
    ) { if (on) SpaceIconView(SpaceIcon.CHECK, Glass.OnAcc, size = 14.dp) }
}

@Composable
private fun ClearAction(enabled: Boolean, asking: Boolean, onAsk: () -> Unit, onYes: () -> Unit, onNo: () -> Unit) {
    if (!asking || !enabled) {
        DangerButton(R.string.settings_clear_selected, enabled, false, onAsk)
        return
    }
    BasicText(stringResource(R.string.settings_clear_ask), style = SpaceTheme.typography.body.copy(color = Glass.Fg))
    DangerButton(R.string.settings_clear_yes, true, true, onYes)
    GlassButton(stringResource(R.string.settings_clear_no), false, onClick = onNo)
}

@Composable
internal fun DangerButton(label: Int, enabled: Boolean, filled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(Danger.copy(alpha = if (filled) 0.2f else 0.07f))
            .border(1.dp, Danger.copy(alpha = if (filled) 0.7f else 0.45f), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(stringResource(label), style = SpaceTheme.typography.label.copy(color = Danger, fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
        SpaceIconView(SpaceIcon.TRASH, Danger, size = 20.dp)
    }
}

@Composable
internal fun WipeAllButton() {
    val context = LocalContext.current
    var asking by remember { mutableStateOf(false) }
    if (!asking) {
        DangerButton(R.string.autofix_wipe, true, false) { asking = true }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicText(stringResource(R.string.autofix_wipe_ask), Modifier.padding(horizontal = 4.dp), style = SpaceTheme.typography.body.copy(color = Glass.Fg))
        DangerButton(R.string.autofix_wipe_yes, true, true) {
            asking = false
            WipeLearned.run(context)
            Toast.makeText(context, R.string.settings_clear_done, Toast.LENGTH_SHORT).show()
        }
        GlassButton(stringResource(R.string.autofix_wipe_no), false) { asking = false }
    }
}
