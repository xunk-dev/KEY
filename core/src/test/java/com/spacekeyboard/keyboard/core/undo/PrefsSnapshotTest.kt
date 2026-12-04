package com.spacekeyboard.keyboard.core.undo

import com.spacekeyboard.keyboard.core.layout.FakePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PrefsSnapshotTest {
    private val fake = FakePreferences()

    private fun fill() {
        fake.prefs.edit()
            .putBoolean("b", true)
            .putInt("i", 7)
            .putLong("l", 123456789012L)
            .putFloat("f", 1.5f)
            .putString("s", "text")
            .putStringSet("set", setOf("x", "y"))
            .apply()
    }

    @Test
    fun exportKeepsEveryTypeAndValue() {
        fill()
        val out = PrefsSnapshot.export(fake.prefs)
        assertEquals(true, out["b"])
        assertEquals(7, out["i"])
        assertEquals(123456789012L, out["l"])
        assertEquals(1.5f, out["f"])
        assertEquals("text", out["s"])
        assertEquals(setOf("x", "y"), out["set"])
        assertEquals(6, out.size)
    }

    @Test
    fun restoreWritesEveryTypeBack() {
        fill()
        val saved = PrefsSnapshot.export(fake.prefs)
        val other = FakePreferences()
        PrefsSnapshot.restore(other.prefs, saved)
        assertEquals(saved, PrefsSnapshot.export(other.prefs))
    }

    @Test
    fun restoreRemovesKeysThatWereNotInTheSnapshot() {
        fill()
        val saved = PrefsSnapshot.export(fake.prefs)
        fake.prefs.edit().putInt("extra", 1).putString("s", "changed").apply()
        PrefsSnapshot.restore(fake.prefs, saved)
        assertFalse(fake.prefs.contains("extra"))
        assertEquals(saved, PrefsSnapshot.export(fake.prefs))
    }

    @Test
    fun restoreBringsBackKeysThatWereRemoved() {
        fill()
        val saved = PrefsSnapshot.export(fake.prefs)
        fake.prefs.edit().clear().apply()
        PrefsSnapshot.restore(fake.prefs, saved)
        assertEquals(saved, PrefsSnapshot.export(fake.prefs))
    }

    @Test
    fun anExportIsNotAffectedByLaterWrites() {
        fill()
        val saved = PrefsSnapshot.export(fake.prefs)
        fake.prefs.edit().putInt("i", 99).putStringSet("set", setOf("z")).apply()
        assertEquals(7, saved["i"])
        assertEquals(setOf("x", "y"), saved["set"])
    }

    @Test
    fun restoringAnEmptySnapshotEmptiesThePreferences() {
        fill()
        PrefsSnapshot.restore(fake.prefs, emptyMap())
        assertEquals(emptySet<String>(), fake.keys())
    }
}
