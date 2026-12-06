package com.spacekeyboard.keyboard.core.undo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoStackTest {
    @Test
    fun startsEmpty() {
        val stack = UndoStack(0)
        assertFalse(stack.canUndo)
        assertNull(stack.undo())
        assertEquals(0, stack.current)
    }

    @Test
    fun undoReturnsTheStatesInReverse() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, 5_000)
        stack.record(3, 10_000)
        assertEquals(2, stack.undo())
        assertEquals(1, stack.undo())
        assertEquals(0, stack.undo())
        assertNull(stack.undo())
        assertEquals(0, stack.current)
    }

    @Test
    fun equalStatesAreIgnored() {
        val stack = UndoStack(0)
        stack.record(0, 0)
        assertFalse(stack.canUndo)
        stack.record(1, 100)
        stack.record(1, 5_000)
        assertEquals(1, stack.size)
    }

    @Test
    fun quickChangesMergeIntoOneStep() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, 300)
        stack.record(3, 700)
        assertEquals(1, stack.size)
        assertEquals(0, stack.undo())
    }

    @Test
    fun theWindowSlidesWithEachChange() {
        val stack = UndoStack(0)
        listOf(1, 2, 3, 4, 5).forEachIndexed { i, value -> stack.record(value, i * 700L) }
        assertEquals(1, stack.size)
        assertEquals(5, stack.current)
    }

    @Test
    fun aChangeExactlyAtTheWindowEdgeStillMerges() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, UndoStack.DEFAULT_MERGE_MS)
        assertEquals(1, stack.size)
    }

    @Test
    fun aChangeAfterThePauseStartsANewStep() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, UndoStack.DEFAULT_MERGE_MS + 1)
        assertEquals(2, stack.size)
        assertEquals(1, stack.undo())
    }

    @Test
    fun aBurstThatEndsWhereItStartedLeavesNoStep() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(0, 200)
        assertFalse(stack.canUndo)
        assertEquals(0, stack.current)
    }

    @Test
    fun afterANetZeroBurstTheNextChangeIsItsOwnStep() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(0, 100)
        stack.record(2, 200)
        assertEquals(1, stack.size)
        assertEquals(0, stack.undo())
    }

    @Test
    fun aChangeRightAfterUndoIsANewStep() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, 5_000)
        stack.undo()
        stack.record(9, 5_100)
        assertEquals(2, stack.size)
        assertEquals(1, stack.undo())
    }

    @Test
    fun keepsOnlyTheLatestTwentySteps() {
        val stack = UndoStack(0)
        (1..30).forEach { stack.record(it, it * 10_000L) }
        assertEquals(UndoStack.DEFAULT_LIMIT, stack.size)
        var last: Int? = null
        while (true) last = stack.undo() ?: break
        assertEquals(10, last)
    }

    @Test
    fun clearDropsTheHistoryButKeepsTheCurrentState() {
        val stack = UndoStack(0)
        stack.record(1, 0)
        stack.record(2, 5_000)
        stack.clear()
        assertFalse(stack.canUndo)
        assertEquals(2, stack.current)
        stack.record(3, 5_100)
        assertTrue(stack.canUndo)
        assertEquals(2, stack.undo())
    }

    @Test
    fun customLimitAndWindowAreHonoured() {
        val stack = UndoStack(0, limit = 2, mergeWindowMs = 10)
        stack.record(1, 0)
        stack.record(2, 100)
        stack.record(3, 200)
        stack.record(4, 205)
        assertEquals(2, stack.size)
        assertEquals(2, stack.undo())
        assertEquals(1, stack.undo())
        assertNull(stack.undo())
    }

    @Test(expected = IllegalArgumentException::class)
    fun aLimitBelowOneIsRejected() {
        UndoStack(0, limit = 0)
    }
}
