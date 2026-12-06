package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.core.layout.ArabicStyle
import com.spacekeyboard.keyboard.core.layout.DimPrefs
import com.spacekeyboard.keyboard.core.layout.KeyboardPrefs
import com.spacekeyboard.keyboard.core.layout.PanelMode
import com.spacekeyboard.keyboard.core.layout.ToolbarItem
import com.spacekeyboard.keyboard.core.layout.TypingPrefs
import com.spacekeyboard.keyboard.core.theme.ThemeCatalog
import com.spacekeyboard.keyboard.core.theme.ThemeChoice
import com.spacekeyboard.keyboard.core.theme.ThemeSlot
import com.spacekeyboard.keyboard.core.theme.WallpaperChoice
import com.spacekeyboard.keyboard.core.theme.WallpaperKind
import com.spacekeyboard.keyboard.ime.layout.LayoutSnapshot
import com.spacekeyboard.keyboard.ime.theme.ThemeSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomizeCompareTest {
    private val orders = mapOf("en" to listOf(listOf("q", "w")))
    private val keyFns = mapOf("en" to mapOf("0" to "emoji"))
    private val typing = TypingPrefs(glide = false, autoCapitalize = false)
    private val changed = KeyboardPrefs(
        keySizePercent = 120,
        heightPercent = 130,
        mode = PanelMode.SPLIT,
        widthPercent = 70,
        dim = DimPrefs(40),
        barLayout = "custom",
        toolbar = ToolbarItem.entries.reversed(),
        orders = orders,
        keyFns = keyFns,
        language = "ar",
        languages = listOf("ar", "en"),
        typing = typing,
        arabicStyle = ArabicStyle.TEN,
    )
    private val layout = LayoutSnapshot(changed, emptyMap(), numbers = true)
    private val choice = ThemeChoice(
        themeId = ThemeCatalog.all.first { it.id != ThemeCatalog.default.id }.id,
        animated = true,
        followSystem = true,
    ).withOverride(ThemeSlot.GLOW, 0xFF112233.toInt())
    private val wallpaper = WallpaperChoice(kind = WallpaperKind.IMAGE, stamp = 7L)
    private val theme = ThemeSnapshot(choice, choice.palette(), motion = false, wallpaper = wallpaper)

    @Test
    fun keepsLanguageOrderFunctionsTypingAndArabicStyle() {
        val prefs = defaultComparison(theme, layout).second.prefs
        assertEquals("ar", prefs.language)
        assertEquals(listOf("ar", "en"), prefs.languages)
        assertEquals(orders, prefs.orders)
        assertEquals(keyFns, prefs.keyFns)
        assertEquals(typing, prefs.typing)
        assertEquals(ArabicStyle.TEN, prefs.arabicStyle)
    }

    @Test
    fun everythingElseReturnsToTheDefault() {
        val prefs = defaultComparison(theme, layout).second.prefs
        val expected = KeyboardPrefs(
            language = "ar",
            languages = listOf("ar", "en"),
            orders = orders,
            keyFns = keyFns,
            typing = typing,
            arabicStyle = ArabicStyle.TEN,
        )
        assertEquals(expected, prefs)
        assertEquals(100, prefs.keySizePercent)
        assertEquals(100, prefs.heightPercent)
        assertEquals(PanelMode.NORMAL, prefs.mode)
        assertEquals(DimPrefs(), prefs.dim)
        assertEquals(null, prefs.barLayout)
    }

    @Test
    fun theThemeBecomesTheDefaultOneWithItsOwnPalette() {
        val frozen = defaultComparison(theme, layout).first
        assertEquals(ThemeChoice(), frozen.choice)
        assertEquals(ThemeChoice().palette(), frozen.palette)
        assertFalse(frozen.choice.hasOverrides())
        assertFalse(frozen.choice.followSystem)
        assertFalse(frozen.choice.animated)
    }

    @Test
    fun motionIsKeptAndTheWallpaperIsRemoved() {
        assertFalse(defaultComparison(theme, layout).first.motion)
        assertTrue(defaultComparison(theme.copy(motion = true), layout).first.motion)
        assertEquals(WallpaperChoice.NONE, defaultComparison(theme, layout).first.wallpaper)
        assertFalse(defaultComparison(theme, layout).first.wallpaper.active)
    }

    @Test
    fun theRestOfTheLayoutSnapshotIsUntouched() {
        val frozen = defaultComparison(theme, layout).second
        assertEquals(layout.layouts, frozen.layouts)
        assertEquals(layout.numbers, frozen.numbers)
        assertEquals(layout.shift, frozen.shift)
        assertEquals(layout.latinOnly, frozen.latinOnly)
    }

    @Test
    fun theInputsAreNotChanged() {
        defaultComparison(theme, layout)
        assertEquals(changed, layout.prefs)
        assertEquals(choice, theme.choice)
        assertEquals(wallpaper, theme.wallpaper)
    }

    @Test
    fun comparingTwiceGivesTheSameResult() {
        val once = defaultComparison(theme, layout)
        assertEquals(once, defaultComparison(once.first, once.second))
    }

    @Test
    fun theOverlayOfTheComparisonIsEmpty() {
        assertEquals(0f, dimOverlayAlpha(defaultComparison(theme, layout).second.prefs.dim), 0.0001f)
        assertTrue(dimOverlayAlpha(layout.prefs.dim) > 0f)
    }
}
