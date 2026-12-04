package com.spacekeyboard.keyboard.core.layout

object PageRows {
    const val SHORT = 4
    const val TALL = 5

    private const val DELETE_PERCENT = 14f
    private const val MIN_BOTTOM = 5

    fun count(numberRow: Boolean): Int = if (numberRow) TALL else SHORT

    fun numbers(base: LayoutSpec, tall: Boolean): LayoutSpec = base

    fun symbols(base: LayoutSpec, tall: Boolean): LayoutSpec {
        if (tall || base.rows.size <= SHORT) return base
        val first = base.rows.first()
        if (!first.all { key -> key.label.length == 1 && key.label[0].isDigit() }) return base
        return LayoutSpec(base.id, base.rows.drop(1))
    }

    fun matchColumns(page: LayoutSpec, letters: LayoutSpec?): LayoutSpec {
        val from = letters?.rows ?: return page
        if (from.size != page.rows.size) return page
        var plain = 0
        val rows = page.rows.mapIndexed { i, row ->
            val digits = row.all { key -> key.label.length == 1 && key.label[0].isDigit() }
            val extras = if (digits) DIGIT_EXTRAS else EXTRAS.getOrElse(plain) { emptyList() }
            if (!digits) plain++
            val wide = from[i]
            val missing = wide.size - row.size
            val skip = i == page.rows.lastIndex || missing <= 0 || missing > extras.size || wide.any { it.action == KeyAction.SPACER }
            if (skip) row else widened(row, wide, extras.take(missing))
        }
        return LayoutSpec(page.id, rows)
    }

    private fun widened(row: List<KeySpec>, wide: List<KeySpec>, extras: List<KeySpec>): List<KeySpec> {
        val last = row.last()
        val keys = if (last.action == KeyAction.DELETE) row.dropLast(1) + extras + last else row + extras
        val total = row.sumOf { it.weight.toDouble() }.toFloat()
        val wideTotal = wide.sumOf { it.weight.toDouble() }.toFloat()
        return keys.mapIndexed { i, key -> key.copy(weight = wide[i].weight * total / wideTotal) }
    }

    private fun extra(id: String, label: String, vararg hold: String) =
        KeySpec(id, label, KeyAction.COMMIT, 1f, false, hold.toList())

    private val DIGIT_EXTRAS = listOf(extra("sym_x0", "\u061F", "@", "?"))
    private val EXTRAS = listOf(
        listOf(extra("sym_x1", "_", "-")),
        listOf(extra("sym_x2", "|", "\\")),
        listOf(extra("sym_x3", "\\", "|"), extra("sym_x4", "\u00F7", "/")),
    )

    fun alignBottom(page: LayoutSpec, letters: LayoutSpec?): LayoutSpec {
        val from = letters?.rows?.lastOrNull() ?: return page
        if (from.size < MIN_BOTTOM || page.rows.size < 2) return page
        val bottom = page.rows.last()
        val first = bottom.getOrNull(0) ?: return page
        val second = bottom.firstOrNull { it.id == "sym_back" } ?: return page
        val comma = bottom.firstOrNull { it.id == "sym_comma" } ?: return page
        val dot = bottom.firstOrNull { it.id == "sym_dot" } ?: return page
        val enter = bottom.firstOrNull { it.action == KeyAction.ENTER } ?: return page
        val space = bottom.firstOrNull { it.action == KeyAction.SPACE } ?: return page
        val pageTotal = bottom.sumOf { it.weight.toDouble() }.toFloat()
        val scale = pageTotal / from.sumOf { it.weight.toDouble() }.toFloat()
        val wanted = mapOf(
            first.id to from[0].weight * scale,
            second.id to from[1].weight * scale,
            comma.id to from[2].weight * scale,
            dot.id to from[from.size - 2].weight * scale,
            enter.id to from.last().weight * scale,
        )
        val fixed = wanted.values.sum()
        val rest = pageTotal - fixed
        if (rest <= 0f) return page
        val newBottom = bottom.map { key ->
            when {
                key.id == space.id -> key.copy(weight = rest)
                else -> wanted[key.id]?.let { key.copy(weight = it) } ?: key
            }
        }
        val rows = page.rows.toMutableList()
        rows[rows.size - 1] = newBottom
        return LayoutSpec(page.id, rows)
    }

    fun edit(base: LayoutSpec, tall: Boolean): LayoutSpec {
        if (!tall || base.rows.size >= TALL) return base
        val byId = base.rows.flatten().associateBy { it.id }
        val select = byId["edit_select"] ?: return base
        val undo = byId["edit_undo"] ?: return base
        val redo = byId["edit_redo"] ?: return base
        val up = byId["edit_up"] ?: return base
        val down = byId["edit_down"] ?: return base
        val delete = byId["delete"] ?: return base
        if (base.rows.size != SHORT) return base
        val sum = total(base)
        val third = sum / 3f
        val deleteWeight = sum * DELETE_PERCENT / 100f
        val arrow = (sum - deleteWeight) / 2f
        val rows = listOf(
            base.rows[0],
            listOf(select, undo, redo).map { it.copy(weight = third) },
            base.rows[1],
            listOf(up.copy(weight = arrow), down.copy(weight = arrow), delete.copy(weight = deleteWeight)),
            base.rows[3],
        )
        return LayoutSpec(base.id, rows)
    }

    private fun total(spec: LayoutSpec): Float = spec.rows.first().sumOf { it.weight.toDouble() }.toFloat()
}
