package com.spacekeyboard.keyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.theme.ColorMath
import com.spacekeyboard.keyboard.core.theme.Hsv
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme

@Composable
fun ColorEditor(argb: Int, onChange: (Int) -> Unit) {
    LookCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { ColorSliders(argb, onChange) }
    }
}

@Composable
internal fun ColorSliders(argb: Int, onChange: (Int) -> Unit) {
    val holder = remember { arrayOf(Hsv.fromArgb(argb)) }
    if (holder[0].toArgb() != ColorMath.opaque(argb)) holder[0] = Hsv.fromArgb(argb)
    val hsv = holder[0]
    val hueStops = remember { List(7) { Color(Hsv(it * 60f, 1f, 1f).toArgb()) } }
    val saturationStops = listOf(Color(hsv.with(saturation = 0f).toArgb()), Color(hsv.with(saturation = 1f).toArgb()))
    val valueStops = listOf(Color(hsv.with(value = 0f).toArgb()), Color(hsv.with(value = 1f).toArgb()))
    val thumb = Color(argb)
    fun update(next: Hsv) {
        holder[0] = next
        onChange(next.toArgb())
    }
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        ColorLine(R.string.color_hue, hsv.hue / 360f, hueStops, thumb) { update(hsv.with(hue = it * 360f)) }
        ColorLine(R.string.color_saturation, hsv.saturation, saturationStops, thumb) { update(hsv.with(saturation = it)) }
        ColorLine(R.string.color_brightness, hsv.value, valueStops, thumb) { update(hsv.with(value = it)) }
    }
}

@Composable
private fun ColorLine(label: Int, fraction: Float, stops: List<Color>, thumb: Color, onChange: (Float) -> Unit) {
    val name = stringResource(label)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        SpaceText(
            text = name,
            style = SpaceTheme.typography.bodySmall,
            color = SpaceTheme.colors.onSurfaceVariant,
            modifier = Modifier.width(76.dp).clearAndSetSemantics { },
            maxLines = 2,
        )
        HsvSlider(fraction, stops, thumb, onChange, Modifier.weight(1f), label = name)
    }
}
