package com.spacekeyboard.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.core.theme.ColorMath
import com.spacekeyboard.keyboard.core.theme.Hsv
import com.spacekeyboard.keyboard.designsystem.components.LookCard
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

private val WheelSize = 240.dp
private const val HUE_STOPS = 13
private val Swatches = listOf(
    0xFFFFFFFF, 0xFFFF3B30, 0xFFFF9500, 0xFFFFD60A, 0xFF34C759, 0xFF00E5FF, 0xFF0A84FF, 0xFFAF52DE, 0xFFFF2D92,
).map { it.toInt() }

@Composable
internal fun ColorWheelPicker(argb: Int, onChange: (Int) -> Unit) {
    val holder = remember { arrayOf(Hsv.fromArgb(argb)) }
    if (holder[0].toArgb() != ColorMath.opaque(argb)) holder[0] = Hsv.fromArgb(argb)
    val hsv = holder[0]
    val current = rememberUpdatedState(onChange)
    fun update(next: Hsv) {
        holder[0] = next
        current.value(next.toArgb())
    }
    val valueStops = listOf(Color.Black, Color(hsv.with(value = 1f).toArgb()))
    LookCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Wheel(hsv, holder) { update(it) }
            }
            SpaceText(
                text = stringResource(R.string.color_brightness),
                style = SpaceTheme.typography.bodySmall,
                color = SpaceTheme.colors.onSurfaceVariant,
                modifier = Modifier.clearAndSetSemantics { },
            )
            HsvSlider(hsv.value, valueStops, Color(argb), { update(hsv.with(value = it)) }, label = stringResource(R.string.color_brightness))
            SwatchRow(argb) { update(Hsv.fromArgb(it)) }
        }
    }
}

@Composable
private fun Wheel(hsv: Hsv, holder: Array<Hsv>, onPick: (Hsv) -> Unit) {
    val description = stringResource(R.string.trail_wheel_cd)
    val hueStops = remember { List(HUE_STOPS) { Color(Hsv(it * 360f / (HUE_STOPS - 1), 1f, 1f).toArgb()) } }
    val pick = rememberUpdatedState(onPick)
    Canvas(
        Modifier
            .size(WheelSize)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures { pick.value(at(it, size.width.toFloat(), size.height.toFloat(), holder[0].value)) }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { pick.value(at(it, size.width.toFloat(), size.height.toFloat(), holder[0].value)) },
                ) { change, _ ->
                    change.consume()
                    pick.value(at(change.position, size.width.toFloat(), size.height.toFloat(), holder[0].value))
                }
            },
    ) {
        val radius = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Brush.sweepGradient(hueStops, center), radius, center)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), center, radius), radius, center)
        drawCircle(Color.Black.copy(alpha = 1f - hsv.value), radius, center)
        drawCircle(Color(0x33000000), radius, center, style = Stroke(2.dp.toPx()))
        val angle = Math.toRadians(hsv.hue.toDouble())
        val reach = radius * hsv.saturation
        val thumb = Offset(center.x + cos(angle).toFloat() * reach, center.y + sin(angle).toFloat() * reach)
        drawCircle(Color(0x44000000), 16.dp.toPx(), thumb)
        drawCircle(Color.White, 15.dp.toPx(), thumb)
        drawCircle(Color(hsv.toArgb()), 11.dp.toPx(), thumb)
    }
}

private fun at(point: Offset, width: Float, height: Float, value: Float): Hsv {
    val dx = point.x - width / 2f
    val dy = point.y - height / 2f
    val radius = min(width, height) / 2f
    val degrees = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 360f) % 360f
    return Hsv(degrees, (hypot(dx, dy) / radius).coerceIn(0f, 1f), value)
}

@Composable
private fun SwatchRow(selected: Int, onPick: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Swatches.forEach { color ->
            val hex = "#%06X".format(color and 0xFFFFFF)
            val on = ColorMath.opaque(selected) == color
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(if (on) 3.dp else 1.dp, if (on) SpaceTheme.colors.primary else SpaceTheme.colors.outline, CircleShape)
                    .semantics { contentDescription = hex }
                    .clickable(role = Role.Button) { onPick(color) },
            )
        }
    }
}
