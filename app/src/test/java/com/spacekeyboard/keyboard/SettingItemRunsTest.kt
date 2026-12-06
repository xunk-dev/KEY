package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SettingItemRunsTest {
    private fun item(label: Int, section: Int? = null) = SettingItem(label, section) { }

    @Test
    fun rowsWithTheSameSectionShareOneRun() {
        val runs = listOf(item(1, 10), item(2, 10), item(3, 20), item(4, 20), item(5, 10)).runs()
        assertEquals(listOf(10, 20, 10), runs.map { it.section })
        assertEquals(listOf(2, 2, 1), runs.map { it.items.size })
    }

    @Test
    fun rowsWithoutASectionFormARunWithoutHeading() {
        val runs = listOf(item(1), item(2), item(3, 10)).runs()
        assertNull(runs.first().section)
        assertEquals(2, runs.first().items.size)
        assertEquals(2, runs.size)
    }

    @Test
    fun emptyListHasNoRuns() {
        assertEquals(0, emptyList<SettingItem>().runs().size)
    }

    @Test
    fun needsKeepsTheSectionAndDimsOnlyWhenOff() {
        val child = item(2).under(10).needs(1, active = false)
        assertEquals(10, child.section)
        assertEquals(1, child.dependsOn)
        assertFalse(child.active)
        val moved = listOf(child).under(20).single()
        assertEquals(20, moved.section)
        assertEquals(1, moved.dependsOn)
    }
}
