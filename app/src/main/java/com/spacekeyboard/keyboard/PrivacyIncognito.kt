package com.spacekeyboard.keyboard

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val KeyShape = RoundedCornerShape(18.dp)
private val ChipShape = RoundedCornerShape(16.dp)

@Composable
internal fun IncognitoCard(on: Boolean, onChange: (Boolean) -> Unit) {
    PrivacyCard {
        IncognitoStage()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                BasicText(
                    text = stringResource(R.string.privacy_incognito_title),
                    modifier = Modifier.semantics { heading() },
                    style = SpaceTheme.typography.titleSmall.copy(color = Glass.Fg, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold),
                )
                BasicText(
                    text = stringResource(R.string.privacy_incognito_body),
                    style = SpaceTheme.typography.bodySmall.copy(color = Glass.Mute, fontSize = 14.sp),
                )
            }
            PowerKey(on) { onChange(!on) }
        }
    }
}

@Composable
private fun IncognitoStage() {
    val description = stringResource(R.string.preview_cd_incog)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Glass.Dim)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            WordChip(saved = true)
            GhostChip()
            WordChip(saved = false)
        }
    }
}

@Composable
private fun WordChip(saved: Boolean) {
    val ink = if (saved) Glass.Mute else Glass.OnAcc
    val style = SpaceTheme.typography.label.copy(color = ink, fontSize = 12.sp, textAlign = TextAlign.Center)
    Column(
        modifier = Modifier
            .widthIn(min = 62.dp)
            .heightIn(min = 46.dp)
            .clip(ChipShape)
            .background(if (saved) Glass.Fill2 else Glass.Acc)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(stringResource(R.string.preview_my_word), style = style)
        BasicText(stringResource(if (saved) R.string.preview_saved else R.string.preview_not_saved), style = style)
    }
}

@Composable
private fun GhostChip() {
    Box(
        modifier = Modifier.size(width = 52.dp, height = 46.dp).clip(ChipShape).background(Glass.Acc2.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center,
    ) { SpaceIconView(SpaceIcon.INCOGNITO, Glass.OnAcc, size = 26.dp) }
}

@Composable
private fun PowerKey(on: Boolean, onClick: () -> Unit) {
    val sink by animateDpAsState(if (on) 3.dp else 0.dp, label = "privacyPowerSink")
    val label = if (on) R.string.switch_key_off else R.string.switch_key_on
    Box(Modifier.size(width = 96.dp, height = 52.dp).clip(KeyShape).background(Glass.Edge).clickable(role = Role.Button, onClick = onClick)) {
        Box(
            modifier = Modifier
                .offset(y = sink)
                .fillMaxWidth()
                .height(47.dp)
                .clip(KeyShape)
                .background(if (on) Glass.Acc else Glass.Acc.copy(alpha = 0.2f))
                .border(1.dp, if (on) Color.Transparent else Glass.Line, KeyShape),
            contentAlignment = Alignment.Center,
        ) {
            val ink: Color = if (on) Glass.OnAcc else Glass.Acc
            BasicText(stringResource(label), style = SpaceTheme.typography.label.copy(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold))
        }
    }
}
