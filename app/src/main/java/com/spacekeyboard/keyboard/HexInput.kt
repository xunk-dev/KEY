package com.spacekeyboard.keyboard

import java.util.Locale

internal object HexInput {
    const val DIGITS = 6
    private const val OPAQUE = 0xFF000000.toInt()
    private const val RGB_MASK = 0xFFFFFF
    private const val RADIX = 16

    private fun isHexDigit(c: Char): Boolean = c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'

    fun parse(text: String): Int? {
        val body = text.removePrefix("#")
        if (body.length != DIGITS || !body.all(::isHexDigit)) return null
        return OPAQUE or body.toInt(RADIX)
    }

    fun sanitize(text: String): String = text.filter(::isHexDigit).uppercase(Locale.ROOT).take(DIGITS)

    fun format(argb: Int): String = String.format(Locale.ROOT, "%06X", argb and RGB_MASK)
}
