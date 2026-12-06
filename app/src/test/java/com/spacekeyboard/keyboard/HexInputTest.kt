package com.spacekeyboard.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HexInputTest {
    @Test
    fun parsesSixDigitsWithOrWithoutHash() {
        assertEquals(0xFF7AA8FF.toInt(), HexInput.parse("7AA8FF"))
        assertEquals(0xFF7AA8FF.toInt(), HexInput.parse("#7AA8FF"))
        assertEquals(0xFF7AA8FF.toInt(), HexInput.parse("#7aa8ff"))
    }

    @Test
    fun theResultIsAlwaysOpaque() {
        assertEquals(0xFF000000.toInt(), HexInput.parse("000000"))
        assertEquals(0xFFFFFFFF.toInt(), HexInput.parse("FFFFFF"))
    }

    @Test
    fun rejectsWrongLengths() {
        assertNull(HexInput.parse(""))
        assertNull(HexInput.parse("#"))
        assertNull(HexInput.parse("7AA8F"))
        assertNull(HexInput.parse("#7AA8F"))
        assertNull(HexInput.parse("7AA8FF0"))
        assertNull(HexInput.parse("#7AA8FF00"))
    }

    @Test
    fun rejectsNonHexAndMisplacedHashes() {
        assertNull(HexInput.parse("7AA8GF"))
        assertNull(HexInput.parse("##7AA8FF"))
        assertNull(HexInput.parse("7AA8FF#"))
        assertNull(HexInput.parse(" 7AA8FF"))
        assertNull(HexInput.parse("0x7AA8F"))
    }

    @Test
    fun rejectsDigitsOutsideAscii() {
        assertNull(HexInput.parse("٧٧٧٧٧٧"))
        assertNull(HexInput.parse("＃７７７７７７"))
        assertNull(HexInput.parse("７７７７７７"))
    }

    @Test
    fun sanitizeKeepsHexUppercasesAndCutsToSix() {
        assertEquals("7AA8FF", HexInput.sanitize("#7aa8ff"))
        assertEquals("7AA8FF", HexInput.sanitize("7aa8ffabc"))
        assertEquals("ABCDEF", HexInput.sanitize("a-b c!d?e#f"))
        assertEquals("", HexInput.sanitize("xyz#"))
        assertEquals("", HexInput.sanitize("٧٧٧"))
    }

    @Test
    fun sanitizedFullInputAlwaysParses() {
        listOf("#FF00aa", "ff00AA99", "ff 00 aa").forEach {
            assertEquals(0xFFFF00AA.toInt(), HexInput.parse(HexInput.sanitize(it)))
        }
    }

    @Test
    fun formatDropsAlphaAndPadsToSixDigits() {
        assertEquals("7AA8FF", HexInput.format(0xFF7AA8FF.toInt()))
        assertEquals("0000FF", HexInput.format(0xFF0000FF.toInt()))
        assertEquals("000000", HexInput.format(0))
        assertEquals("102030", HexInput.format(0x80102030.toInt()))
    }

    @Test
    fun formatThenParseRoundTrips() {
        listOf(0xFF7AA8FF.toInt(), 0xFF000001.toInt(), 0xFFFFFFFF.toInt()).forEach {
            assertEquals(it, HexInput.parse(HexInput.format(it)))
        }
    }
}
