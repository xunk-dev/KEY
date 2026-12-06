package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

internal class IconChip(
    val label: Int,
    val selected: Boolean,
    val glyph: @Composable (Color) -> Unit,
    val onClick: () -> Unit,
)

private val ChipWidth = 60.dp

internal fun iconGlyph(icon: SpaceIcon): @Composable (Color) -> Unit = { tint ->
    SpaceIconView(icon, tint, size = 22.dp)
}

internal fun barsGlyph(heights: List<Int>): @Composable (Color) -> Unit = { tint ->
    Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp), verticalAlignment = Alignment.CenterVertically) {
        heights.forEach { Box(Modifier.width(3.dp).height(it.dp).clip(RoundedCornerShape(2.dp)).background(tint)) }
    }
}

@Composable
internal fun IconChipsBlock(title: AnnotatedString, chips: List<IconChip>, multi: Boolean) {
    GlassBlock(title, null) { IconChipsFlow(chips, multi) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IconChipsFlow(chips: List<IconChip>, multi: Boolean) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        chips.forEach { IconChipButton(it, multi) }
    }
}

@Composable
private fun IconChipButton(chip: IconChip, multi: Boolean) {
    val tint = if (chip.selected) Glass.OnAcc else Glass.Fg
    val pick = if (multi) {
        Modifier.toggleable(value = chip.selected, role = Role.Checkbox, onValueChange = { chip.onClick() })
    } else {
        Modifier.selectable(selected = chip.selected, role = Role.RadioButton, onClick = chip.onClick)
    }
    Column(
        modifier = Modifier.width(ChipWidth).heightIn(min = 44.dp).then(pick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (chip.selected) Glass.Acc else Glass.Fill2)
                .border(1.dp, if (chip.selected) Color.Transparent else Glass.Line, CircleShape),
            contentAlignment = Alignment.Center,
        ) { chip.glyph(tint) }
        BasicText(
            text = stringResource(chip.label),
            maxLines = 2,
            style = SpaceTheme.typography.label.copy(color = Glass.Fg, fontSize = GlassType.Caption, textAlign = TextAlign.Center),
        )
    }
}
