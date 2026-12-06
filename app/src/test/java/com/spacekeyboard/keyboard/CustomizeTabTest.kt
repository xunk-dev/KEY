package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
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
}
