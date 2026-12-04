package com.spacekeyboard.keyboard.images

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImagePendingTest {
    private val removed = mutableListOf<String>()
    private val pending = PendingRemoval { removed += it }
    private val all = listOf("a", "b", "c", "d", "e").map { ImageItem(it, ImagePolicy.JPEG, 0L) }

    private fun ids(list: List<ImageItem>) = list.map { it.id }

    @Test
    fun stageHidesAndKeepsFilesUntilCommit() {
        val visible = pending.stage(all, setOf("b", "d"))
        assertEquals(listOf("a", "c", "e"), ids(visible))
        assertEquals(2, pending.count)
        assertTrue(removed.isEmpty())
    }

    @Test
    fun undoPutsItemsBackAtTheirPositions() {
        val visible = pending.stage(all, setOf("b", "d", "e"))
        assertEquals(listOf("a", "c"), ids(visible))
        assertEquals(all.map { it.id }, ids(pending.undo(visible)))
        assertTrue(pending.isEmpty)
        assertTrue(removed.isEmpty())
    }

    @Test
    fun undoStillWorksWhenOtherItemsChangedInTheMeantime() {
        val visible = pending.stage(all, setOf("a", "e"))
        val shorter = visible.filter { it.id != "c" }
        assertEquals(listOf("a", "b", "d", "e"), ids(pending.undo(shorter)))
    }

    @Test
    fun commitRemovesEveryStagedFileOnce() {
        pending.stage(all, setOf("a", "c"))
        pending.commit()
        pending.commit()
        assertEquals(listOf("a", "c"), removed)
        assertTrue(pending.isEmpty)
    }

    @Test
    fun aNewStageCommitsThePreviousBatch() {
        val first = pending.stage(all, setOf("a"))
        val second = pending.stage(first, setOf("c"))
        assertEquals(listOf("a"), removed)
        assertEquals(listOf("b", "d", "e"), ids(second))
        assertEquals(1, pending.count)
        assertEquals(listOf("b", "c", "d", "e"), ids(pending.undo(second)))
    }

    @Test
    fun hideFiltersAFreshListingWhileStaged() {
        pending.stage(all, setOf("b"))
        assertEquals(listOf("a", "c", "d", "e"), ids(pending.hide(all)))
        pending.commit()
        assertEquals(all.map { it.id }, ids(pending.hide(all)))
    }

    @Test
    fun stagingNothingIsHarmless() {
        val visible = pending.stage(all, emptySet())
        assertEquals(all.map { it.id }, ids(visible))
        assertTrue(pending.isEmpty)
    }
}
