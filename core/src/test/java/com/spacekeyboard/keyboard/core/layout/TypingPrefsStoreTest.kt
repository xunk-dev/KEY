package com.spacekeyboard.keyboard.core.layout

import org.junit.Assert.assertEquals
import org.junit.Test

class TypingPrefsStoreTest {
    private val fake = FakePreferences()
    private val store = KeyboardPrefsStore(fake.prefs)

    @Test
    fun copyOffersDefaultOnRoundTripAndReset() {
        assertEquals(true, store.read().typing.copyOffers)
        store.setCopyOffers(false)
        assertEquals(false, store.read().typing.copyOffers)
        assertEquals(true, store.read().typing.imageSuggestions)
        store.resetAll()
        assertEquals(true, store.read().typing.copyOffers)
    }

    @Test
    fun imageSuggestionsDefaultOnRoundTripAndReset() {
        assertEquals(true, store.read().typing.imageSuggestions)
        store.setImageSuggestions(false)
        assertEquals(false, store.read().typing.imageSuggestions)
        assertEquals(true, store.read().typing.suggestions)
        store.resetAll()
        assertEquals(true, store.read().typing.imageSuggestions)
    }

    @Test
    fun glideDefaultsOnRoundTripsAndResets() {
        assertEquals(true, store.read().typing.glide)
        store.setGlide(false)
        assertEquals(false, store.read().typing.glide)
        store.resetAll()
        assertEquals(true, store.read().typing.glide)
    }

    @Test
    fun trailDefaultsRoundTripsClampsAndResets() {
        assertEquals(TrailPrefs(), store.read().trail)
        store.setTrailShow(false)
        store.setTrailRainbow(true)
        store.setTrailWidth(500)
        store.setTrailOpacity(1)
        store.setTrailColor(0x00FF8800)
        val read = store.read().trail
        assertEquals(false, read.show)
        assertEquals(true, read.rainbow)
        assertEquals(TrailLimits.WIDTH_MAX, read.widthPercent)
        assertEquals(TrailLimits.OPACITY_MIN, read.opacityPercent)
        assertEquals(0xFFFF8800.toInt(), read.color)
        assertEquals(false, read.followTheme)
        store.resetTrail()
        assertEquals(TrailPrefs(), store.read().trail)
        store.setTrailWidth(150)
        store.resetAll()
        assertEquals(TrailPrefs(), store.read().trail)
    }

    @Test
    fun touchHardwareAndRememberSwitchesDefaultOnAndRoundTrip() {
        val typing = store.read().typing
        assertEquals(true, typing.touchAssist)
        assertEquals(true, typing.hardwareKeys)
        assertEquals(true, typing.rememberLanguage)
        assertEquals(true, typing.autoLanguage)
        store.setAutoLanguage(false)
        assertEquals(false, store.read().typing.autoLanguage)
        store.setTouchAssist(false)
        store.setHardwareKeys(false)
        store.setRememberLanguage(false)
        assertEquals(true, store.read().typing.autoCapitalize)
        store.setAutoCapitalize(false)
        val changed = store.read().typing
        assertEquals(false, changed.autoCapitalize)
        assertEquals(false, changed.touchAssist)
        assertEquals(false, changed.hardwareKeys)
        assertEquals(false, changed.rememberLanguage)
        store.resetAll()
        assertEquals(TypingPrefs(), store.read().typing)
    }
}
