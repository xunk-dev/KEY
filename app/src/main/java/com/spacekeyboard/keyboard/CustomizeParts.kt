package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
internal fun CustomCard(content: @Composable ColumnScope.() -> Unit) {
    LookCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
internal fun CardHeader(title: String, onReset: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null, help: Int? = null) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceText(title, SpaceTheme.typography.titleSmall, Modifier.weight(1f).semantics { heading() }, maxLines = 1)
            trailing?.invoke()
            if (help != null) HelpButton(open) { open = !open }
            if (onReset != null) ResetPill(onReset)
        }
        if (help != null) Reveal(open) { Hint(help) }
    }
}

@Composable
internal fun HeaderToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = label }
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        contentAlignment = Alignment.Center,
    ) { KeyToggle(checked) }
}

@Composable
internal fun TitleWithHelp(title: Int, help: Int) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SpaceText(stringResource(title), SpaceTheme.typography.titleSmall, Modifier.weight(1f).semantics { heading() })
            HelpButton(open) { open = !open }
        }
        Reveal(open) { Hint(help) }
    }
}

@Composable
internal fun HelpButton(open: Boolean, onToggle: () -> Unit) {
    val colors = SpaceTheme.colors
    val label = stringResource(R.string.cz_help)
    val state = stringResource(if (open) R.string.cz_expanded else R.string.cz_collapsed)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics {
                contentDescription = label
                stateDescription = state
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (open) colors.primaryContainer else SpaceTheme.look.field)
                .border(1.dp, if (open) colors.primary else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            SpaceText("?", SpaceTheme.typography.label, color = if (open) colors.primary else colors.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
internal fun ResetPill(onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(percent = 50)
    Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .height(30.dp)
                .clip(shape)
                .background(SpaceTheme.look.field)
                .border(1.dp, colors.outline, shape)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpaceIconView(SpaceIcon.UNDO, colors.onSurface, size = 14.dp)
            SpaceText(stringResource(R.string.cz_reset), SpaceTheme.typography.label, maxLines = 1)
        }
    }
}

@Composable
internal fun Hint(res: Int) {
    SpaceText(stringResource(res), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
}

@Composable
internal fun <T> SegmentedChoice(items: List<T>, selected: T, labelRes: (T) -> Int, onSelect: (T) -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SpaceTheme.look.field)
            .border(1.dp, colors.outline, shape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item ->
            val on = item == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (on) colors.primaryContainer else Color.Transparent)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(item) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                SpaceText(
                    stringResource(labelRes(item)),
                    SpaceTheme.typography.label.copy(textAlign = TextAlign.Center),
                    color = if (on) colors.onSurface else colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun RowScope.ChoiceTile(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .weight(1f)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else SpaceTheme.look.field)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline, shape)
            .selectable(selected = selected, role = role, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        content = content,
    )
}

@Composable
internal fun <T> TileGrid(items: List<T>, columns: Int, tile: @Composable RowScope.(T) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(columns).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                group.forEach { tile(it) }
                repeat(columns - group.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
