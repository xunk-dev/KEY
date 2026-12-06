package com.spacekeyboard.keyboard.core.layout

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomRowAlignmentTest {
    private val ids = listOf("en", "az", "ar", "ar_ios", "ar_ten", "fa", "ar_plain", "sym")

    private fun load(id: String): LayoutSpec =
        LayoutParser.parse(File("src/main/res/raw/layout_$id.json").readText(Charsets.UTF_8))

    private fun total(row: List<KeySpec>): Double = row.sumOf { it.weight.toDouble() }

    @Test
    fun enterSitsUnderDeleteAndTheBottomRowFillsTheSameWidth() {
        ids.forEach { id ->
            val rows = load(id).rows
            val above = rows[rows.size - 2]
            val bottom = rows.last()
            assertEquals("$id: row total", total(above), total(bottom), TOLERANCE)
            assertEquals("$id: last key above", KeyAction.DELETE, above.last().action)
            assertEquals("$id: last bottom key", KeyAction.ENTER, bottom.last().action)
            assertEquals("$id: Enter is as wide as Delete", above.last().weight.toDouble(), bottom.last().weight.toDouble(), TOLERANCE)
        }
    }

    @Test
    fun bottomKeysAreSmallButReadableAndTheSpaceBarIsTheWidest() {
        ids.forEach { id ->
            val bottom = load(id).rows.last()
            val sum = total(bottom)
            val space = bottom.first { it.action == KeyAction.SPACE }
            bottom.filter { it.action != KeyAction.SPACE }.forEach { key ->
                assertTrue("$id ${key.id} is under ${MIN_SHARE * 100}% of the row", key.weight / sum >= MIN_SHARE - TOLERANCE)
            }
            assertTrue("$id: space bar is the widest key", bottom.all { it.weight <= space.weight })
        }
    }

    private companion object {
        const val TOLERANCE = 0.004
        const val MIN_SHARE = 0.08
    }
}
