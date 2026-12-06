package com.spacekeyboard.keyboard.images

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageStatusTest {
    @Test
    fun statusFollowsTheCount() {
        assertEquals(ImageStatus.EMPTY, ImageStatus.of(0))
        assertEquals(ImageStatus.NORMAL, ImageStatus.of(1))
        assertEquals(ImageStatus.NORMAL, ImageStatus.of(ImagePolicy.LIMIT - ImageStatus.NEAR - 1))
        assertEquals(ImageStatus.NEAR_LIMIT, ImageStatus.of(ImagePolicy.LIMIT - ImageStatus.NEAR))
        assertEquals(ImageStatus.NEAR_LIMIT, ImageStatus.of(ImagePolicy.LIMIT - 1))
        assertEquals(ImageStatus.FULL, ImageStatus.of(ImagePolicy.LIMIT))
        assertEquals(ImageStatus.FULL, ImageStatus.of(ImagePolicy.LIMIT + 5))
    }

    @Test
    fun remainingNeverGoesBelowZero() {
        assertEquals(10, ImageStatus.remaining(190))
        assertEquals(1, ImageStatus.remaining(199))
        assertEquals(0, ImageStatus.remaining(200))
        assertEquals(0, ImageStatus.remaining(250))
    }

    @Test
    fun selectionHeaderIsAPromptOnlyAtZero() {
        assertEquals(SelectionHeader.Prompt, SelectionHeader.of(0))
        assertEquals(SelectionHeader.Count(1), SelectionHeader.of(1))
        assertEquals(SelectionHeader.Count(12), SelectionHeader.of(12))
    }

    @Test
    fun arabicPluralCategories() {
        assertEquals(PluralCategory.ZERO, ArabicPlural.category(0))
        assertEquals(PluralCategory.ONE, ArabicPlural.category(1))
        assertEquals(PluralCategory.TWO, ArabicPlural.category(2))
        (3..10).forEach { assertEquals("n=$it", PluralCategory.FEW, ArabicPlural.category(it)) }
        (11..99).forEach { assertEquals("n=$it", PluralCategory.MANY, ArabicPlural.category(it)) }
        assertEquals(PluralCategory.OTHER, ArabicPlural.category(100))
        assertEquals(PluralCategory.OTHER, ArabicPlural.category(101))
        assertEquals(PluralCategory.OTHER, ArabicPlural.category(102))
        assertEquals(PluralCategory.FEW, ArabicPlural.category(103))
        assertEquals(PluralCategory.MANY, ArabicPlural.category(111))
        assertEquals(PluralCategory.OTHER, ArabicPlural.category(200))
    }

    @Test
    fun arabicPluralForTheScreensRanges() {
        assertEquals(PluralCategory.FEW, ArabicPlural.category(10))
        assertEquals(PluralCategory.MANY, ArabicPlural.category(11))
        assertEquals(PluralCategory.OTHER, ArabicPlural.category(ImagePolicy.LIMIT))
    }

    @Test
    fun selectionToggleAddAndWithin() {
        val a = item("a", ImagePolicy.PNG)
        val b = item("b", ImagePolicy.GIF)
        val c = item("c", ImagePolicy.JPEG)
        var selection = ImageSelection().toggle("a")
        assertTrue(selection.has("a"))
        assertEquals(1, selection.count)
        selection = selection.toggle("a")
        assertFalse(selection.has("a"))
        selection = selection.toggle("b").addAll(listOf(a, b))
        assertEquals(setOf("a", "b"), selection.ids)
        assertEquals(setOf("b"), selection.within(listOf(b, c)).ids)
    }

    @Test
    fun filterCountsFollowTheKind() {
        val items = listOf(item("a", ImagePolicy.PNG), item("b", ImagePolicy.GIF), item("c", ImagePolicy.JPEG), item("d", ImagePolicy.GIF))
        assertEquals(4, items.countOf(ImageFilter.ALL))
        assertEquals(2, items.countOf(ImageFilter.GIF))
        assertEquals(1, items.countOf(ImageFilter.STICKER))
    }

    private fun item(id: String, mime: String) = ImageItem(id, mime, 0L)
}
