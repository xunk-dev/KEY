package com.spacekeyboard.keyboard.decorate

object ScriptLanguage {
    private const val DOMINANCE = 80

    fun of(text: CharSequence): Language? {
        var arabic = 0
        var latin = 0
        for (c in text) {
            when {
                isArabic(c) -> arabic++
                c in 'a'..'z' || c in 'A'..'Z' -> latin++
            }
        }
        val total = arabic + latin
        return when {
            total == 0 -> null
            arabic * 100 >= total * DOMINANCE -> Language.AR
            latin * 100 >= total * DOMINANCE -> Language.EN
            else -> null
        }
    }

    private fun isArabic(c: Char): Boolean =
        c in '؀'..'ۿ' && c.isLetter() || c in 'ݐ'..'ݿ' || c in 'ﭐ'..'﷿' || c in 'ﹰ'..'﻿'
}
