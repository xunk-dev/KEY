package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val StripShape = RoundedCornerShape(12.dp)

@Composable
internal fun CoachStrip(coach: Coach, active: Boolean, onDone: () -> Unit, onReplay: () -> Unit) {
    if (active) {
        if (coach == Coach.COMPARE) ActiveTip(coach, onDone)
    } else {
        ReplayChip(if (coach == Coach.COMPARE) R.string.coach_compare_hint else R.string.coach_help, onReplay)
    }
}

@Composable
private fun ActiveTip(coach: Coach, onDone: () -> Unit) {
    val colors = SpaceTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(StripShape)
            .background(colors.primaryContainer)
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceText(stringResource(coach.text), SpaceTheme.typography.bodySmall, Modifier.weight(1f))
        SpaceText(
            stringResource(R.string.coach_done),
            SpaceTheme.typography.label,
            Modifier.clip(StripShape).clickable(role = Role.Button, onClick = onDone).padding(horizontal = 12.dp, vertical = 8.dp),
            colors.primary,
        )
    }
}

@Composable
private fun ReplayChip(text: Int, onReplay: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.End) {
        SpaceText(
            stringResource(text),
            SpaceTheme.typography.label,
            Modifier.clip(StripShape).clickable(role = Role.Button, onClick = onReplay).padding(horizontal = 10.dp, vertical = 6.dp),
            SpaceTheme.colors.primary,
        )
    }
}
