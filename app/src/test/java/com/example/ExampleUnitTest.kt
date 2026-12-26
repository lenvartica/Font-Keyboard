package com.example

import com.example.domain.EmojiCatalog
import com.example.domain.SymbolCategory
import com.example.domain.SymbolsCatalog
import com.example.domain.TextArtCatalog
import com.example.domain.UnicodeFontEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `unicode font engine transforms bold, script exceptions, and fraktur`() {
        val bold = UnicodeFontEngine.findById("bold").transform("Abc 123")
        assertEquals("𝐀𝐛𝐜 𝟏𝟐𝟑", bold)

        val script = UnicodeFontEngine.findById("script").transform("Be")
        assertEquals("ℬℯ", script)

        val italic = UnicodeFontEngine.findById("italic").transform("hi")
        assertEquals("ℎ𝑖", italic)

        val upsideDown = UnicodeFontEngine.findById("upside_down").transform("hello")
        assertNotEquals("hello", upsideDown)
        assertEquals(5, upsideDown.length)
    }

    @Test
    fun `all 42 fonts produce non-empty output and character map`() {
        assertTrue(UnicodeFontEngine.allFonts.size >= 40)
        UnicodeFontEngine.allFonts.forEach { font ->
            val out = font.transform("All Fonts")
            assertTrue("Font ${font.id} produced blank output", out.isNotBlank())
            val map = UnicodeFontEngine.getCharacterMap(font.id)
            assertEquals(62, map.size)
        }
    }

    @Test
    fun `symbols catalog covers all 23 categories and supports search`() {
        assertEquals(23, SymbolCategory.entries.size)
        SymbolCategory.entries.forEach { cat ->
            assertTrue("Category ${cat.title} should not be empty", SymbolsCatalog.byCategory(cat).isNotEmpty())
        }
        val heartResults = SymbolsCatalog.search("heart")
        assertTrue(heartResults.any { it.glyph == "♥" })
        assertFalse(EmojiCatalog.allEmojis.isEmpty())
    }

    @Test
    fun `text art templates generate decorated strings`() {
        assertTrue(TextArtCatalog.templates.size >= 20)
        TextArtCatalog.templates.forEach { tpl ->
            val generated = tpl.generate("Decan")
            assertTrue(generated.isNotBlank())
        }
    }
}
