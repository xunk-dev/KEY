package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.autofix.AutoFixConfig
import com.spacekeyboard.keyboard.autofix.AutoFixLevel
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private val BarHeights = listOf(5.dp, 9.dp, 14.dp)
private val BarWidth = 5.dp
private val BarGap = 3.dp

@Composable
internal fun AutoFixSettingsCard(
    config: AutoFixConfig,
    onLive: (Boolean) -> Unit,
    onWords: (Boolean) -> Unit,
    onLevel: (AutoFixLevel) -> Unit,
) {
    LookCard(Modifier.fillMaxWidth(), radius = 24.dp) {
        SwitchItem(SpaceIcon.CARET, R.string.autofix_live_title, R.string.autofix_live_note, config.live, onLive)
        AutoFixDivider()
        SwitchItem(SpaceIcon.SPACE_BAR, R.string.autofix_words_title, R.string.autofix_words_note, config.words, onWords)
        AutoFixDivider()
        LevelBlock(config.level, onLevel)
    }
}

@Composable
private fun SwitchItem(icon: SpaceIcon, title: Int, note: Int, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = value, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AutoFixTile(icon)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceText(stringResource(title), SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium))
            SpaceText(stringResource(note), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
        }
        KeyToggle(value)
    }
}

@Composable
private fun LevelBlock(level: AutoFixLevel, onPick: (AutoFixLevel) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AutoFixTile(SpaceIcon.SLIDERS)
            SpaceText(stringResource(R.string.autofix_level_title), SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AutoFixLevel.entries.forEach { item ->
                LevelOption(item, selected = item == level, modifier = Modifier.weight(1f)) { onPick(item) }
            }
        }
        SpaceText(stringResource(levelHint(level)), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
    }
}

@Composable
private fun LevelOption(level: AutoFixLevel, selected: Boolean, modifier: Modifier, onPick: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val shape = RoundedCornerShape(16.dp)
    val ink = if (selected) look.onPrimary else colors.onSurfaceVariant
    val lit = if (selected) look.onPrimary else colors.primary
    val paint = if (selected) Modifier.background(look.primary) else Modifier.border(1.dp, colors.outline, shape)
    Column(
        modifier = modifier
            .height(72.dp)
            .clip(shape)
            .then(paint)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onPick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        LevelBars(level.ordinal, lit, ink.copy(alpha = 0.25f))
        SpaceText(
            text = stringResource(levelLabel(level)),
            style = SpaceTheme.typography.body.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
            color = ink,
        )
    }
}

@Composable
private fun LevelBars(ordinal: Int, lit: androidx.compose.ui.graphics.Color, dim: androidx.compose.ui.graphics.Color) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(BarWidth * 3 + BarGap * 2, BarHeights.last())) {
        BarHeights.forEachIndexed { i, h ->
            val step = (BarWidth + BarGap).toPx()
            val x = if (rtl) size.width - BarWidth.toPx() - i * step else i * step
            drawRoundRect(
                color = if (i <= ordinal) lit else dim,
                topLeft = Offset(x, size.height - h.toPx()),
                size = Size(BarWidth.toPx(), h.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}

private fun levelLabel(level: AutoFixLevel): Int = when (level) {
    AutoFixLevel.GENTLE -> R.string.autofix_level_gentle
    AutoFixLevel.BALANCED -> R.string.autofix_level_balanced
    AutoFixLevel.BOLD -> R.string.autofix_level_bold
}

private fun levelHint(level: AutoFixLevel): Int = when (level) {
    AutoFixLevel.GENTLE -> R.string.autofix_level_gentle_hint
    AutoFixLevel.BALANCED -> R.string.autofix_level_balanced_hint
    AutoFixLevel.BOLD -> R.string.autofix_level_bold_hint
}
