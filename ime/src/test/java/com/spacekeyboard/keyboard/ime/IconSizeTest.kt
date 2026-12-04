package com.spacekeyboard.keyboard.ime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconSizeTest {
    private val unit = 154f

    @Test
    fun narrowArabicBottomKeyDrawsTheSameIconAsAWideEnglishOne() {
        val english = fittedIconSize(unit, 133f, 154f)
        val arabic = fittedIconSize(unit, 82f, 154f)
        assertEquals(english, arabic, 0.5f)
    }

    @Test
    fun iconNeverExceedsItsKey() {
        listOf(40f, 60f, 82f, 140f).forEach { width ->
            assertTrue(fittedIconSize(unit, width, 154f) <= width * ICON_MAX_OF_KEY + 0.001f)
        }
    }

    @Test
    fun iconSizeFollowsTheRowHeightNotTheKeyWidth() {
        assertEquals(fittedIconSize(unit, 100f, 154f), fittedIconSize(unit, 140f, 154f), 0.5f)
    }
}
