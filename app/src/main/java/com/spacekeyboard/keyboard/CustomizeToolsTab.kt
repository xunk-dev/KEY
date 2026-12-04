package com.spacekeyboard.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.spacekeyboard.keyboard.core.layout.DigitsMode
import com.spacekeyboard.keyboard.core.layout.ToolbarItem
import com.spacekeyboard.keyboard.designsystem.components.SpaceText
import com.spacekeyboard.keyboard.designsystem.theme.SpaceTheme
import com.spacekeyboard.keyboard.ime.layout.LayoutController
import com.spacekeyboard.keyboard.ime.layout.rememberLayoutSnapshot
import kotlin.math.roundToInt

internal const val TOOL_COLUMNS = 3
private val CellHeight = 44.dp
private val CellGap = 6.dp
private val CellShape = RoundedCornerShape(12.dp)

internal fun gridTarget(from: Int, dx: Float, dy: Float, pitchX: Float, pitchY: Float, rtl: Boolean, count: Int): Int {
    if (from < 0 || count == 0 || pitchX <= 0f || pitchY <= 0f) return from
    val logicalDx = if (rtl) -dx else dx
    val col = (from % TOOL_COLUMNS + (logicalDx / pitchX).roundToInt()).coerceIn(0, TOOL_COLUMNS - 1)
    val row = (from / TOOL_COLUMNS + (dy / pitchY).roundToInt()).coerceIn(0, (count - 1) / TOOL_COLUMNS)
    return (row * TOOL_COLUMNS + col).coerceAtMost(count - 1)
}

@Composable
internal fun ToolsTab(layouts: LayoutController, onDragging: (Boolean) -> Unit) {
    val prefs = rememberLayoutSnapshot(layouts).prefs
    CustomCard {
        CardHeader(stringResource(R.string.editor_toolbar), layouts::resetToolbar)
        ToolbarGrid(prefs.toolbar, layouts::moveToolbar, onDragging)
        Hint(R.string.cz_tools_hint)
    }
    CustomCard {
        SpaceText(stringResource(R.string.typing_number_row), SpaceTheme.typography.titleSmall)
        SegmentedChoice(DigitsMode.entries, prefs.typing.digits, { it.labelRes }, layouts::setDigitsMode)
    }
    CustomCard { SwitchRow(stringResource(R.string.typing_suggestions), prefs.typing.suggestions, layouts::setSuggestions) }
    TypingCard(layouts)
}

@Composable
private fun ToolbarGrid(items: List<ToolbarItem>, onMove: (Int, Int) -> Unit, onDragging: (Boolean) -> Unit) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val haptics = LocalHapticFeedback.current
    val latest by rememberUpdatedState(items)
    var width by remember { mutableIntStateOf(0) }
    var held by remember { mutableStateOf<ToolbarItem?>(null) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    fun target(): Int {
        val gap = with(density) { CellGap.toPx() }
        val pitchX = (width - gap * (TOOL_COLUMNS - 1)) / TOOL_COLUMNS + gap
        val pitchY = with(density) { CellHeight.toPx() } + gap
        return gridTarget(latest.indexOf(held), drag.x, drag.y, pitchX, pitchY, rtl, latest.size)
    }
    fun finish() {
        val start = latest.indexOf(held)
        val end = target()
        held = null
        drag = Offset.Zero
        onDragging(false)
        if (start >= 0 && end >= 0 && start != end) onMove(start, end)
    }
    Column(Modifier.fillMaxWidth().onSizeChanged { width = it.width }, verticalArrangement = Arrangement.spacedBy(CellGap)) {
        ToolRows(
            items = items,
            held = held,
            landing = if (held != null) target() else -1,
            drag = drag,
            onStart = {
                held = it
                drag = Offset.Zero
                onDragging(true)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDrag = { drag += it },
            onEnd = ::finish,
        )
    }
}

@Composable
private fun ToolRows(
    items: List<ToolbarItem>,
    held: ToolbarItem?,
    landing: Int,
    drag: Offset,
    onStart: (ToolbarItem) -> Unit,
    onDrag: (Offset) -> Unit,
    onEnd: () -> Unit,
) {
    items.chunked(TOOL_COLUMNS).forEachIndexed { row, group ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CellGap)) {
            group.forEachIndexed { col, item ->
                val index = row * TOOL_COLUMNS + col
                val lifted = item == held
                ToolCell(
                    item = item,
                    position = if (lifted) landing + 1 else index + 1,
                    lifted = lifted,
                    landing = held != null && !lifted && index == landing,
                    offset = if (lifted) drag else Offset.Zero,
                    onStart = { onStart(item) },
                    onDrag = onDrag,
                    onEnd = onEnd,
                )
            }
            repeat(TOOL_COLUMNS - group.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun RowScope.ToolCell(
    item: ToolbarItem,
    position: Int,
    lifted: Boolean,
    landing: Boolean,
    offset: Offset,
    onStart: () -> Unit,
    onDrag: (Offset) -> Unit,
    onEnd: () -> Unit,
) {
    val colors = SpaceTheme.colors
    val highlighted = lifted || landing
    Row(
        modifier = Modifier
            .weight(1f)
            .height(CellHeight)
            .zIndex(if (lifted) 1f else 0f)
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .then(if (lifted) Modifier.shadow(10.dp, CellShape) else Modifier)
            .background(if (lifted) colors.primaryContainer else SpaceTheme.look.field, CellShape)
            .border(if (highlighted) 2.dp else 1.dp, if (highlighted) colors.primary else colors.outline, CellShape)
            .pointerInput(item) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onStart() },
                    onDragEnd = onEnd,
                    onDragCancel = onEnd,
                    onDrag = { change, amount ->
                        change.consume()
                        onDrag(amount)
                    },
                )
            }
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpaceText(position.toString(), SpaceTheme.typography.label, Modifier.width(14.dp), color = colors.onSurfaceVariant, maxLines = 1)
        SpaceText(stringResource(item.labelRes), SpaceTheme.typography.label, Modifier.weight(1f), maxLines = 2)
    }
}
