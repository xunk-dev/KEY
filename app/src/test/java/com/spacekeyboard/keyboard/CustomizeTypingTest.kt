package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.core.layout.TypingPrefs
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomizeTypingTest {
    @Test
    fun theFourOptionsOfTheCardDefaultToOn() {
        val typing = TypingPrefs()
        assertTrue(typing.autoCapitalize)
        assertTrue(typing.doubleSpace)
        assertTrue(typing.touchAssist)
        assertTrue(typing.glide)
    }
}
