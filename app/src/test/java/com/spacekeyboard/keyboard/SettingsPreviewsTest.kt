package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsPreviewsTest {
    @Test
    fun everyPreviewHasItsOwnDescription() {
        val ids = PreviewKind.entries.map { it.description }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun allTwentyTwoPreviewsAreDeclared() {
        assertEquals(22, PreviewKind.entries.size)
    }
}
