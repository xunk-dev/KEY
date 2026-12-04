package com.spacekeyboard.keyboard.core.layout

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardWidthTest {
    private fun load(file: String): LayoutSpec =
        LayoutParser.parse(File("src/main/res/raw/layout_$file.json").readText(Charsets.UTF_8))

    private fun input(factor: Float) = GeometryInput(1080f, 800f, 11f, PanelMode.NORMAL, 80, 10, columnFactor = factor)

    private fun letterCardWidth(file: String): Float {
        val spec = load(file)
        val placed = KeyboardGeometry.place(spec, input(spec.widthFactor()))
        return placed.keys.first { it.slot.row == 0 && it.slot.col == 1 }.box.width
    }

    @Test
    fun englishAndArabicLetterCardsHaveTheSameWidth() {
        assertEquals(letterCardWidth("ar"), letterCardWidth("en"), 0.01f)
        assertEquals(letterCardWidth("ar"), letterCardWidth("ar_ten"), 0.01f)
        assertEquals(letterCardWidth("ar"), letterCardWidth("az"), 0.01f)
    }

    @Test
    fun symbolsPageHasTheSameCardWidthInBothLanguages() {
        val english = PageRows.symbols(load("sym"), false)
        val arabic = PageRows.matchColumns(english, load("ar"))
        fun width(spec: LayoutSpec) =
            KeyboardGeometry.place(spec, input(spec.widthFactor())).keys.first { it.slot.row == 0 && it.slot.col == 1 }.box.width
        assertEquals(width(arabic), width(english), 0.01f)
    }

    @Test
    fun bigKeyLayoutsAndPersianKeepTheFullWidth() {
        listOf("ar_plain", "ar_pair", "fa", "num", "edit").forEach { assertEquals(it, 1f, load(it).widthFactor(), 0f) }
    }

    @Test
    fun marginsStayTappable() {
        val spec = load("en")
        val placed = KeyboardGeometry.place(spec, input(spec.widthFactor()))
        listOf(0, 2, 3).forEach { row ->
            val line = placed.keys.filter { it.slot.row == row }
            assertEquals(0f, line.minOf { it.cell.left }, 0.01f)
            assertEquals(1080f, line.maxOf { it.cell.right }, 0.01f)
        }
        assertTrue(placed.keys.all { it.box.left >= 1080f / 22f - 0.01f })
    }
}
