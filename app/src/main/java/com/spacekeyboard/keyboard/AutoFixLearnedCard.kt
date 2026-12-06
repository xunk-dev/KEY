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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.autofix.Kind
import com.spacekeyboard.keyboard.autofix.Learned
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

private const val MAX_ROWS = 30
private const val CENTER_AREA = 4

private val areas = intArrayOf(
    R.string.autofix_area_top_left, R.string.autofix_area_top, R.string.autofix_area_top_right,
    R.string.autofix_area_left, R.string.autofix_area_center, R.string.autofix_area_right,
    R.string.autofix_area_bottom_left, R.string.autofix_area_bottom, R.string.autofix_area_bottom_right,
)

@Composable
internal fun AutoFixLearnedCard(items: List<Learned>, onAdd: () -> Unit, onForget: (Learned) -> Unit) {
    LookCard(Modifier.fillMaxWidth(), radius = 24.dp) {
        LearnedHeader(items.size, onAdd)
        if (items.isEmpty()) {
            Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { AutoFixNote(R.string.autofix_learned_empty) }
        }
        items.take(MAX_ROWS).forEach { item ->
            AutoFixDivider()
            LearnedRow(item) { onForget(item) }
        }
    }
}

@Composable
private fun LearnedHeader(count: Int, onAdd: () -> Unit) {
    val colors = SpaceTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceText(stringResource(R.string.autofix_learned_title), SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium))
        Box(Modifier.clip(RoundedCornerShape(12.dp)).background(colors.primaryContainer).padding(horizontal = 9.dp, vertical = 2.dp)) {
            SpaceText(count.toString(), SpaceTheme.typography.label, color = colors.primary)
        }
        Box(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(CircleShape)
                .border(1.dp, colors.outline, CircleShape)
                .clickable(role = Role.Button, onClick = onAdd)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceIconView(SpaceIcon.ADD, colors.onSurface, size = 18.dp)
            SpaceText(stringResource(R.string.autofix_add), SpaceTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun LearnedRow(item: Learned, onForget: () -> Unit) {
    val colors = SpaceTheme.colors
    val forget = stringResource(R.string.autofix_forget)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AutoFixTile(kindIcon(item.kind))
        Column(Modifier.weight(1f)) {
            SpaceText(itemLabel(item), SpaceTheme.typography.body)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(if (item.active) colors.success else colors.onSurfaceVariant.copy(alpha = 0.6f), CircleShape))
                val status = if (item.active) R.string.autofix_item_active else R.string.autofix_item_learning
                SpaceText(stringResource(status), SpaceTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onForget)
                .semantics { contentDescription = forget },
            contentAlignment = Alignment.Center,
        ) { SpaceIconView(SpaceIcon.CLOSE, colors.onSurfaceVariant, size = 18.dp) }
    }
}

private fun kindIcon(kind: Kind): SpaceIcon = when (kind) {
    Kind.WORD -> SpaceIcon.LINES
    Kind.LETTER -> SpaceIcon.CARET
    Kind.TOUCH -> SpaceIcon.TARGET
}

@Composable
private fun itemLabel(item: Learned): String = when (item.kind) {
    Kind.TOUCH -> stringResource(R.string.autofix_item_touch, item.from, item.to, stringResource(areas.getOrElse(item.zone) { areas[CENTER_AREA] }))
    else -> stringResource(R.string.autofix_item_pair, item.from, item.to)
}
