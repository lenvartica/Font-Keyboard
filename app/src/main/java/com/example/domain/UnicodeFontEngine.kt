package com.example.domain

enum class FontCategory(val label: String) {
    ALL("All"),
    SERIF_BOLD("Serif & Bold"),
    CALLIGRAPHY("Script & Calligraphy"),
    GOTHIC_MEDIEVAL("Gothic & Medieval"),
    MODERN_SANS("Sans & Mono"),
    BUBBLES_BOXES("Bubbles & Boxes"),
    AESTHETIC_DECOR("Aesthetic & Decor"),
    EFFECTS_GLITCH("Lines & Glitch"),
    TINY_FLIPPED("Tiny & Flipped"),
}

data class FontStyle(
    val id: String,
    val name: String,
    val category: FontCategory,
    val sample: String,
    val description: String,
    val compatibilityNote: String? = null,
    val transform: (String) -> String,
)

object UnicodeFontEngine {

    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"

    private fun mapWithOffsets(
        input: String,
        upperStart: Int,
        lowerStart: Int,
        digitStart: Int? = null,
        exceptions: Map<Char, Int> = emptyMap(),
    ): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            val exc = exceptions[ch]
            when {
                exc != null -> sb.appendCodePoint(exc)
                ch in 'A'..'Z' -> sb.appendCodePoint(upperStart + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(lowerStart + (ch - 'a'))
                digitStart != null && ch in '0'..'9' -> sb.appendCodePoint(digitStart + (ch - '0'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapByTable(
        input: String,
        upperMap: Map<Char, String> = emptyMap(),
        lowerMap: Map<Char, String> = emptyMap(),
        digitMap: Map<Char, String> = emptyMap(),
    ): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            val mapped = when {
                ch in 'A'..'Z' -> upperMap[ch] ?: ch.toString()
                ch in 'a'..'z' -> lowerMap[ch] ?: ch.toString()
                ch in '0'..'9' -> digitMap[ch] ?: ch.toString()
                else -> ch.toString()
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    private fun combineMark(input: String, vararg marks: Int): String {
        val sb = StringBuilder(input.length * (1 + marks.size))
        for (ch in input) {
            sb.append(ch)
            if (!ch.isWhitespace()) {
                for (m in marks) {
                    sb.appendCodePoint(m)
                }
            }
        }
        return sb.toString()
    }

    private val scriptExceptions = mapOf(
        'B' to 0x212C,
        'E' to 0x2130,
        'F' to 0x2131,
        'H' to 0x210B,
        'I' to 0x2110,
        'L' to 0x2112,
        'M' to 0x2133,
        'R' to 0x211B,
        'e' to 0x212F,
        'g' to 0x210A,
        'o' to 0x2134,
    )

    private val frakturExceptions = mapOf(
        'C' to 0x212D,
        'H' to 0x210C,
        'I' to 0x2111,
        'R' to 0x211C,
        'Z' to 0x2128,
    )

    private val doubleStruckExceptions = mapOf(
        'C' to 0x2102,
        'H' to 0x210D,
        'N' to 0x2115,
        'P' to 0x2119,
        'Q' to 0x211A,
        'R' to 0x211D,
        'Z' to 0x2124,
    )

    private val italicExceptions = mapOf(
        'h' to 0x210E,
    )

    private val smallCapsMap = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ꜰ", 'g' to "ɢ",
        'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ", 'm' to "ᴍ", 'n' to "ɴ",
        'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ", 's' to "ꜱ", 't' to "ᴛ", 'u' to "ᴜ",
        'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x", 'y' to "ʏ", 'z' to "ᴢ",
    )

    private val superscriptUpperMap = mapOf(
        'A' to "ᴬ", 'B' to "ᴮ", 'C' to "ᶜ", 'D' to "ᴰ", 'E' to "ᴱ", 'F' to "ᶠ", 'G' to "ᴳ",
        'H' to "ᴴ", 'I' to "ᴵ", 'J' to "ᴶ", 'K' to "ᴷ", 'L' to "ᴸ", 'M' to "ᴹ", 'N' to "ᴺ",
        'O' to "ᴼ", 'P' to "ᴾ", 'Q' to "ᵠ", 'R' to "ᴿ", 'S' to "ˢ", 'T' to "ᵀ", 'U' to "ᵁ",
        'V' to "ⱽ", 'W' to "ᵂ", 'X' to "ˣ", 'Y' to "ʸ", 'Z' to "ᶻ",
    )

    private val superscriptLowerMap = mapOf(
        'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ", 'f' to "ᶠ", 'g' to "ᵍ",
        'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ", 'k' to "ᵏ", 'l' to "ˡ", 'm' to "ᵐ", 'n' to "ⁿ",
        'o' to "ᵒ", 'p' to "ᵖ", 'q' to "ᵠ", 'r' to "ʳ", 's' to "ˢ", 't' to "ᵗ", 'u' to "ᵘ",
        'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ", 'y' to "ʸ", 'z' to "ᶻ",
    )

    private val superscriptDigitMap = mapOf(
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹",
    )

    private val subscriptLowerMap = mapOf(
        'a' to "ₐ", 'b' to "b", 'c' to "c", 'd' to "d", 'e' to "ₑ", 'f' to "f", 'g' to "g",
        'h' to "ₕ", 'i' to "ᵢ", 'j' to "ⱼ", 'k' to "ₖ", 'l' to "ₗ", 'm' to "ₘ", 'n' to "ₙ",
        'o' to "ₒ", 'p' to "ₚ", 'q' to "q", 'r' to "ᵣ", 's' to "ₛ", 't' to "ₜ", 'u' to "ᵤ",
        'v' to "ᵥ", 'w' to "w", 'x' to "ₓ", 'y' to "ᵧ", 'z' to "z",
    )

    private val subscriptDigitMap = mapOf(
        '0' to "₀", '1' to "₁", '2' to "₂", '3' to "₃", '4' to "₄",
        '5' to "₅", '6' to "₆", '7' to "₇", '8' to "₈", '9' to "₉",
    )

    private val upsideDownMap = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ", 'f' to "ɟ", 'g' to "ƃ",
        'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ", 'k' to "ʞ", 'l' to "l", 'm' to "ɯ", 'n' to "u",
        'o' to "o", 'p' to "d", 'q' to "b", 'r' to "ɹ", 's' to "s", 't' to "ʇ", 'u' to "n",
        'v' to "ʌ", 'w' to "ʍ", 'x' to "x", 'y' to "ʎ", 'z' to "z",
        'A' to "∀", 'B' to "𐐒", 'C' to "Ɔ", 'D' to "ᗡ", 'E' to "Ǝ", 'F' to "Ⅎ", 'G' to "פ",
        'H' to "H", 'I' to "I", 'J' to "ſ", 'K' to "ʞ", 'L' to "˥", 'M' to "W", 'N' to "N",
        'O' to "O", 'P' to "Ԁ", 'Q' to "Q", 'R' to "ᴚ", 'S' to "S", 'T' to "┴", 'U' to "∩",
        'V' to "Λ", 'W' to "M", 'X' to "X", 'Y' to "⅄", 'Z' to "Z",
        '1' to "Ɩ", '2' to "ᄅ", '3' to "Ɛ", '4' to "ㄣ", '5' to "ϛ", '6' to "9",
        '7' to "ㄥ", '8' to "8", '9' to "6", '0' to "0",
        '.' to "˙", ',' to "'", '?' to "¿", '!' to "¡", '(' to ")", ')' to "(",
        '[' to "]", ']' to "[", '{' to "}", '}' to "{", '<' to ">", '>' to "<",
    )

    private val mirrorMap = mapOf(
        'a' to "ɒ", 'b' to "d", 'c' to "ɔ", 'd' to "b", 'e' to "ɘ", 'f' to "Ꮈ", 'g' to "ǫ",
        'h' to "ʜ", 'i' to "i", 'j' to "ꞁ", 'k' to "ʞ", 'l' to "l", 'm' to "m", 'n' to "ᴎ",
        'o' to "o", 'p' to "q", 'q' to "p", 'r' to "ɿ", 's' to "ƨ", 't' to "ƚ", 'u' to "u",
        'v' to "v", 'w' to "w", 'x' to "x", 'y' to "y", 'z' to "z",
        'A' to "A", 'B' to "ᙠ", 'C' to "Ɔ", 'D' to "ᗡ", 'E' to "Ǝ", 'F' to "ꟻ", 'G' to "ວ",
        'H' to "H", 'I' to "I", 'J' to "Ⴑ", 'K' to "ꓘ", 'L' to "⅃", 'M' to "M", 'N' to "И",
        'O' to "O", 'P' to "ꟼ", 'Q' to "Ọ", 'R' to "Я", 'S' to "Ƨ", 'T' to "T", 'U' to "U",
        'V' to "V", 'W' to "W", 'X' to "X", 'Y' to "Y", 'Z' to "Z",
    )

    private val fancyMixMap = mapOf(
        'a' to "ค", 'b' to "๒", 'c' to "ς", 'd' to "๔", 'e' to "є", 'f' to "Ŧ", 'g' to "ɠ",
        'h' to "ђ", 'i' to "เ", 'j' to "ן", 'k' to "к", 'l' to "l", 'm' to "๓", 'n' to "ภ",
        'o' to "๏", 'p' to "ק", 'q' to "ợ", 'r' to "г", 's' to "ร", 't' to "t", 'u' to "ย",
        'v' to "ש", 'w' to "ฬ", 'x' to "א", 'y' to "ץ", 'z' to "չ",
    )

    private val vintageMap = mapOf(
        'a' to "ǟ", 'b' to "ɮ", 'c' to "ƈ", 'd' to "ɖ", 'e' to "ɛ", 'f' to "ʄ", 'g' to "ɢ",
        'h' to "ɦ", 'i' to "ɨ", 'j' to "ʝ", 'k' to "ӄ", 'l' to "ʟ", 'm' to "ʍ", 'n' to "ռ",
        'o' to "օ", 'p' to "ք", 'q' to "զ", 'r' to "ʀ", 's' to "ֆ", 't' to "ȶ", 'u' to "ʊ",
        'v' to "ʋ", 'w' to "ա", 'x' to "Ӽ", 'y' to "ʏ", 'z' to "ʐ",
    )

    private val circledDigits = mapOf(
        '0' to "⓪", '1' to "①", '2' to "②", '3' to "③", '4' to "④",
        '5' to "⑤", '6' to "⑥", '7' to "⑦", '8' to "⑧", '9' to "⑨",
    )

    private val negCircledDigits = mapOf(
        '0' to "⓿", '1' to "❶", '2' to "❷", '3' to "❸", '4' to "❹",
        '5' to "❺", '6' to "❻", '7' to "❼", '8' to "❽", '9' to "❾",
    )

    private fun toNegativeCircled(input: String): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F150 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F150 + (ch - 'a'))
                ch in '0'..'9' -> sb.append(negCircledDigits[ch] ?: ch.toString())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toSquared(input: String): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F130 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F130 + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toNegativeSquared(input: String): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F170 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F170 + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toCircled(input: String): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x24B6 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x24D0 + (ch - 'a'))
                ch in '0'..'9' -> sb.append(circledDigits[ch] ?: ch.toString())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toParenthesized(input: String): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x249C + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x249C + (ch - 'a'))
                ch in '1'..'9' -> sb.appendCodePoint(0x2474 + (ch - '1'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toFullwidth(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when {
                ch == ' ' -> sb.append('\u3000')
                ch in '!'..'~' -> sb.appendCodePoint(0xFF01 + (ch.code - '!'.code))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toGlitch(input: String): String {
        val above = intArrayOf(0x030D, 0x030E, 0x0304, 0x0305, 0x033F, 0x0311)
        val mid = intArrayOf(0x0334, 0x0335, 0x0336, 0x0337, 0x0338)
        val below = intArrayOf(0x0316, 0x0317, 0x0318, 0x0319, 0x0323, 0x0324)
        val sb = StringBuilder(input.length * 4)
        input.forEachIndexed { idx, ch ->
            sb.append(ch)
            if (!ch.isWhitespace()) {
                sb.appendCodePoint(above[idx % above.size])
                sb.appendCodePoint(mid[(idx * 2) % mid.size])
                sb.appendCodePoint(below[(idx * 3) % below.size])
            }
        }
        return sb.toString()
    }

    private fun toRegionalBlocks(input: String): String {
        val sb = StringBuilder(input.length * 3)
        for (ch in input) {
            val upper = ch.uppercaseChar()
            if (upper in 'A'..'Z') {
                sb.appendCodePoint(0x1F1E6 + (upper - 'A'))
                sb.append(' ')
            } else {
                sb.append(ch)
            }
        }
        return sb.toString().trimEnd()
    }

    val allFonts: List<FontStyle> = listOf(
        FontStyle(
            id = "normal",
            name = "Normal",
            category = FontCategory.MODERN_SANS,
            sample = "All Fonts Keys",
            description = "Clean standard system characters for fast everyday typing.",
            transform = { it }
        ),
        FontStyle(
            id = "bold",
            name = "Serif Bold",
            category = FontCategory.SERIF_BOLD,
            sample = mapWithOffsets("All Fonts Keys", 0x1D400, 0x1D41A, 0x1D7CE),
            description = "Crisp mathematical bold serif characters supported on modern platforms.",
            transform = { mapWithOffsets(it, 0x1D400, 0x1D41A, 0x1D7CE) }
        ),
        FontStyle(
            id = "italic",
            name = "Serif Italic",
            category = FontCategory.SERIF_BOLD,
            sample = mapWithOffsets("All Fonts Keys", 0x1D434, 0x1D44E, exceptions = italicExceptions),
            description = "Classic slanted editorial serif Unicode characters.",
            transform = { mapWithOffsets(it, 0x1D434, 0x1D44E, exceptions = italicExceptions) }
        ),
        FontStyle(
            id = "bold_italic",
            name = "Bold Italic",
            category = FontCategory.SERIF_BOLD,
            sample = mapWithOffsets("All Fonts Keys", 0x1D468, 0x1D482, 0x1D7CE),
            description = "High-impact bold italic serif lettering for headlines and captions.",
            transform = { mapWithOffsets(it, 0x1D468, 0x1D482, 0x1D7CE) }
        ),
        FontStyle(
            id = "script",
            name = "Script",
            category = FontCategory.CALLIGRAPHY,
            sample = mapWithOffsets("All Fonts Keys", 0x1D49C, 0x1D4B6, exceptions = scriptExceptions),
            description = "Flowing mathematical script glyphs for signatures and bios.",
            compatibilityNote = "Some older Android skins render BMP script exceptions with slight baseline variance.",
            transform = { mapWithOffsets(it, 0x1D49C, 0x1D4B6, exceptions = scriptExceptions) }
        ),
        FontStyle(
            id = "bold_script",
            name = "Cursive Calligraphy",
            category = FontCategory.CALLIGRAPHY,
            sample = mapWithOffsets("All Fonts Keys", 0x1D4D0, 0x1D4EA),
            description = "Thick brush calligraphy strokes ideal for stylish usernames and headings.",
            transform = { mapWithOffsets(it, 0x1D4D0, 0x1D4EA) }
        ),
        FontStyle(
            id = "calligraphy_crowned",
            name = "Royal Calligraphy",
            category = FontCategory.CALLIGRAPHY,
            sample = "♛ " + mapWithOffsets("All Fonts", 0x1D4D0, 0x1D4EA) + " ♛",
            description = "Calligraphy lettering framed with royal crown ornaments.",
            transform = { text ->
                if (text.isBlank()) "" else "♛ ${mapWithOffsets(text, 0x1D4D0, 0x1D4EA)} ♛"
            }
        ),
        FontStyle(
            id = "fraktur",
            name = "Gothic Fraktur",
            category = FontCategory.GOTHIC_MEDIEVAL,
            sample = mapWithOffsets("All Fonts Keys", 0x1D504, 0x1D51E, exceptions = frakturExceptions),
            description = "Sharp historical blackletter Fraktur characters.",
            transform = { mapWithOffsets(it, 0x1D504, 0x1D51E, exceptions = frakturExceptions) }
        ),
        FontStyle(
            id = "bold_fraktur",
            name = "Medieval Bold",
            category = FontCategory.GOTHIC_MEDIEVAL,
            sample = mapWithOffsets("All Fonts Keys", 0x1D56C, 0x1D586),
            description = "Heavy medieval blackletter style with dramatic strokes.",
            transform = { mapWithOffsets(it, 0x1D56C, 0x1D586) }
        ),
        FontStyle(
            id = "gothic_framed",
            name = "Gothic Crest",
            category = FontCategory.GOTHIC_MEDIEVAL,
            sample = "꧁ " + mapWithOffsets("All Fonts", 0x1D56C, 0x1D586) + " ꧂",
            description = "Medieval bold Fraktur wrapped in ornate filigree brackets.",
            transform = { text ->
                if (text.isBlank()) "" else "꧁ ${mapWithOffsets(text, 0x1D56C, 0x1D586)} ꧂"
            }
        ),
        FontStyle(
            id = "double_struck",
            name = "Double Struck",
            category = FontCategory.SERIF_BOLD,
            sample = mapWithOffsets("All Fonts Keys", 0x1D538, 0x1D552, 0x1D7D8, doubleStruckExceptions),
            description = "Outline blackboard-bold characters used in mathematics.",
            transform = { mapWithOffsets(it, 0x1D538, 0x1D552, 0x1D7D8, doubleStruckExceptions) }
        ),
        FontStyle(
            id = "outline_caps",
            name = "Outline Caps",
            category = FontCategory.SERIF_BOLD,
            sample = mapWithOffsets("ALL FONTS KEYS", 0x1D538, 0x1D538, 0x1D7D8, doubleStruckExceptions),
            description = "Uppercase-only blackboard outline style for crisp banners.",
            transform = { text ->
                mapWithOffsets(text.uppercase(), 0x1D538, 0x1D538, 0x1D7D8, doubleStruckExceptions)
            }
        ),
        FontStyle(
            id = "monospace",
            name = "Monospace",
            category = FontCategory.MODERN_SANS,
            sample = mapWithOffsets("All Fonts Keys", 0x1D670, 0x1D68A, 0x1D7F6),
            description = "Fixed-width typewriter Unicode glyphs for code snippets and alignment.",
            transform = { mapWithOffsets(it, 0x1D670, 0x1D68A, 0x1D7F6) }
        ),
        FontStyle(
            id = "sans_serif",
            name = "Sans Serif",
            category = FontCategory.MODERN_SANS,
            sample = mapWithOffsets("All Fonts Keys", 0x1D5A0, 0x1D5BA, 0x1D7E2),
            description = "Clean geometric mathematical sans-serif letters and numerals.",
            transform = { mapWithOffsets(it, 0x1D5A0, 0x1D5BA, 0x1D7E2) }
        ),
        FontStyle(
            id = "sans_bold",
            name = "Sans Serif Bold",
            category = FontCategory.MODERN_SANS,
            sample = mapWithOffsets("All Fonts Keys", 0x1D5D4, 0x1D5EE, 0x1D7EC),
            description = "Strong modern sans-serif bold ideal for social posts and headings.",
            transform = { mapWithOffsets(it, 0x1D5D4, 0x1D5EE, 0x1D7EC) }
        ),
        FontStyle(
            id = "sans_italic",
            name = "Sans Serif Italic",
            category = FontCategory.MODERN_SANS,
            sample = mapWithOffsets("All Fonts Keys", 0x1D608, 0x1D622),
            description = "Sleek slanted sans-serif typography.",
            transform = { mapWithOffsets(it, 0x1D608, 0x1D622) }
        ),
        FontStyle(
            id = "sans_bold_italic",
            name = "Sans Bold Italic",
            category = FontCategory.MODERN_SANS,
            sample = mapWithOffsets("All Fonts Keys", 0x1D63C, 0x1D656, 0x1D7EC),
            description = "Dynamic bold slanted sans-serif style.",
            transform = { mapWithOffsets(it, 0x1D63C, 0x1D656, 0x1D7EC) }
        ),
        FontStyle(
            id = "circled",
            name = "Circled",
            category = FontCategory.BUBBLES_BOXES,
            sample = toCircled("All Fonts"),
            description = "Enclosed circular letterforms and circled digits.",
            transform = ::toCircled
        ),
        FontStyle(
            id = "bubble",
            name = "Bubble Letters",
            category = FontCategory.BUBBLES_BOXES,
            sample = toCircled("ALL FONTS"),
            description = "Uppercase enclosed bubble badges for playful highlights.",
            transform = { toCircled(it.uppercase()) }
        ),
        FontStyle(
            id = "negative_circled",
            name = "Negative Circled",
            category = FontCategory.BUBBLES_BOXES,
            sample = toNegativeCircled("All Fonts"),
            description = "Filled dark circular letter tiles for badges and tags.",
            compatibilityNote = "Filled negative circles may render in monochrome or emoji style depending on OEM font.",
            transform = ::toNegativeCircled
        ),
        FontStyle(
            id = "squared",
            name = "Squared",
            category = FontCategory.BUBBLES_BOXES,
            sample = toSquared("All Fonts"),
            description = "Clean keycap-style square bordered letters.",
            transform = ::toSquared
        ),
        FontStyle(
            id = "negative_squared",
            name = "Negative Squared",
            category = FontCategory.BUBBLES_BOXES,
            sample = toNegativeSquared("All Fonts"),
            description = "Solid filled square block letter tiles.",
            compatibilityNote = "Letters A, B, O, P may appear as blood-type emoji on certain platforms.",
            transform = ::toNegativeSquared
        ),
        FontStyle(
            id = "parenthesized",
            name = "Parenthesized",
            category = FontCategory.BUBBLES_BOXES,
            sample = toParenthesized("All Fonts"),
            description = "Letters tucked inside compact parentheses glyphs.",
            transform = ::toParenthesized
        ),
        FontStyle(
            id = "regional_blocks",
            name = "Block Flags",
            category = FontCategory.BUBBLES_BOXES,
            sample = toRegionalBlocks("FONTS"),
            description = "Regional indicator letters separated by spaces.",
            compatibilityNote = "Adjacent pairs of letters can combine into country flags on messaging apps.",
            transform = ::toRegionalBlocks
        ),
        FontStyle(
            id = "small_caps",
            name = "Small Caps",
            category = FontCategory.TINY_FLIPPED,
            sample = mapByTable("All Fonts Keys", lowerMap = smallCapsMap),
            description = "Compact phonetic small-capital letters for crisp minimalist bios.",
            transform = { mapByTable(it, lowerMap = smallCapsMap) }
        ),
        FontStyle(
            id = "small_text",
            name = "Small Text",
            category = FontCategory.TINY_FLIPPED,
            sample = mapByTable("all fonts", lowerMap = superscriptLowerMap, digitMap = superscriptDigitMap),
            description = "Tiny floating modifier letters for subtle captions and annotations.",
            transform = {
                mapByTable(it.lowercase(), lowerMap = superscriptLowerMap, digitMap = superscriptDigitMap)
            }
        ),
        FontStyle(
            id = "superscript",
            name = "Superscript",
            category = FontCategory.TINY_FLIPPED,
            sample = mapByTable("All Fonts 123", superscriptUpperMap, superscriptLowerMap, superscriptDigitMap),
            description = "Raised superscript characters and exponents.",
            transform = {
                mapByTable(it, superscriptUpperMap, superscriptLowerMap, superscriptDigitMap)
            }
        ),
        FontStyle(
            id = "subscript",
            name = "Subscript",
            category = FontCategory.TINY_FLIPPED,
            sample = mapByTable("all fonts 123", lowerMap = subscriptLowerMap, digitMap = subscriptDigitMap),
            description = "Lowered subscript characters and chemical/math indices.",
            compatibilityNote = "Unicode defines subscript forms for a subset of Latin lowercase letters and digits 0-9.",
            transform = {
                mapByTable(it.lowercase(), lowerMap = subscriptLowerMap, digitMap = subscriptDigitMap)
            }
        ),
        FontStyle(
            id = "fullwidth",
            name = "Fullwidth Aesthetic",
            category = FontCategory.AESTHETIC_DECOR,
            sample = toFullwidth("All Fonts Keys"),
            description = "Wide-spaced vaporwave fullwidth East Asian Roman glyphs.",
            transform = ::toFullwidth
        ),
        FontStyle(
            id = "spaced",
            name = "Spaced Letters",
            category = FontCategory.AESTHETIC_DECOR,
            sample = "A l l  F o n t s",
            description = "Airy editorial letter spacing for headings and aesthetic captions.",
            transform = { text -> text.toCharArray().joinToString(" ") }
        ),
        FontStyle(
            id = "aesthetic_bracket",
            name = "Aesthetic Bracket",
            category = FontCategory.AESTHETIC_DECOR,
            sample = "【﻿" + toFullwidth("All Fonts") + "】",
            description = "Fullwidth aesthetic text framed inside bold lenticular brackets.",
            transform = { text -> if (text.isBlank()) "" else "【﻿${toFullwidth(text)}】" }
        ),
        FontStyle(
            id = "vintage",
            name = "Vintage Phonetic",
            category = FontCategory.AESTHETIC_DECOR,
            sample = mapByTable("all fonts keys", lowerMap = vintageMap),
            description = "Retro stylized phonetic & Latin-extended character mix.",
            transform = { mapByTable(it.lowercase(), lowerMap = vintageMap) }
        ),
        FontStyle(
            id = "decorative_jp",
            name = "Manga Frame",
            category = FontCategory.AESTHETIC_DECOR,
            sample = "『" + mapWithOffsets("All Fonts", 0x1D49C, 0x1D4B6, exceptions = scriptExceptions) + "』",
            description = "Script text enclosed in traditional Japanese corner quotes.",
            transform = { text ->
                if (text.isBlank()) ""
                else "『${mapWithOffsets(text, 0x1D49C, 0x1D4B6, exceptions = scriptExceptions)}』"
            }
        ),
        FontStyle(
            id = "mixed_unicode",
            name = "Mixed Unicode",
            category = FontCategory.AESTHETIC_DECOR,
            sample = mapByTable("all fonts keys", lowerMap = fancyMixMap),
            description = "Eclectic cross-script Unicode mix for standout usernames.",
            compatibilityNote = "Combines Thai, Greek, Cyrillic, and Latin glyphs; appearance varies slightly by OS.",
            transform = { mapByTable(it.lowercase(), lowerMap = fancyMixMap) }
        ),
        FontStyle(
            id = "fancy_symbols",
            name = "Sparkle Decor",
            category = FontCategory.AESTHETIC_DECOR,
            sample = "✦ " + mapWithOffsets("All Fonts", 0x1D5D4, 0x1D5EE, 0x1D7EC) + " ✦",
            description = "Sans bold text accented with crisp four-point stars.",
            transform = { text ->
                if (text.isBlank()) "" else "✦ ${mapWithOffsets(text, 0x1D5D4, 0x1D5EE, 0x1D7EC)} ✦"
            }
        ),
        FontStyle(
            id = "underlined",
            name = "Underlined",
            category = FontCategory.EFFECTS_GLITCH,
            sample = combineMark("All Fonts Keys", 0x0332),
            description = "Single combining underline attached to every character.",
            transform = { combineMark(it, 0x0332) }
        ),
        FontStyle(
            id = "double_underline",
            name = "Double Underline",
            category = FontCategory.EFFECTS_GLITCH,
            sample = combineMark("All Fonts Keys", 0x0333),
            description = "Bold double combining underline beneath each letter.",
            transform = { combineMark(it, 0x0333) }
        ),
        FontStyle(
            id = "strikethrough",
            name = "Strikethrough",
            category = FontCategory.EFFECTS_GLITCH,
            sample = combineMark("All Fonts Keys", 0x0336),
            description = "Horizontal strikethrough line across every character.",
            transform = { combineMark(it, 0x0336) }
        ),
        FontStyle(
            id = "slash_through",
            name = "Slash Through",
            category = FontCategory.EFFECTS_GLITCH,
            sample = combineMark("All Fonts Keys", 0x0337),
            description = "Diagonal slash overlay across each glyph.",
            transform = { combineMark(it, 0x0337) }
        ),
        FontStyle(
            id = "glitch",
            name = "Glitch Zalgo",
            category = FontCategory.EFFECTS_GLITCH,
            sample = toGlitch("All Fonts"),
            description = "Stacked combining diacritic glitch distortion effect.",
            compatibilityNote = "Heavy combining marks may clip on apps with tight line-height limits.",
            transform = ::toGlitch
        ),
        FontStyle(
            id = "upside_down",
            name = "Upside Down",
            category = FontCategory.TINY_FLIPPED,
            sample = "All Fonts".reversed().map { upsideDownMap[it] ?: it }.joinToString(""),
            description = "Flipped and reversed characters that read upside down.",
            transform = { text ->
                text.reversed().map { upsideDownMap[it] ?: it }.joinToString("")
            }
        ),
        FontStyle(
            id = "reversed",
            name = "Reversed Mirror",
            category = FontCategory.TINY_FLIPPED,
            sample = "All Fonts".reversed().map { mirrorMap[it] ?: it }.joinToString(""),
            description = "Horizontally mirrored letterforms in reverse reading order.",
            transform = { text ->
                text.reversed().map { mirrorMap[it] ?: it }.joinToString("")
            }
        ),
    )

    fun findById(id: String): FontStyle = allFonts.firstOrNull { it.id == id } ?: allFonts.first()

    fun transformChar(styleId: String, ch: Char): String {
        val style = findById(styleId)
        return when (style.id) {
            "calligraphy_crowned", "gothic_framed", "aesthetic_bracket", "decorative_jp", "fancy_symbols" -> {
                // On live keystroke in IME, transform inner character cleanly without wrapping every single letter
                when (style.id) {
                    "calligraphy_crowned" -> mapWithOffsets(ch.toString(), 0x1D4D0, 0x1D4EA)
                    "gothic_framed" -> mapWithOffsets(ch.toString(), 0x1D56C, 0x1D586)
                    "aesthetic_bracket" -> toFullwidth(ch.toString())
                    "decorative_jp" -> mapWithOffsets(ch.toString(), 0x1D49C, 0x1D4B6, exceptions = scriptExceptions)
                    "fancy_symbols" -> mapWithOffsets(ch.toString(), 0x1D5D4, 0x1D5EE, 0x1D7EC)
                    else -> ch.toString()
                }
            }
            "upside_down" -> (upsideDownMap[ch] ?: ch).toString()
            "reversed" -> (mirrorMap[ch] ?: ch).toString()
            "spaced" -> "$ch "
            else -> style.transform(ch.toString())
        }
    }

    fun getCharacterMap(styleId: String): List<Pair<String, String>> {
        val style = findById(styleId)
        val chars = (UPPER + LOWER + DIGITS).toList()
        return chars.map { c ->
            c.toString() to transformChar(style.id, c)
        }
    }
}
