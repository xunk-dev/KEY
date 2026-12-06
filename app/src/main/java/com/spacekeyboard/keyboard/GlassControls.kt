package com.spacekeyboard.keyboard

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import kotlin.math.roundToInt

private val PillShape = RoundedCornerShape(22.dp)

@Composable
private fun GlassTitle(text: AnnotatedString) {
    BasicText(
        text = text,
        style = SpaceTheme.typography.body.copy(color = Glass.Fg, fontSize = GlassType.RowTitle, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun MutedTitle(text: AnnotatedString, ink: Color = Glass.Note) {
    BasicText(text = text, style = SpaceTheme.typography.bodySmall.copy(color = ink, fontSize = GlassType.Note))
}

@Composable
private fun HintText(@StringRes res: Int, alert: Boolean = false, ink: Color = Glass.Note) {
    var open by remember { mutableStateOf(false) }
    var cut by remember { mutableStateOf(false) }
    val tappable = !alert && (cut || open)
    Column(
        modifier = if (tappable) Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { open = !open } else Modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        BasicText(
            text = stringResource(res),
            maxLines = if (open || alert) Int.MAX_VALUE else HINT_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!open && !alert) cut = it.hasVisualOverflow },
            style = SpaceTheme.typography.bodySmall.copy(color = if (alert) Glass.Fg else ink, fontSize = GlassType.Note),
        )
        if (tappable) {
            BasicText(
                text = stringResource(if (open) R.string.hint_less else R.string.hint_more),
                style = SpaceTheme.typography.bodySmall.copy(color = Glass.Acc, fontSize = GlassType.Note, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

private const val HINT_LINES = 2

@Composable
internal fun GlassRow(
    title: AnnotatedString,
    hint: Int?,
    modifier: Modifier = Modifier,
    preview: PreviewKind? = null,
    alert: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            GlassTitle(title)
            hint?.let { HintText(it, alert) }
        }
        trailing()
        preview?.let { SettingPreview(it) }
    }
}

@Composable
internal fun ToggleRow(title: AnnotatedString, hint: Int?, checked: Boolean, preview: PreviewKind?, onChange: (Boolean) -> Unit, alert: Boolean = false) {
    GlassRow(
        title = title,
        hint = hint,
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        preview = preview,
        alert = alert,
    ) { GlassKeyToggle(checked) }
}

@Composable
internal fun GlassKeyToggle(checked: Boolean) {
    val sink by animateDpAsState(if (checked) 3.dp else 0.dp, label = "glassKeySink")
    val shape = RoundedCornerShape(12.dp)
    val label = if (checked) R.string.switch_key_on else R.string.switch_key_off
    Box(Modifier.size(64.dp, 40.dp).clip(shape).background(if (checked) Glass.Acc2 else Glass.Edge)) {
        Box(
            modifier = Modifier
                .offset(y = sink)
                .fillMaxWidth()
                .height(35.dp)
                .clip(shape)
                .background(if (checked) Glass.Acc else Glass.Fill2)
                .border(1.dp, if (checked) Color.Transparent else Glass.Line, shape),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = stringResource(label),
                style = SpaceTheme.typography.label.copy(color = if (checked) Glass.OnAcc else Glass.Note, fontSize = GlassType.Section),
            )
        }
    }
}

@Composable
internal fun LevelRow(title: AnnotatedString, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
        Row(Modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalArrangement = Arrangement.SpaceBetween) {
            MutedTitle(title)
            BasicText("$value%", style = SpaceTheme.typography.body.copy(color = Glass.Acc, fontWeight = FontWeight.Bold))
        }
        HsvSlider(
            fraction = ((value - min).toFloat() / (max - min).coerceAtLeast(1)).coerceIn(0f, 1f),
            stops = listOf(Glass.Dim, Glass.Acc),
            thumb = Glass.Acc,
            onChange = { onChange(min + (it * (max - min)).roundToInt()) },
            label = title.text,
            valueText = "$value%",
            steps = (max - min - 1).coerceAtLeast(0),
        )
    }
}

@Composable
internal fun GlassBlock(title: AnnotatedString, hint: Int?, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Glass.Dim)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MutedTitle(title, Glass.PlateNote)
            hint?.let { HintText(it, ink = Glass.PlateNote) }
            content()
        }
    }
}

@Composable
internal fun <T> ChipsRow(title: AnnotatedString, hint: Int?, items: List<T>, selected: T, name: (T) -> Int, onSelect: (T) -> Unit) {
    GlassBlock(title, hint) {
        items.chunked(CHIPS_PER_LINE).forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                line.forEach { item -> GlassChip(stringResource(name(item)), item == selected, Modifier.weight(1f)) { onSelect(item) } }
                repeat(CHIPS_PER_LINE - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val CHIPS_PER_LINE = 3

private const val DISABLED_ALPHA = 0.4f

@Composable
private fun GlassChip(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(PillShape)
            .background(if (selected) Glass.Acc else Glass.Fill2)
            .border(1.dp, if (selected) Color.Transparent else Glass.Line, PillShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            maxLines = 2,
            style = SpaceTheme.typography.label.copy(
                color = if (selected) Glass.OnAcc else Glass.Fg,
                fontSize = GlassType.Section,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Composable
internal fun GlassButton(text: String, primary: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = 48.dp)
            .clip(PillShape)
            .background(if (primary) Glass.Acc else Glass.Fill2)
            .border(1.dp, if (primary) Color.Transparent else Glass.Line, PillShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = SpaceTheme.typography.label.copy(color = if (primary) Glass.OnAcc else Glass.Fg, fontSize = GlassType.Button, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
internal fun NavGlassRow(title: AnnotatedString, preview: PreviewKind?, onClick: () -> Unit) {
    GlassRow(title = title, hint = null, modifier = Modifier.clickable(role = Role.Button, onClick = onClick), preview = preview) {
        SpaceIconView(SpaceIcon.CHEVRON, Glass.Mute, size = 20.dp)
    }
}
