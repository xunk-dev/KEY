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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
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
    PrivacyCard {
        BasicText(
            text = stringResource(R.string.settings_clear_title),
            modifier = Modifier.semantics { heading() },
            style = SpaceTheme.typography.bodySmall.copy(color = Glass.Mute, fontSize = GlassType.Button, fontWeight = FontWeight.SemiBold),
        )
        ClearChoices.chunked(2).forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                line.forEach { choice ->
                    val on = choice.source in picked
                    ClearTile(choice, on, Modifier.weight(1f)) {
                        picked = if (on) picked - choice.source else picked + choice.source
                    }
                }
            }
        }
        DangerConfirm(
            action = R.string.settings_clear_selected,
            ask = R.string.settings_clear_ask,
            yes = R.string.settings_clear_yes,
            no = R.string.settings_clear_no,
            enabled = picked.isNotEmpty(),
            resetKey = picked,
        ) {
            all.filter { it.label in picked }.forEach { it.run(context) }
            Toast.makeText(context, R.string.settings_clear_done, Toast.LENGTH_SHORT).show()
            picked = emptySet()
        }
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
            style = SpaceTheme.typography.label.copy(color = Glass.Fg, fontSize = GlassType.Button, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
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
internal fun ConfirmPanel(ask: Int, yes: Int, no: Int, onYes: () -> Unit, onNo: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicText(
            text = stringResource(ask),
            modifier = Modifier.padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            style = SpaceTheme.typography.body.copy(color = Glass.Fg, fontSize = GlassType.RowTitle),
        )
        DangerButton(yes, true, true, onYes)
        GlassButton(stringResource(no), false, onClick = onNo)
    }
}

@Composable
internal fun DangerConfirm(
    action: Int,
    ask: Int,
    yes: Int,
    no: Int,
    enabled: Boolean = true,
    resetKey: Any? = null,
    onConfirm: () -> Unit,
) {
    var asking by remember(resetKey) { mutableStateOf(false) }
    if (!asking || !enabled) {
        DangerButton(action, enabled, false) { asking = true }
        return
    }
    ConfirmPanel(ask, yes, no, onYes = { asking = false; onConfirm() }, onNo = { asking = false })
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
        BasicText(stringResource(label), style = SpaceTheme.typography.label.copy(color = Danger, fontSize = GlassType.Button, fontWeight = FontWeight.SemiBold))
        SpaceIconView(SpaceIcon.TRASH, Danger, size = 20.dp)
    }
}

@Composable
internal fun WipeAllButton() {
    val context = LocalContext.current
    DangerConfirm(
        action = R.string.privacy_wipe_learned,
        ask = R.string.autofix_wipe_ask,
        yes = R.string.autofix_wipe_yes,
        no = R.string.autofix_wipe_no,
    ) {
        WipeLearned.run(context)
        Toast.makeText(context, R.string.settings_clear_done, Toast.LENGTH_SHORT).show()
    }
}
