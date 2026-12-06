package com.spacekeyboard.keyboard

import com.spacekeyboard.keyboard.images.PluralCategory
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImagesPluralsTest {
    private val names = listOf("images_selected_count", "images_status_near", "images_deleted_toast", "dictionary_selected_count", "dictionary_deleted_toast")

    private fun quantities(file: String, name: String): Set<String> {
        val xml = File("src/main/res/$file/plurals.xml").readText()
        val block = Regex("<plurals name=\"$name\">(.*?)</plurals>", RegexOption.DOT_MATCHES_ALL).find(xml)
        assertTrue("$name missing in $file", block != null)
        return Regex("quantity=\"(\\w+)\"").findAll(block!!.groupValues[1]).map { it.groupValues[1] }.toSet()
    }

    @Test
    fun arabicDefinesAllSixCategories() {
        val all = PluralCategory.entries.map { it.name.lowercase() }.toSet()
        names.forEach { assertEquals(it, all, quantities("values-ar", it)) }
    }

    @Test
    fun englishDefinesOneAndOther() {
        names.forEach { assertEquals(it, setOf("one", "other"), quantities("values", it)) }
    }
}
