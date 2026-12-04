package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.core.layout.DimLimits
import com.spacekeyboard.keyboard.core.layout.DimPrefs
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizeDimTest {
    @Test
    fun fullBrightnessDrawsNoOverlay() {
        assertEquals(0f, dimOverlayAlpha(DimPrefs(DimLimits.LEVEL_DEFAULT)), 0.0001f)
    }

    @Test
    fun overlayIsTheMissingBrightness() {
        assertEquals(0.6f, dimOverlayAlpha(DimPrefs(40)), 0.0001f)
        assertEquals(0.2f, dimOverlayAlpha(DimPrefs(80)), 0.0001f)
    }

    @Test
    fun theDarkestLevelStaysBelowFullBlack() {
        assertEquals(0.8f, dimOverlayAlpha(DimPrefs(DimLimits.LEVEL_MIN)), 0.0001f)
    }

    @Test
    fun wildValuesAreClampedBeforeTheOverlay() {
        assertEquals(0.8f, dimOverlayAlpha(DimPrefs(0)), 0.0001f)
        assertEquals(0f, dimOverlayAlpha(DimPrefs(900)), 0.0001f)
        assertEquals(0.8f, dimOverlayAlpha(DimPrefs(-50)), 0.0001f)
    }
}
