package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIcon
import com.spacekeyboard.keyboard.designsystem.icons.SpaceIconView
import com.spacekeyboard.keyboard.designsystem.motion.Reveal
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import kotlin.math.roundToInt

@Composable
internal fun <T> TileStrip(items: List<T>, tileWidth: Dp, tile: @Composable RowScope.(T) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { item -> Row(Modifier.width(tileWidth)) { tile(item) } }
    }
}

@Composable
internal fun RowScope.ToggleChip(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (checked) colors.primaryContainer else SpaceTheme.look.field)
            .border(if (checked) 2.dp else 1.dp, if (checked) colors.primary else colors.outline, shape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (checked) SpaceIconView(SpaceIcon.CHECK, colors.primary, size = 16.dp)
        SpaceText(label, SpaceTheme.typography.label, Modifier.weight(1f), maxLines = 2)
    }
}

@Composable
internal fun MoreToggle(summary: String, content: @Composable () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val state = stringResource(if (open) R.string.cz_expanded else R.string.cz_collapsed)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(SpaceTheme.look.field)
            .border(1.dp, colors.outline, shape)
            .semantics { stateDescription = state }
            .clickable(role = Role.Button) { open = !open }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            SpaceText(stringResource(R.string.cz_more_options), SpaceTheme.typography.label, maxLines = 1)
            SpaceText(summary, SpaceTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1)
        }
        SpaceIconView(if (open) SpaceIcon.UP else SpaceIcon.DOWN, colors.onSurfaceVariant, size = 18.dp)
    }
    Reveal(open) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() } }
}

@Composable
internal fun SquareToggle(glyph: String, label: String, checked: Boolean, glyphStyle: TextStyle, onChange: (Boolean) -> Unit) {
    val colors = SpaceTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(if (checked) colors.primaryContainer else SpaceTheme.look.field)
            .border(if (checked) 2.dp else 1.dp, if (checked) colors.primary else colors.outline, shape)
            .semantics { contentDescription = label }
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        contentAlignment = Alignment.Center,
    ) {
        SpaceText(glyph, glyphStyle, color = if (checked) colors.primary else colors.onSurface, maxLines = 1)
    }
}

@Composable
internal fun RowScope.GlyphSlider(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    val colors = SpaceTheme.colors
    val typography = SpaceTheme.typography
    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText("A", typography.label, color = colors.onSurfaceVariant, maxLines = 1)
        HsvSlider(
            fraction = ((value - min).toFloat() / (max - min).coerceAtLeast(1)).coerceIn(0f, 1f),
            stops = listOf(colors.containerHigh, colors.primary),
            thumb = colors.primary,
            onChange = { onChange(min + (it * (max - min)).roundToInt()) },
            modifier = Modifier.weight(1f),
            label = label,
            valueText = "$value%",
            steps = (max - min - 1).coerceAtLeast(0),
        )
        SpaceText("A", typography.title, color = colors.onSurface, maxLines = 1)
    }
}
