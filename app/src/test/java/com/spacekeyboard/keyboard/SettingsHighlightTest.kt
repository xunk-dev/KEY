package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHighlightTest {
    @Test
    fun emptyQueryKeepsPlainText() {
        val result = highlight("اهتزاز", "")
        assertEquals("اهتزاز", result.text)
        assertTrue(result.spanStyles.isEmpty())
    }

    @Test
    fun matchingWordGetsOneSpan() {
        val result = highlight("Vibrate on key press", "vib")
        assertEquals(1, result.spanStyles.size)
        assertEquals(0, result.spanStyles.first().start)
        assertEquals(3, result.spanStyles.first().end)
    }

    @Test
    fun foldedArabicLettersStillMatch() {
        val result = highlight("إملاء", "املاء")
        assertEquals(1, result.spanStyles.size)
    }

    @Test
    fun missingWordGivesNoSpan() {
        assertTrue(highlight("Sound", "zzz").spanStyles.isEmpty())
    }
}
