package com.spacekeyboard.keyboard.ime

import com.spacekeyboard.keyboard.core.theme.ThemeCatalog
import com.spacekeyboard.keyboard.core.theme.ThemeResolver
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteSystemBarsTest {
    @Test
    fun darkBackgroundsGetLightIcons() {
        assertFalse(darkBarIconsOn(0xFF000000.toInt()))
        assertFalse(darkBarIconsOn(0xFF090A0E.toInt()))
    }

    @Test
    fun lightBackgroundsGetDarkIcons() {
        assertTrue(darkBarIconsOn(0xFFFFFFFF.toInt()))
        assertTrue(darkBarIconsOn(0xFFFBF5E9.toInt()))
    }

    @Test
    fun everyBuiltInThemeMatchesItsLightFlag() {
        ThemeCatalog.all.forEach { theme ->
            val background = ThemeResolver.resolve(theme.colors).background
            assertTrue(theme.id, darkBarIconsOn(background) == theme.light)
        }
    }
}
