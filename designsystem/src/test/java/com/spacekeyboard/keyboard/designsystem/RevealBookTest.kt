package com.spacekeyboard.keyboard.designsystem

import com.spacekeyboard.keyboard.designsystem.motion.RevealBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RevealBookTest {
    private fun keys(book: RevealBook<String>, items: List<String>) = book.merge(items) { it }.map { it.key }

    @Test
    fun theFirstListDoesNotAnimate() {
        val slots = RevealBook<String>().merge(listOf("a", "b")) { it }
        assertTrue(slots.none { it.appear })
        assertTrue(slots.all { it.visible && it.delayMs == 0 })
    }

    @Test
    fun newEntriesOpenOneAfterAnotherSeventyMillisecondsApart() {
        val book = RevealBook<String>()
        book.merge(listOf("a")) { it }
        val slots = book.merge(listOf("a", "b", "c")) { it }
        assertFalse(slots[0].appear)
        assertEquals(listOf(true, true), slots.drop(1).map { it.appear })
        assertEquals(listOf(0, 70), slots.drop(1).map { it.delayMs })
    }

    @Test
    fun aRemovedEntryStaysInPlaceUntilItIsDropped() {
        val book = RevealBook<String>()
        book.merge(listOf("a", "b", "c")) { it }
        val slots = book.merge(listOf("a", "c")) { it }
        assertEquals(listOf("a", "b", "c"), slots.map { it.key })
        assertEquals(listOf(true, false, true), slots.map { it.visible })
        assertTrue(book.drop(slots[1]))
        assertEquals(listOf("a", "c"), keys(book, listOf("a", "c")))
    }

    @Test
    fun aVisibleEntryCannotBeDropped() {
        val book = RevealBook<String>()
        val slots = book.merge(listOf("a")) { it }
        assertFalse(book.drop(slots[0]))
    }

    @Test
    fun anEntryThatReturnsWhileClosingOpensAgain() {
        val book = RevealBook<String>()
        book.merge(listOf("a", "b")) { it }
        book.merge(listOf("a")) { it }
        val slots = book.merge(listOf("a", "b")) { it }
        assertTrue(slots.all { it.visible })
        assertEquals(2, slots.size)
    }

    @Test
    fun severalRemovedEntriesKeepTheirOrder() {
        val book = RevealBook<String>()
        book.merge(listOf("a", "b", "c", "d")) { it }
        val slots = book.merge(listOf("a", "d")) { it }
        assertEquals(listOf("a", "b", "c", "d"), slots.map { it.key })
    }

    @Test
    fun aLateArrivingListStaggersAtMostEightSteps() {
        val book = RevealBook<Int>()
        book.merge(emptyList()) { it }
        val slots = book.merge((1..30).toList()) { it }
        assertEquals(0, slots.first().delayMs)
        assertEquals(8 * 70, slots.maxOf { it.delayMs })
    }

    @Test
    fun withoutAnimationEntriesComeAndGoAtOnce() {
        val book = RevealBook<String>()
        book.merge(listOf("a", "b")) { it }
        val slots = book.merge(listOf("b", "c"), { it }, animate = false)
        assertEquals(listOf("b", "c"), slots.map { it.key })
        assertTrue(slots.all { it.visible && !it.appear && it.delayMs == 0 })
    }

    @Test
    fun animationResumesAfterAQuietChange() {
        val book = RevealBook<String>()
        book.merge(listOf("a")) { it }
        book.merge(listOf("a", "b"), { it }, animate = false)
        val slots = book.merge(listOf("a", "b", "c")) { it }
        assertEquals(listOf(false, false, true), slots.map { it.appear })
    }
}
