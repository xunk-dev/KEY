package com.spacekeyboard.keyboard.core.layout

object KeyboardGeometry {
    private const val EDGE = 0.0001f

    fun place(layout: LayoutSpec, input: GeometryInput): Placement {
        val full = Box(0f, 0f, input.width, input.height)
        val fraction = input.oneHandPercent / 100f
        val area = when (input.mode) {
            PanelMode.ONE_HAND_LEFT -> full.copy(right = input.width * fraction)
            PanelMode.ONE_HAND_RIGHT -> full.copy(left = input.width * (1f - fraction))
            PanelMode.NORMAL -> narrowed(centered(full, input.widthPercent), input.columnFactor)
            else -> full
        }
        val margin = input.mode == PanelMode.NORMAL && area.left > centered(full, input.widthPercent).left
        val outer = if (input.mode == PanelMode.NORMAL) centered(full, input.widthPercent) else area
        val placed = ArrayList<PlacedKey>()
        val lastRow = layout.rows.lastIndex
        val rowHeight = (input.height - input.bottomInset) / layout.rows.size
        layout.rows.forEachIndexed { r, row ->
            val last = r == lastRow
            val band = Box(area.left, r * rowHeight, area.right, if (last) input.height else (r + 1) * rowHeight)
            val laid = if (last) band.copy(left = band.left + input.edgeInset, right = band.right - input.edgeInset) else band
            val cells = if (input.mode == PanelMode.SPLIT) splitRow(row, laid, input.splitGapPercent) else straightRow(row, laid)
            val first = cells.minOfOrNull { it.box.left } ?: 0f
            val end = cells.maxOfOrNull { it.box.right } ?: 0f
            val lone = input.mode == PanelMode.SPLIT && cells.size == 1
            val edges = Edges(first, end, band, outer, margin, last, lone)
            cells.forEach { cell ->
                val box = cell.box.inset(input.gap / 2f)
                val shown = if (last) box.copy(bottom = box.bottom - input.bottomInset) else box
                placed += PlacedKey(cell.key, SlotRef(r, cell.col), hitBox(cell, edges), shown)
            }
        }
        if (input.mode == PanelMode.ONE_HAND_LEFT || input.mode == PanelMode.ONE_HAND_RIGHT) placed += rail(input, full, area)
        return Placement(placed.filter { it.key.visible })
    }

    private class Cell(val key: KeySpec, val col: Int, val box: Box)

    private class Edges(
        val first: Float,
        val end: Float,
        val band: Box,
        val outer: Box,
        val margin: Boolean,
        val last: Boolean,
        val lone: Boolean,
    )

    private fun hitBox(cell: Cell, e: Edges): Box {
        if (e.lone) return cell.box
        val widen = e.margin || e.last
        val atFirst = widen && cell.box.left <= e.first + EDGE
        val atEnd = widen && cell.box.right >= e.end - EDGE
        val left = if (atFirst) (if (e.margin) e.outer.left else e.band.left) else cell.box.left
        val right = if (atEnd) (if (e.margin) e.outer.right else e.band.right) else cell.box.right
        return cell.box.copy(left = left, right = right)
    }

    private fun straightRow(row: List<KeySpec>, band: Box): List<Cell> {
        val total = row.sumOf { it.weight.toDouble() }.toFloat()
        var left = band.left
        return row.mapIndexed { col, key ->
            val width = band.width * key.weight / total
            Cell(key, col, band.copy(left = left, right = left + width)).also { left += width }
        }
    }

    private class Part(val key: KeySpec, val col: Int, val from: Float, val to: Float)

    private fun splitRow(row: List<KeySpec>, band: Box, gapPercent: Int): List<Cell> {
        val total = row.sumOf { it.weight.toDouble() }.toFloat()
        val mid = total / 2f
        val left = ArrayList<Part>()
        val right = ArrayList<Part>()
        var start = 0f
        row.forEachIndexed { col, key ->
            val from = start
            val to = start + key.weight
            start = to
            when {
                to <= mid + EDGE -> left += Part(key, col, from, to)
                from >= mid - EDGE -> right += Part(key, col, from, to)
                key.splittable -> {
                    left += Part(key, col, from, mid)
                    right += Part(key, col, mid, to)
                }
                (from + to) / 2f < mid -> left += Part(key, col, from, to)
                else -> right += Part(key, col, from, to)
            }
        }
        val gap = band.width * gapPercent / 100f
        val sideWidth = (band.width - gap) / 2f
        return placeSide(left, band, band.left, sideWidth) + placeSide(right, band, band.left + sideWidth + gap, sideWidth)
    }

    private fun placeSide(parts: List<Part>, band: Box, origin: Float, width: Float): List<Cell> {
        val total = parts.sumOf { (it.to - it.from).toDouble() }.toFloat()
        if (total <= 0f) return emptyList()
        var left = origin
        return parts.map { part ->
            val w = width * (part.to - part.from) / total
            Cell(part.key, part.col, band.copy(left = left, right = left + w)).also { left += w }
        }
    }

    private fun narrowed(area: Box, factor: Float): Box {
        val f = factor.coerceIn(Limits.FACTOR_MIN, 1f)
        val inset = area.width * (1f - f) / 2f
        return area.copy(left = area.left + inset, right = area.right - inset)
    }

    private fun centered(full: Box, percent: Int): Box {
        val inset = full.width * (Limits.WIDTH_MAX - percent.coerceIn(Limits.WIDTH_MIN, Limits.WIDTH_MAX)) / (2f * Limits.WIDTH_MAX)
        return full.copy(left = full.left + inset, right = full.right - inset)
    }

    private fun rail(input: GeometryInput, full: Box, area: Box): List<PlacedKey> {
        val onLeft = area.left > full.left
        val strip = if (onLeft) full.copy(right = area.left) else full.copy(left = area.right)
        val expand = KeySpec("rail_expand", if (onLeft) "‹" else "›", KeyAction.EXPAND, 1f, false)
        val flip = KeySpec("rail_flip", "", KeyAction.FLIP, 1f, false)
        val half = strip.height / 2f
        return listOf(expand, flip).mapIndexed { index, key ->
            val cell = strip.copy(top = index * half, bottom = (index + 1) * half)
            PlacedKey(key, SlotRef(-1, index), cell, cell.inset(input.gap / 2f))
        }
    }
}
