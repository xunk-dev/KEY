package com.spacekeyboard.keyboard.ime

import com.spacekeyboard.keyboard.core.theme.ColorMath
import com.spacekeyboard.keyboard.core.theme.KeyFinish
import com.spacekeyboard.keyboard.core.theme.KeyStyle
import com.spacekeyboard.keyboard.core.theme.ThemeCatalog
import com.spacekeyboard.keyboard.core.theme.ThemeResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinishSkinsTest {
    private val palettes = ThemeCatalog.all.map { it.id to ThemeResolver.resolve(it.colors) }

    @Test
    fun inkStaysReadableOnEveryFinishRoleAndThemeLitOrNot() {
        palettes.forEach { (id, palette) ->
            KeyFinish.entries.forEach { finish ->
                KeyRole.values().forEach { role ->
                    listOf(false, true).forEach { lit ->
                        val skin = FinishSkins.of(finish, KeyStyle.GLASS, role, palette, lit)
                        val ratio = ColorMath.contrast(skin.ink, ColorMath.opaque(skin.fill))
                        assertTrue("$id $finish $role lit=$lit $ratio", ratio >= ColorMath.TEXT_MINIMUM)
                    }
                }
            }
        }
    }

    @Test
    fun glassMatchesTheExistingKeySkinsForEveryStyle() {
        palettes.forEach { (id, palette) ->
            KeyStyle.entries.forEach { style ->
                KeyRole.values().forEach { role ->
                    listOf(false, true).forEach { lit ->
                        val glass = FinishSkins.of(KeyFinish.GLASS, style, role, palette, lit)
                        val old = KeySkins.of(style, role, palette, lit)
                        val tag = "$id $style $role lit=$lit"
                        assertEquals(tag, old.fill, glass.fill)
                        assertEquals(tag, old.border, glass.border)
                        assertEquals(tag, old.shadow, glass.shadow)
                        assertEquals(tag, old.ink, glass.ink)
                        assertEquals(tag, old.radiusDp, glass.radiusDp)
                        assertEquals(tag, old.pill, glass.pill)
                        assertEquals(tag, old.halo, glass.halo)
                        assertEquals(tag, old.accent, glass.accent)
                    }
                }
            }
        }
    }

    @Test
    fun theSwatchMirrorsTheSkinForLetterAndEnterKeys() {
        palettes.forEach { (_, palette) ->
            KeyFinish.entries.forEach { finish ->
                val letter = FinishSkins.of(finish, KeyStyle.GLASS, KeyRole.LETTER, palette, false)
                val enter = FinishSkins.of(finish, KeyStyle.GLASS, KeyRole.PRIMARY, palette, false)
                assertEquals(letter.fill, finishSwatch(finish, palette, enter = false).fill)
                assertEquals(enter.fill, finishSwatch(finish, palette, enter = true).fill)
                assertEquals(letter.gradient?.from, finishSwatch(finish, palette, enter = false).gradientFrom)
            }
        }
    }

    @Test
    fun onlyGlassAndMechanicalUseAGradientAndOnlyNeonGlows() {
        val palette = palettes.first().second
        KeyFinish.entries.forEach { finish ->
            val letter = FinishSkins.of(finish, KeyStyle.GLASS, KeyRole.LETTER, palette, false)
            val enter = FinishSkins.of(finish, KeyStyle.GLASS, KeyRole.PRIMARY, palette, false)
            val graded = finish == KeyFinish.GLASS || finish == KeyFinish.MECHANICAL
            assertEquals("$finish", graded, letter.gradient != null)
            assertEquals("$finish", finish == KeyFinish.NEON, enter.halo)
        }
    }
}
