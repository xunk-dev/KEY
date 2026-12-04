package com.spacekeyboard.keyboard.core.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class KeyFinishTest {
    @Test
    fun everyFinishIsFoundByItsId() {
        KeyFinish.entries.forEach { assertSame(it, KeyFinish.byId(it.id)) }
    }

    @Test
    fun idsAreUnique() {
        val ids = KeyFinish.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun theDefaultIsGlass() {
        assertSame(KeyFinish.GLASS, KeyFinish.default)
    }

    @Test
    fun unknownOrMissingIdsFallBackToTheDefault() {
        assertSame(KeyFinish.default, KeyFinish.byId(null))
        assertSame(KeyFinish.default, KeyFinish.byId(""))
        assertSame(KeyFinish.default, KeyFinish.byId("chrome"))
        assertSame(KeyFinish.default, KeyFinish.byId("GLASS"))
    }
}
