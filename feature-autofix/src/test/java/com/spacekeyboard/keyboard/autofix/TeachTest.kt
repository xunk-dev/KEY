package com.spacekeyboard.keyboard.autofix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeachTest {
    @Test
    fun taughtWordIsFixedAtEveryLevel() {
        AutoFixLevel.entries.forEach { level ->
            val model = ErrorModel()
            assertTrue(model.teachWord("مدرسه", "مدرسة", 0))
            assertEquals(level.id, "مدرسة", model.wordFix("مدرسه", level))
        }
    }

    @Test
    fun taughtWordAppearsAsActiveInTheLearnedList() {
        val model = ErrorModel()
        model.teachWord("مدرسه", "مدرسة", 0)
        val item = LearnedView.list(model, AutoFixLevel.GENTLE).single()
        assertTrue(item.active)
    }

    @Test
    fun rejectsShortSameOrSpacedInput() {
        val model = ErrorModel()
        assertFalse(model.teachWord("هه", "هذا", 0))
        assertFalse(model.teachWord("مدرسة", "مدرسة", 0))
        assertFalse(model.teachWord("مدرسه جميلة", "مدرسة", 0))
        assertFalse(model.teachWord("مدرسه", "", 0))
        assertTrue(model.isEmpty())
    }
}
