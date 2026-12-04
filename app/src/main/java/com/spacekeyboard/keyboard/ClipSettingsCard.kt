package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import com.spacekeyboard.keyboard.designsystem.glass.glassEdge
import com.spacekeyboard.keyboard.designsystem.glass.glassFill
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.clipboard.CustomSpan
import com.spacekeyboard.keyboard.clipboard.UnlockWindow
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.designsystem.motion.Reveal

private const val GRID_COLUMNS = 4
private val CardRadius = 24.dp
private val ChipRadius = 14.dp

@Composable
internal fun ClipSettingsCard(
    keepOpen: Boolean,
    onKeepOpen: (Boolean) -> Unit,
    window: UnlockWindow,
    custom: CustomSpan,
    onWindow: (UnlockWindow) -> Unit,
    onCustom: (CustomSpan) -> Unit,
) {
    LookCard(Modifier.fillMaxWidth(), radius = CardRadius) {
        KeepOpenRow(keepOpen, onKeepOpen)
        Box(Modifier.fillMaxWidth().height(1.dp).background(SpaceTheme.colors.divider))
        WindowBlock(window, custom, onWindow, onCustom)
    }
}

@Composable
private fun KeepOpenRow(keepOpen: Boolean, onChange: (Boolean) -> Unit) {
    val note = if (keepOpen) R.string.clipboard_keep_note_on else R.string.clipboard_keep_note_off
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = keepOpen, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 60.dp)
            .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SpaceText(stringResource(R.string.feedback_clip_keep_open), SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium))
            SpaceText(stringResource(note), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
        }
        KeyToggle(keepOpen)
    }
}

@Composable
private fun WindowBlock(
    window: UnlockWindow,
    custom: CustomSpan,
    onWindow: (UnlockWindow) -> Unit,
    onCustom: (CustomSpan) -> Unit,
) {
    val pill = if (window == UnlockWindow.CUSTOM) spanLabel(custom) else stringResource(windowLabel(window))
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            SpaceText(
                text = stringResource(R.string.clipboard_window_title),
                style = SpaceTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
            )
            ValuePill(pill)
        }
        SpaceText(stringResource(R.string.clipboard_window_note), SpaceTheme.typography.bodySmall, color = SpaceTheme.colors.onSurfaceVariant)
        WindowGrid(window, onWindow)
        Reveal(window == UnlockWindow.CUSTOM) { CustomStepper(custom, onCustom) }
    }
}

@Composable
private fun ValuePill(text: String) {
    val colors = SpaceTheme.colors
    SpaceText(
        text = text,
        style = SpaceTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.clip(CircleShape).background(colors.primaryContainer).padding(horizontal = 12.dp, vertical = 5.dp),
        color = colors.primary,
        maxLines = 1,
    )
}

@Composable
private fun WindowGrid(window: UnlockWindow, onWindow: (UnlockWindow) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        UnlockWindow.entries.chunked(GRID_COLUMNS).forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                line.forEach { item -> WindowChip(stringResource(windowLabel(item)), item == window) { onWindow(item) } }
                repeat(GRID_COLUMNS - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun RowScope.WindowChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val look = SpaceTheme.look
    val shape = RoundedCornerShape(ChipRadius)
    val paint = if (selected) Modifier.background(look.primary) else Modifier.background(look.field).border(1.dp, colors.outline, shape)
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 44.dp)
            .clip(shape)
            .then(paint)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        SpaceText(
            text = text,
            style = SpaceTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) look.onPrimary else colors.onSurface,
        )
    }
}

@Composable
private fun CustomStepper(custom: CustomSpan, onChange: (CustomSpan) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            StepButton(R.string.clipboard_less, null) { onChange(custom.less()) }
            SpaceText(
                text = custom.value.toString(),
                style = SpaceTheme.typography.title.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                modifier = Modifier.width(60.dp),
            )
            StepButton(R.string.clipboard_more, SpaceIcon.ADD) { onChange(custom.more()) }
        }
        UnitSwitch(custom.hours, Modifier.weight(1f)) { onChange(custom.inHours(it)) }
    }
}

@Composable
private fun StepButton(label: Int, icon: SpaceIcon?, onClick: () -> Unit) {
    val colors = SpaceTheme.colors
    val description = stringResource(label)
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(glassFill())
            .border(1.dp, glassEdge(), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            SpaceIconView(icon, colors.onSurface, size = 18.dp)
        } else {
            Box(Modifier.size(width = 14.dp, height = 2.dp).background(colors.onSurface, RoundedCornerShape(1.dp)))
        }
    }
}

@Composable
private fun UnitSwitch(hours: Boolean, modifier: Modifier, onChange: (Boolean) -> Unit) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(SpaceTheme.look.field).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        UnitSegment(R.string.clipboard_unit_minute, !hours) { onChange(false) }
        UnitSegment(R.string.clipboard_unit_hour, hours) { onChange(true) }
    }
}

@Composable
private fun RowScope.UnitSegment(label: Int, selected: Boolean, onClick: () -> Unit) {
    val look = SpaceTheme.look
    Box(
        modifier = Modifier
            .weight(1f)
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(if (selected) Modifier.background(look.primary) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SpaceText(
            text = stringResource(label),
            style = SpaceTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
            color = if (selected) look.onPrimary else SpaceTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun spanLabel(span: CustomSpan): String {
    val plural = if (span.hours) R.plurals.clipboard_hours else R.plurals.clipboard_minutes
    return LocalContext.current.resources.getQuantityString(plural, span.value, span.value)
}

internal fun windowLabel(window: UnlockWindow): Int = when (window) {
    UnlockWindow.EVERY_TIME -> R.string.clipboard_window_every
    UnlockWindow.ONE_MINUTE -> R.string.clipboard_window_1m
    UnlockWindow.FIVE_MINUTES -> R.string.clipboard_window_5m
    UnlockWindow.FIFTEEN_MINUTES -> R.string.clipboard_window_15m
    UnlockWindow.THIRTY_MINUTES -> R.string.clipboard_window_30m
    UnlockWindow.ONE_HOUR -> R.string.clipboard_window_1h
    UnlockWindow.THREE_HOURS -> R.string.clipboard_window_3h
    UnlockWindow.CUSTOM -> R.string.clipboard_window_custom
}
