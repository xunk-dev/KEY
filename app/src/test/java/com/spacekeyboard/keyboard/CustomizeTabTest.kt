package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomizeTabTest {
    @Test
    fun hasElevenTabsInDesignOrder() {
        val names = CustomizeTab.entries.map { it.name }
        assertEquals(
            listOf("STYLE", "COLORS", "TRAIL", "SHAPE", "FONT", "ORDER", "KEYS", "TOOLS", "TOUCH", "SOUND", "CLICKS"),
            names,
        )
    }

    @Test
    fun everyTabHasItsOwnIconAndLabel() {
        val tabs = CustomizeTab.entries
        assertEquals(tabs.size, tabs.map { it.icon }.distinct().size)
        assertEquals(tabs.size, tabs.map { it.label }.distinct().size)
    }

    @Test
    fun gridTargetStaysInsideTheGrid() {
        assertEquals(0, gridTarget(0, -500f, -500f, 100f, 50f, false, 12))
        assertEquals(11, gridTarget(11, 500f, 500f, 100f, 50f, false, 12))
    }

    @Test
    fun gridTargetMovesOneCellPerPitch() {
        assertEquals(1, gridTarget(0, 100f, 0f, 100f, 50f, false, 12))
        assertEquals(3, gridTarget(0, 0f, 50f, 100f, 50f, false, 12))
        assertEquals(4, gridTarget(0, 100f, 50f, 100f, 50f, false, 12))
    }

    @Test
    fun gridTargetMirrorsInRtl() {
        assertEquals(1, gridTarget(0, -100f, 0f, 100f, 50f, true, 12))
        assertEquals(0, gridTarget(1, 100f, 0f, 100f, 50f, true, 12))
    }

    @Test
    fun gridTargetNeverPointsPastTheLastItem() {
        assertTrue(gridTarget(7, 200f, 200f, 100f, 50f, false, 10) <= 9)
    }
}
