package com.spacekeyboard.keyboard.core.undo

import com.spacekeyboard.keyboard.core.layout.FakePreferences
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefsStore
import com.spacekeyboard.keyboard.core.layout.PanelMode
import com.spacekeyboard.keyboard.core.theme.ThemeStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefsUndoTest {
    private val keyboardFake = FakePreferences()
    private val themeFake = FakePreferences()
    private val keyboard = KeyboardPrefsStore(keyboardFake.prefs)
    private val theme = ThemeStore(themeFake.prefs)
    private var now = 0L
    private val reported = ArrayList<Boolean>()
    private val undo = PrefsUndo(keyboard, theme, { now }, { reported += it })

    private fun later() {
        now += 5_000
    }

    @Test
    fun startsWithNothingToUndo() {
        assertFalse(undo.canUndo)
        assertFalse(undo.undo())
    }

    @Test
    fun undoRestoresTheKeyboardStore() {
        keyboard.setKeySize(120)
        assertTrue(undo.canUndo)
        assertTrue(undo.undo())
        assertEquals(100, keyboard.read().keySizePercent)
        assertFalse(undo.canUndo)
    }

    @Test
    fun undoRestoresTheThemeStore() {
        theme.selectTheme("eclipse")
        undo.undo()
        assertEquals("glass", theme.read().themeId)
    }

    @Test
    fun undoWalksBackOneStepAtATime() {
        keyboard.setKeySize(110)
        later()
        keyboard.setKeySize(120)
        later()
        keyboard.setMode(PanelMode.SPLIT)
        undo.undo()
        assertEquals(PanelMode.NORMAL, keyboard.read().mode)
        assertEquals(120, keyboard.read().keySizePercent)
        undo.undo()
        assertEquals(110, keyboard.read().keySizePercent)
        undo.undo()
        assertEquals(100, keyboard.read().keySizePercent)
        assertFalse(undo.canUndo)
    }

    @Test
    fun changesInBothStoresWithinTheWindowAreOneStep() {
        keyboard.setKeySize(120)
        now += 100
        theme.selectTheme("paper")
        undo.undo()
        assertEquals(100, keyboard.read().keySizePercent)
        assertEquals("glass", theme.read().themeId)
        assertFalse(undo.canUndo)
    }

    @Test
    fun undoItselfIsNotRecordedAsAChange() {
        keyboard.setKeySize(120)
        later()
        theme.selectTheme("paper")
        undo.undo()
        assertTrue(undo.canUndo)
        undo.undo()
        assertFalse(undo.canUndo)
        assertFalse(undo.undo())
    }

    @Test
    fun aChangeAfterUndoStartsANewStepEvenIfQuick() {
        keyboard.setKeySize(120)
        later()
        keyboard.setKeySize(130)
        undo.undo()
        now += 10
        keyboard.setHeight(90)
        undo.undo()
        assertEquals(120, keyboard.read().keySizePercent)
        assertEquals(100, keyboard.read().heightPercent)
    }

    @Test
    fun resetAllCanBeUndone() {
        keyboard.setKeySize(120)
        keyboard.setMode(PanelMode.SPLIT)
        later()
        keyboard.resetAll()
        undo.undo()
        assertEquals(120, keyboard.read().keySizePercent)
        assertEquals(PanelMode.SPLIT, keyboard.read().mode)
    }

    @Test
    fun reportsWhetherUndoIsPossible() {
        keyboard.setKeySize(120)
        undo.undo()
        assertEquals(listOf(true, false), reported.distinct())
    }

    @Test
    fun closingStopsRecordingAndReportsNothingToUndo() {
        undo.close()
        reported.clear()
        keyboard.setKeySize(120)
        assertFalse(undo.canUndo)
        assertTrue(reported.isEmpty())
    }
}
