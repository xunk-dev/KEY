package com.spacekeyboard.keyboard.core.layout

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolsBottomRowTest {
    private val letterFiles = listOf("ar", "ar_ten", "ar_ios", "ar_plain", "en", "az")

    private fun load(file: String): LayoutSpec =
        LayoutParser.parse(File("src/main/res/raw/layout_$file.json").readText(Charsets.UTF_8))

    private fun share(row: List<KeySpec>, key: KeySpec): Double = key.weight / row.sumOf { it.weight.toDouble() }

    @Test
    fun symbolsBottomRowHasTheSameSixKeysAsTheLetters() {
        val bottom = load("sym").rows.last()
        assertEquals(
            listOf(KeyAction.NUMBERS, KeyAction.SYMBOLS, KeyAction.COMMIT, KeyAction.SPACE, KeyAction.COMMIT, KeyAction.ENTER),
            bottom.map { it.action },
        )
    }

    @Test
    fun calculatorKeyReplacesTheNumbersKeyAboveTheBottomRow() {
        val above = load("sym").rows[3]
        assertEquals(KeyAction.CALCULATOR, above.first().action)
        assertEquals(1, load("sym").rows.flatten().count { it.action == KeyAction.CALCULATOR })
        assertEquals(1, load("sym").rows.flatten().count { it.action == KeyAction.SYMBOLS })
    }

    @Test
    fun bottomRowKeepsItsSizeAndPlaceWhenThePageChanges() {
        letterFiles.forEach { file ->
            val letters = load(file)
            val aligned = PageRows.alignBottom(load("sym"), letters)
            val from = letters.rows.last()
            val to = aligned.rows.last()
            val pairs = listOf(0 to 0, 1 to 1, 2 to 2, from.size - 2 to to.size - 2, from.size - 1 to to.size - 1)
            pairs.forEach { (a, b) ->
                assertEquals("$file key $a", share(from, from[a]), share(to, to[b]), 0.001)
            }
            val spaceFrom = from.first { it.action == KeyAction.SPACE }
            val spaceTo = to.first { it.action == KeyAction.SPACE }
            assertEquals("$file space", share(from, spaceFrom), share(to, spaceTo), 0.001)
            assertEquals(from.indexOf(spaceFrom), to.indexOf(spaceTo))
        }
    }

    @Test
    fun rowsKeepEqualTotalAndTheRowsAboveAreUntouched() {
        letterFiles.forEach { file ->
            val aligned = PageRows.alignBottom(load("sym"), load(file))
            val totals = aligned.rows.map { row -> row.sumOf { it.weight.toDouble() } }
            totals.forEach { assertEquals(file, totals.first(), it, 0.001) }
            assertEquals(file, load("sym").rows.dropLast(1), aligned.rows.dropLast(1))
        }
    }

    @Test
    fun withoutLettersThePageIsUnchanged() {
        val sym = load("sym")
        assertEquals(sym, PageRows.alignBottom(sym, null))
    }

    private fun tall(file: String): LayoutSpec {
        val base = load(file)
        return base.withNumberRow(NumberRow.digits(base.id, false), NumberRow.alternates(base.id, false), NumberRow.extra(base.id, base.rows.first().size))
    }

    private fun page(file: String, numberRow: Boolean): LayoutSpec {
        val letters = if (numberRow) tall(file) else load(file)
        return PageRows.alignBottom(PageRows.matchColumns(PageRows.symbols(load("sym"), numberRow), letters), letters)
    }

    @Test
    fun arabicSymbolsPageHasTheSameColumnsAsTheArabicLetters() {
        listOf(true, false).forEach { numberRow ->
            listOf("ar", "ar_ios").forEach { file ->
                val letters = if (numberRow) tall(file) else load(file)
                val symbols = page(file, numberRow)
                assertEquals(letters.rows.size, symbols.rows.size)
                symbols.rows.forEachIndexed { i, row ->
                    assertEquals("$file $i count", letters.rows[i].size, row.size)
                    row.forEachIndexed { c, key ->
                        assertEquals("$file $i/$c", share(letters.rows[i], letters.rows[i][c]), share(row, key), 0.001)
                    }
                }
            }
        }
    }

    @Test
    fun englishSymbolsPageKeepsItsTenColumns() {
        listOf(true, false).forEach { numberRow ->
            val symbols = page("en", numberRow)
            val raw = PageRows.symbols(load("sym"), numberRow)
            assertEquals(raw.rows.dropLast(1), symbols.rows.dropLast(1))
        }
    }

    @Test
    fun extraSymbolsHaveUniqueIdsAndAreTyped() {
        val keys = page("ar", true).rows.flatten()
        assertEquals(keys.size, keys.map { it.id }.toSet().size)
        assertTrue(keys.filter { it.id.startsWith("sym_x") }.all { it.action == KeyAction.COMMIT })
    }
}
