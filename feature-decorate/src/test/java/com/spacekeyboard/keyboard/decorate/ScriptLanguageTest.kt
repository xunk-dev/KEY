package com.spacekeyboard.keyboard.decorate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScriptLanguageTest {
    @Test
    fun arabicTextGivesArabic() = assertEquals(Language.AR, ScriptLanguage.of("مرحبا"))

    @Test
    fun oneArabicLetterIsEnough() = assertEquals(Language.AR, ScriptLanguage.of("ا"))

    @Test
    fun latinTextGivesEnglish() = assertEquals(Language.EN, ScriptLanguage.of("Hello"))

    @Test
    fun digitsAndSpacesAloneGiveNothing() {
        assertNull(ScriptLanguage.of(""))
        assertNull(ScriptLanguage.of("123 "))
    }

    @Test
    fun evenMixGivesNothing() = assertNull(ScriptLanguage.of("abc مرحبا"))

    @Test
    fun mostlyArabicWithOneLatinWordStaysArabic() = assertEquals(Language.AR, ScriptLanguage.of("هذا الاسم الجديد جدا wifi"))

    @Test
    fun arabicIndicDigitsAreNotLetters() = assertNull(ScriptLanguage.of("٣٤٥"))
}
