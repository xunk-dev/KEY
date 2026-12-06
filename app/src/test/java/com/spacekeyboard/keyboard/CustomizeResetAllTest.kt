package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizeResetAllTest {
    @Test
    fun resetsLayoutsBeforeColorsAndExactlyOnce() {
        val calls = ArrayList<String>()
        resetEverything({ calls += "layouts" }, { calls += "colors" })
        assertEquals(listOf("layouts", "colors"), calls)
    }
}
