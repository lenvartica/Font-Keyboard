package com.example.ime

import com.example.data.KeyboardLanguage

object KeyboardLayoutDefinitions {

    val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    fun letterRows(language: KeyboardLanguage): List<List<String>> = when (language) {
        KeyboardLanguage.FR -> listOf(
            listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
            listOf("w", "x", "c", "v", "b", "n", "'"),
        )
        KeyboardLanguage.DE -> listOf(
            listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("y", "x", "c", "v", "b", "n", "m"),
        )
        else -> listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m"),
        )
    }

    val symbolsPage1: List<List<String>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?", "~", "`"),
    )

    val symbolsPage2: List<List<String>> = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ"),
        listOf("£", "€", "¥", "¢", "^", "°", "=", "{", "}", "\\"),
        listOf("%", "©", "®", "™", "✓", "[", "]", "<", ">"),
    )

    val mathRows: List<List<String>> = listOf(
        listOf("1", "2", "3", "+", "-", "×", "÷", "="),
        listOf("4", "5", "6", "≠", "≈", "≤", "≥", "√"),
        listOf("7", "8", "9", "∞", "∑", "∏", "∫", "π"),
        listOf("0", ".", "±", "%", "°", "²", "³", "½"),
    )

    val longPressAlternatives: Map<String, List<String>> = mapOf(
        "a" to listOf("á", "à", "â", "ä", "ã", "å", "æ", "ā"),
        "e" to listOf("é", "è", "ê", "ë", "ē", "€", "3"),
        "i" to listOf("í", "ì", "î", "ï", "ī", "8"),
        "o" to listOf("ó", "ò", "ô", "ö", "õ", "ø", "ō", "9"),
        "u" to listOf("ú", "ù", "û", "ü", "ū", "7"),
        "c" to listOf("ç", "ć", "č", "©"),
        "n" to listOf("ñ", "ń", "ŋ"),
        "s" to listOf("ß", "ś", "š", "$"),
        "y" to listOf("ý", "ÿ", "¥", "6"),
        "z" to listOf("ž", "ź", "ż"),
        "l" to listOf("ł", "£"),
        "d" to listOf("ð", "đ"),
        "r" to listOf("ř", "®"),
        "t" to listOf("þ", "ť", "™", "5"),
        "q" to listOf("1", "«", "»"),
        "w" to listOf("2", "ŵ"),
        "p" to listOf("0", "¶"),
        "." to listOf(".", ",", "!", "?", ":", ";", "'", "\"", "-", "/", "@", "#", "…"),
        "," to listOf(",", ";", ":", "!", "?", "✦", "•"),
        "1" to listOf("¹", "₁", "½", "⅓", "¼", "Ⅰ"),
        "2" to listOf("²", "₂", "⅔", "Ⅱ"),
        "3" to listOf("³", "₃", "¾", "Ⅲ"),
        "0" to listOf("⁰", "₀", "°", "∅", "∞"),
        "$" to listOf("$", "€", "£", "¥", "₹", "₦", "₵", "₿"),
        "-" to listOf("-", "—", "–", "•", "─", "═"),
    )
}
