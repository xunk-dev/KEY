package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import kotlin.math.roundToInt

@Composable
fun ValueSlider(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    val colors = SpaceTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(label, SpaceTheme.typography.bodySmall, Modifier.width(76.dp).clearAndSetSemantics { }, color = colors.onSurfaceVariant, maxLines = 2)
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
        SpaceText("$value%", SpaceTheme.typography.bodySmall.copy(textAlign = TextAlign.End), Modifier.width(40.dp).clearAndSetSemantics { }, maxLines = 1)
    }
}
