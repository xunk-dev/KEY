package com.spacekeyboard.keyboard.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipCustomWindowTest {
    @Test
    fun customWindowUsesItsOwnSpan() {
        val two = CustomSpan(2, hours = true)
        assertTrue(UnlockWindow.CUSTOM.isOpen(0, 7_199_999, two))
        assertFalse(UnlockWindow.CUSTOM.isOpen(0, 7_200_000, two))
        assertFalse(UnlockWindow.CUSTOM.isOpen(null, 10, two))
    }

    @Test
    fun fixedWindowsIgnoreTheCustomSpan() {
        val huge = CustomSpan(999, hours = true)
        assertFalse(UnlockWindow.FIVE_MINUTES.isOpen(0, 300_000, huge))
        assertEquals(300_000L, UnlockWindow.FIVE_MINUTES.span(huge))
        assertEquals(0L, UnlockWindow.EVERY_TIME.span(huge))
    }

    @Test
    fun newWindowsHaveStableIds() {
        assertEquals(UnlockWindow.THIRTY_MINUTES, UnlockWindow.byId("30m"))
        assertEquals(UnlockWindow.THREE_HOURS, UnlockWindow.byId("3h"))
        assertEquals(UnlockWindow.CUSTOM, UnlockWindow.byId("custom"))
        assertEquals(1_800_000L, UnlockWindow.THIRTY_MINUTES.millis)
        assertEquals(10_800_000L, UnlockWindow.THREE_HOURS.millis)
    }

    @Test
    fun stepperMovesByFiveMinutesOrOneHourAndStaysInRange() {
        assertEquals(CustomSpan(50, false), CustomSpan(45, false).more())
        assertEquals(CustomSpan(40, false), CustomSpan(45, false).less())
        assertEquals(CustomSpan(1, false), CustomSpan(1, false).less())
        assertEquals(CustomSpan(1, false), CustomSpan(3, false).less())
        assertEquals(CustomSpan(3, true), CustomSpan(2, true).more())
        assertEquals(CustomSpan(999, true), CustomSpan(999, true).more())
        assertEquals(CustomSpan(999, false), CustomSpan(997, false).more())
        assertEquals(CustomSpan(45, true), CustomSpan(45, false).inHours(true))
        assertEquals(CustomSpan.MIN, CustomSpan.of(-4, false).value)
        assertEquals(CustomSpan.MAX, CustomSpan.of(5000, true).value)
    }

    @Test
    fun spanInMilliseconds() {
        assertEquals(2_700_000L, CustomSpan(45, false).millis)
        assertEquals(10_800_000L, CustomSpan(3, true).millis)
    }

    @Test
    fun sessionRelocksAtTheCustomDeadline() {
        val session = ClipSession().withSettings(true, UnlockWindow.CUSTOM, CustomSpan(10, false)).copy(unlockedAt = 1_000L)
        assertTrue(session.isOpen(1_000L + 599_999L))
        assertFalse(session.isOpen(1_000L + 600_000L))
        assertEquals(601_000L, session.relockAt(2_000L))
        assertNull(session.relockAt(700_000L))
    }

    @Test
    fun withSettingsKeepsTheCustomSpanWhenNoneIsGiven() {
        val first = ClipSession().withSettings(true, UnlockWindow.CUSTOM, CustomSpan(7, true))
        assertEquals(CustomSpan(7, true), first.withSettings(true, UnlockWindow.CUSTOM).custom)
    }

    @Test
    fun customSpanPersistsAndFallsBackToTheDefault() {
        val fake = FakePreferences()
        assertEquals(CustomSpan.DEFAULT, ClipPrefsStore(fake.prefs).customSpan())
        ClipPrefsStore(fake.prefs).setCustomSpan(CustomSpan(3, true))
        assertEquals(CustomSpan(3, true), ClipPrefsStore(fake.prefs).customSpan())
        fake.prefs.edit().putInt("window_custom_value", 0).apply()
        assertEquals(CustomSpan.MIN, ClipPrefsStore(fake.prefs).customSpan().value)
    }
}
