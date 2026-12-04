package com.spacekeyboard.keyboard.core.layout

import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomRowAlignmentTest {
    private fun load(id: String): LayoutSpec =
        LayoutParser.parse(File("src/main/res/raw/layout_$id.json").readText(Charsets.UTF_8))

    private fun edges(row: List<KeySpec>): List<Double> {
        var x = 0.0
        return listOf(0.0) + row.map { key -> x += key.weight.toDouble(); x }
    }

    @Test
    fun everyBottomKeyStartsAndEndsOnAColumnEdgeOfTheRowAbove() {
        listOf("en", "az", "ar", "ar_ios", "ar_ten", "fa", "ar_plain", "sym").forEach { id ->
            val rows = load(id).rows
            val above = edges(rows[rows.size - 2])
            edges(rows.last()).forEach { edge ->
                assertTrue("$id: bottom edge $edge has no column above", above.any { abs(it - edge) < TOLERANCE })
            }
        }
    }

    @Test
    fun symbolsNumbersCommaAndPeriodAreAsWideAsALetterKey() {
        listOf("en", "az", "ar", "ar_ios", "ar_ten", "fa", "ar_plain").forEach { id ->
            val rows = load(id).rows
            val letter = rows[1].filter { it.action == KeyAction.COMMIT }.minOf { it.weight }
            rows.last().filter { it.action != KeyAction.SPACE }.forEach { key ->
                assertTrue("$id ${key.id} is narrower than a letter key", key.weight >= letter - TOLERANCE.toFloat())
            }
        }
    }

    private companion object {
        const val TOLERANCE = 0.004
    }
}
