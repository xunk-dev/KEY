package com.spacekeyboard.keyboard.core.undo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingBatchTest {
    private val removed = mutableListOf<String>()
    private val pending = PendingBatch<String>({ it }) { removed += it }
    private val all = listOf("a", "b", "c", "d", "e")

    @Test
    fun stageHidesAndKeepsUntilCommit() {
        assertEquals(listOf("a", "c", "e"), pending.stage(all, setOf("b", "d")))
        assertEquals(2, pending.count)
        assertTrue(removed.isEmpty())
    }

    @Test
    fun undoRestoresPositions() {
        val visible = pending.stage(all, setOf("b", "d", "e"))
        assertEquals(all, pending.undo(visible))
        assertTrue(pending.isEmpty)
        assertTrue(removed.isEmpty())
    }

    @Test
    fun undoToleratesOtherChanges() {
        val visible = pending.stage(all, setOf("a", "e")).filter { it != "c" }
        assertEquals(listOf("a", "b", "d", "e"), pending.undo(visible))
    }

    @Test
    fun commitRemovesOnce() {
        pending.stage(all, setOf("a", "c"))
        pending.commit()
        pending.commit()
        assertEquals(listOf("a", "c"), removed)
    }

    @Test
    fun newStageCommitsPrevious() {
        val first = pending.stage(all, setOf("a"))
        val second = pending.stage(first, setOf("c"))
        assertEquals(listOf("a"), removed)
        assertEquals(listOf("b", "d", "e"), second)
        assertEquals(listOf("b", "c", "d", "e"), pending.undo(second))
    }

    @Test
    fun hideFiltersFreshListing() {
        pending.stage(all, setOf("b"))
        assertEquals(listOf("a", "c", "d", "e"), pending.hide(all))
        pending.commit()
        assertEquals(all, pending.hide(all))
    }
}
