package com.spacekeyboard.keyboard.core.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TrailPrefsTest {
    @Test
    fun defaultsKeepTheOldLook() {
        val trail = TrailPrefs()
        assertEquals(5f, trail.widthDp(), 0.001f)
        assertEquals(198, trail.alpha())
        assertEquals(0xFF112233.toInt(), trail.solid(0x00112233))
    }

    @Test
    fun customColorWinsOnlyWhenNotFollowingTheTheme() {
        val own = TrailPrefs(followTheme = false, color = 0xFFAA0000.toInt())
        assertEquals(0xFFAA0000.toInt(), own.solid(0xFF00FF00.toInt()))
        assertEquals(0xFF00FF00.toInt(), own.copy(followTheme = true).solid(0xFF00FF00.toInt()))
    }

    @Test
    fun sanitizedClampsEverything() {
        val bad = TrailPrefs(color = 0x00123456, widthPercent = 9999, opacityPercent = -5).sanitized()
        assertEquals(0xFF123456.toInt(), bad.color)
        assertEquals(TrailLimits.WIDTH_MAX, bad.widthPercent)
        assertEquals(TrailLimits.OPACITY_MIN, bad.opacityPercent)
    }

    @Test
    fun rainbowMovesThroughColors() {
        assertNotEquals(TrailPrefs.rainbowColor(0), TrailPrefs.rainbowColor(10))
        assertEquals(TrailPrefs.rainbowColor(3), TrailPrefs().rainbowAt(3))
    }
}
