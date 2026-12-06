package com.spacekeyboard.keyboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import kotlin.math.PI
import kotlin.math.sin

private const val CYCLE_MS = 2600
private const val SCRIM_ALPHA = 0.66f
private const val MOVE_SPAN = 0.5f
private const val HOLD_END = 0.3f

internal enum class Region { BAR, KEYS, ALL }

internal enum class Coach(val key: String, val text: Int, val region: Region, val longPress: Boolean, val success: Int?) {
    BAR("coach_bar", R.string.coach_bar, Region.BAR, true, R.string.coach_bar_success),
    KEYS("coach_keys", R.string.coach_keys, Region.KEYS, false, R.string.coach_keys_success),
    COMPARE("coach_compare", R.string.coach_compare, Region.ALL, true, null),
}

internal fun coachFor(tab: CustomizeTab): Coach = when (tab) {
    CustomizeTab.TOOLS -> Coach.BAR
    CustomizeTab.KEYS -> Coach.KEYS
    else -> Coach.COMPARE
}

@Composable
internal fun BoxScope.CoachOverlay(coach: Coach, barPx: Float, celebrate: Boolean = false, onDone: () -> Unit = {}) {
    val accent = SpaceTheme.colors.primary
    val cycle by rememberInfiniteTransition(label = "coach").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(CYCLE_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "coachCycle",
    )
    Spacer(
        Modifier
            .matchParentSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawBehind { drawCoach(coach, hole(coach.region, size, barPx), accent, if (celebrate) 0f else cycle, !celebrate) },
    )
    if (coach.region == Region.BAR) {
        val barDp = with(LocalDensity.current) { barPx.toDp() }
        Column(Modifier.matchParentSize()) {
            Spacer(Modifier.fillMaxWidth().height(barDp))
            BarLesson(cycle, celebrate, onDone, Modifier.fillMaxWidth().weight(1f))
        }
    } else if (coach.region == Region.KEYS) {
        val barDp = with(LocalDensity.current) { barPx.toDp() }
        KeysLesson(coach, celebrate, onDone, Modifier.fillMaxWidth().height(barDp))
    }
}

@Composable
private fun KeysLesson(coach: Coach, celebrate: Boolean, onDone: () -> Unit, modifier: Modifier) {
    val colors = SpaceTheme.colors
    Row(
        modifier
            .pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            }
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val text = if (celebrate) coach.success ?: coach.text else R.string.coach_keys_short
        SpaceText(stringResource(text), SpaceTheme.typography.bodySmall, Modifier.weight(1f), Color.White, 2)
        if (!celebrate) {
            SpaceText(
                stringResource(R.string.coach_done),
                SpaceTheme.typography.label,
                Modifier.clip(RoundedCornerShape(10.dp)).background(colors.primary).clickable(role = Role.Button, onClick = onDone).padding(horizontal = 16.dp, vertical = 7.dp),
                colors.onPrimary,
            )
        }
    }
}

@Composable
private fun BarLesson(cycle: Float, celebrate: Boolean, onDone: () -> Unit, modifier: Modifier) {
    val colors = SpaceTheme.colors
    Box(
        modifier
            .pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (celebrate) {
                SpaceText(stringResource(R.string.coach_bar_success), SpaceTheme.typography.titleSmall, color = Color.White)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    LessonStep(1, R.string.coach_bar_step_hold, cycle < HOLD_END)
                    LessonStep(2, R.string.coach_bar_step_drag, cycle >= HOLD_END)
                }
                SpaceText(stringResource(R.string.coach_bar_try), SpaceTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                SpaceText(
                    stringResource(R.string.coach_done),
                    SpaceTheme.typography.label,
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primary)
                        .clickable(role = Role.Button, onClick = onDone)
                        .padding(horizontal = 22.dp, vertical = 9.dp),
                    colors.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun LessonStep(number: Int, text: Int, current: Boolean) {
    val colors = SpaceTheme.colors
    val alpha = if (current) 1f else 0.5f
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(if (current) colors.primary else Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            SpaceText(number.toString(), SpaceTheme.typography.label, color = if (current) colors.onPrimary else Color.White)
        }
        SpaceText(stringResource(text), SpaceTheme.typography.bodySmall, color = Color.White.copy(alpha = alpha))
    }
}

private fun hole(region: Region, size: Size, bar: Float): Rect = when (region) {
    Region.BAR -> Rect(0f, 0f, size.width, bar)
    Region.KEYS -> Rect(0f, bar, size.width, size.height)
    Region.ALL -> Rect(0f, 0f, size.width, size.height)
}

private fun DrawScope.drawCoach(coach: Coach, hole: Rect, accent: Color, cycle: Float, finger: Boolean) {
    drawRect(Color.Black.copy(alpha = SCRIM_ALPHA))
    val radius = CornerRadius(12.dp.toPx())
    drawRoundRect(Color.Black, hole.topLeft, hole.size, radius, blendMode = BlendMode.Clear)
    val pulse = 0.5f + 0.5f * sin(cycle * 2f * PI.toFloat())
    drawRoundRect(accent.copy(alpha = 0.5f + 0.5f * pulse), hole.topLeft, hole.size, radius, style = Stroke(2.dp.toPx()))
    if (finger) drawFinger(coach, hole, accent, cycle)
}

private fun DrawScope.drawFinger(coach: Coach, hole: Rect, accent: Color, cycle: Float) {
    val (from, to) = fingerPath(coach.region, hole)
    val start = if (coach.longPress) 0.3f else 0.1f
    val move = if (coach.region == Region.ALL) 0f else ((cycle - start) / MOVE_SPAN).coerceIn(0f, 1f)
    val at = Offset(from.x + (to.x - from.x) * move, from.y + (to.y - from.y) * move)
    val ring = if (coach.longPress && cycle < start) 14.dp.toPx() + 14.dp.toPx() * (cycle / start) else 22.dp.toPx()
    val fade = if (cycle > 0.9f) (1f - cycle) * 10f else 1f
    drawCircle(accent.copy(alpha = 0.35f * fade), ring, at)
    drawCircle(Color.White.copy(alpha = 0.92f * fade), 11.dp.toPx(), at)
}

private fun fingerPath(region: Region, hole: Rect): Pair<Offset, Offset> {
    val w = hole.width
    val h = hole.height
    return when (region) {
        Region.BAR -> Offset(hole.left + w * 0.25f, hole.center.y) to Offset(hole.left + w * 0.7f, hole.center.y)
        Region.KEYS -> Offset(hole.left + w * 0.3f, hole.top + h * 0.3f) to Offset(hole.left + w * 0.7f, hole.top + h * 0.7f)
        Region.ALL -> hole.center to hole.center
    }
}
