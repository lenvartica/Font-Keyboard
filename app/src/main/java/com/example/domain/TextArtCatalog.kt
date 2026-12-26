package com.example.domain

enum class TextArtCategory(val title: String) {
    ALL("All"),
    NAME_DECOR("Name Decor"),
    USERNAMES("Usernames"),
    BIOS("Bio Builder"),
    CAPTIONS("Captions"),
    HEADINGS("Headings & Signatures"),
    ASCII_ART("ASCII & Kaomoji"),
    BOX_DRAWING("Box Art & Borders"),
    SYMMETRICAL("Symmetrical"),
    EMOJI_ART("Emoji Art"),
    DIVIDERS("Dividers"),
}

data class TextArtTemplate(
    val id: String,
    val title: String,
    val category: TextArtCategory,
    val preview: String,
    val generate: (String) -> String,
)

object TextArtCatalog {

    private fun cleanInput(raw: String, fallback: String = "ALL FONTS"): String =
        raw.trim().ifEmpty { fallback }

    val templates: List<TextArtTemplate> = listOf(
        // Name Decor
        TextArtTemplate(
            id = "name_crown_royal",
            title = "Royal Crown Name",
            category = TextArtCategory.NAME_DECOR,
            preview = "꧁♛ 𝒜𝓁𝓁 ℱℴ𝓃𝓉𝓈 ♛꧂",
            generate = { input ->
                val txt = UnicodeFontEngine.findById("bold_script").transform(cleanInput(input, "Your Name"))
                "꧁♛ $txt ♛꧂"
            }
        ),
        TextArtTemplate(
            id = "name_starlight",
            title = "Starlight Wings",
            category = TextArtCategory.NAME_DECOR,
            preview = "✦°• 𝐀𝐥𝐥 𝐅𝐨𝐧𝐭𝐬 •°✦",
            generate = { input ->
                val txt = UnicodeFontEngine.findById("bold").transform(cleanInput(input, "Your Name"))
                "✦°• $txt •°✦"
            }
        ),
        TextArtTemplate(
            id = "name_floral",
            title = "Sakura Profile Name",
            category = TextArtCategory.NAME_DECOR,
            preview = "✿『 ᴀʟʟ ꜰᴏɴᴛꜱ 』✿",
            generate = { input ->
                val txt = UnicodeFontEngine.findById("small_caps").transform(cleanInput(input, "Your Name"))
                "✿『 $txt 』✿"
            }
        ),
        // Usernames
        TextArtTemplate(
            id = "user_cyber",
            title = "Cyber Handle",
            category = TextArtCategory.USERNAMES,
            preview = "⚡ 𝕯𝖊𝖈𝖆𝖓_𝕶𝖊𝖞𝖘 ⚡",
            generate = { input ->
                val slug = cleanInput(input, "username").replace(" ", "_")
                "⚡ ${UnicodeFontEngine.findById("bold_fraktur").transform(slug)} ⚡"
            }
        ),
        TextArtTemplate(
            id = "user_minimal",
            title = "Minimalist Tag",
            category = TextArtCategory.USERNAMES,
            preview = "【 𝚊𝚕𝚕.𝚏𝚘𝚗𝚝𝚜 】",
            generate = { input ->
                val slug = cleanInput(input, "creator").lowercase().replace(" ", ".")
                "【 ${UnicodeFontEngine.findById("monospace").transform(slug)} 】"
            }
        ),
        TextArtTemplate(
            id = "user_verified",
            title = "Elite Gamer Tag",
            category = TextArtCategory.USERNAMES,
            preview = "乡 𝗔𝗟𝗟 𝗙𝗢𝗡𝗧𝗦 乡",
            generate = { input ->
                val txt = UnicodeFontEngine.findById("sans_bold").transform(cleanInput(input, "PLAYER").uppercase())
                "乡 $txt 乡"
            }
        ),
        // Bio Builder
        TextArtTemplate(
            id = "bio_creator",
            title = "Creator Studio Bio",
            category = TextArtCategory.BIOS,
            preview = "╔═✦ Creator Bio ✦═╗\n│ ✦ Design & Art\n╚═══════════════╝",
            generate = { input ->
                val title = UnicodeFontEngine.findById("sans_bold").transform(cleanInput(input, "Digital Creator"))
                """
                ╭─── ✦ ───╮
                $title
                ✦ Typography • Art • Vision
                ✦ Every Font. Every Creation.
                ╰─── ✦ ───╯
                """.trimIndent()
            }
        ),
        TextArtTemplate(
            id = "bio_aesthetic",
            title = "Aesthetic Soft Bio",
            category = TextArtCategory.BIOS,
            preview = "｡ﾟﾟ･｡･ﾟﾟ｡\nﾟ。 𝒜𝑒𝓈𝓉𝒽𝑒𝓉𝒾𝒸\n　ﾟ･｡･ﾟ",
            generate = { input ->
                val line = UnicodeFontEngine.findById("script").transform(cleanInput(input, "Dreaming in Unicode"))
                """
                ｡ﾟﾟ･｡･ﾟﾟ｡
                ﾟ。 $line
                　ﾟ･｡･ﾟ
                ✨ ✧ 🌙 ✧ ✨
                """.trimIndent()
            }
        ),
        // Captions & Message Decor
        TextArtTemplate(
            id = "caption_spotlight",
            title = "Spotlight Caption",
            category = TextArtCategory.CAPTIONS,
            preview = "━━━✦ 𝗦𝗣𝗢𝗧𝗟𝗜𝗚𝗛𝗧 ✦━━━",
            generate = { input ->
                val body = UnicodeFontEngine.findById("sans_bold").transform(cleanInput(input, "New Drop Today"))
                "━━━━━━ ✦ ━━━━━━\n✨ $body ✨\n━━━━━━ ✦ ━━━━━━"
            }
        ),
        TextArtTemplate(
            id = "caption_quote",
            title = "Editorial Quote Card",
            category = TextArtCategory.CAPTIONS,
            preview = "❝ 𝐼𝑛𝑠𝑝𝑖𝑟𝑒𝑑 𝑏𝑦 𝑑𝑒𝑠𝑖𝑔𝑛 ❞",
            generate = { input ->
                val quote = UnicodeFontEngine.findById("italic").transform(cleanInput(input, "Words become art"))
                "❝ $quote ❞\n— ✧ —"
            }
        ),
        // Headings & Signatures
        TextArtTemplate(
            id = "heading_double",
            title = "Double-Line Heading",
            category = TextArtCategory.HEADINGS,
            preview = "═════ ◈ 𝐇𝐄𝐀𝐃𝐈𝐍𝐆 ◈ ═════",
            generate = { input ->
                val h = UnicodeFontEngine.findById("bold").transform(cleanInput(input, "ANNOUNCEMENT").uppercase())
                "═════ ◈ $h ◈ ═════"
            }
        ),
        TextArtTemplate(
            id = "signature_pen",
            title = "Calligraphy Signature",
            category = TextArtCategory.HEADINGS,
            preview = "🖋️ 𝓑𝓮𝓼𝓽 𝓻𝓮𝓰𝓪𝓻𝓭𝓼,\n✦ 𝓓𝓮𝓬𝓪𝓷 𝓚𝓸𝓷𝓷𝓮𝓬𝓽",
            generate = { input ->
                val sig = UnicodeFontEngine.findById("bold_script").transform(cleanInput(input, "Lenny Muriuki"))
                "🖋️ $sig\n━━━━━━━ ✦ ━━━━━━━"
            }
        ),
        // Box Drawing Art
        TextArtTemplate(
            id = "box_double",
            title = "Double Frame Box",
            category = TextArtCategory.BOX_DRAWING,
            preview = "╔══════════════╗\n║  ALL FONTS   ║\n╚══════════════╝",
            generate = { input ->
                val text = cleanInput(input, "ALL FONTS KEYS")
                val pad = (text.length + 4).coerceAtLeast(14)
                val bar = "═".repeat(pad)
                "╔$bar╗\n║  $text  ║\n╚$bar╝"
            }
        ),
        TextArtTemplate(
            id = "box_rounded",
            title = "Rounded Studio Frame",
            category = TextArtCategory.BOX_DRAWING,
            preview = "╭──────────────╮\n│  Studio Art  │\n╰──────────────╯",
            generate = { input ->
                val text = cleanInput(input, "Studio Frame")
                val pad = (text.length + 4).coerceAtLeast(14)
                val bar = "─".repeat(pad)
                "╭$bar╮\n│  $text  │\n╰$bar╯"
            }
        ),
        TextArtTemplate(
            id = "box_shaded",
            title = "Shaded Banner Block",
            category = TextArtCategory.BOX_DRAWING,
            preview = "▓▒░ 𝗔𝗟𝗟 𝗙𝗢𝗡𝗧𝗦 ░▒▓",
            generate = { input ->
                val text = UnicodeFontEngine.findById("sans_bold").transform(cleanInput(input, "FEATURED").uppercase())
                "▓▒░ $text ░▒▓"
            }
        ),
        // Symmetrical
        TextArtTemplate(
            id = "sym_diamond",
            title = "Diamond Symmetry",
            category = TextArtCategory.SYMMETRICAL,
            preview = "✧･ﾟ: *✧･ﾟ:* Text *:･ﾟ✧*:･ﾟ✧",
            generate = { input ->
                val t = cleanInput(input, "Symmetry")
                "✧･ﾟ: *✧･ﾟ:* $t *:･ﾟ✧*:･ﾟ✧"
            }
        ),
        TextArtTemplate(
            id = "sym_ornate",
            title = "Ornate Mirror Crest",
            category = TextArtCategory.SYMMETRICAL,
            preview = "༺═── ✦ 𝕮𝖗𝖊𝖘𝖙 ✦ ──═༻",
            generate = { input ->
                val t = UnicodeFontEngine.findById("bold_fraktur").transform(cleanInput(input, "Crest"))
                "༺═── ✦ $t ✦ ──═༻"
            }
        ),
        // ASCII & Kaomoji
        TextArtTemplate(
            id = "ascii_sparkle_cheer",
            title = "Happy Sparkle Kaomoji",
            category = TextArtCategory.ASCII_ART,
            preview = "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
            generate = { input ->
                val t = cleanInput(input, "")
                if (t.isEmpty()) "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧" else "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧ $t"
            }
        ),
        TextArtTemplate(
            id = "ascii_music_vibe",
            title = "Music Studio Vibe",
            category = TextArtCategory.ASCII_ART,
            preview = "♪┏(・o･)┛♪┗( ･o･)┓♪",
            generate = { input ->
                val t = cleanInput(input, "")
                if (t.isEmpty()) "♪┏(・o･)┛♪┗( ･o･)┓♪" else "♪┏(・o･)┛♪ $t ♪┗( ･o･)┓♪"
            }
        ),
        TextArtTemplate(
            id = "ascii_love_hug",
            title = "Heart Bear ASCII",
            category = TextArtCategory.ASCII_ART,
            preview = "ʕっ•ᴥ•ʔっ ♥",
            generate = { input ->
                val t = cleanInput(input, "")
                if (t.isEmpty()) "ʕっ•ᴥ•ʔっ ♥" else "ʕっ•ᴥ•ʔっ ♥ $t"
            }
        ),
        TextArtTemplate(
            id = "ascii_cat_banner",
            title = "ASCII Cat Sign",
            category = TextArtCategory.ASCII_ART,
            preview = " /\\_/\\ \n( o.o )\n > ^ <",
            generate = { input ->
                val t = cleanInput(input, "MEOW")
                " /\\_/\\ \n( o.o )  [ $t ]\n > ^ <"
            }
        ),
        // Emoji Art
        TextArtTemplate(
            id = "emoji_heart_frame",
            title = "Heart Mosaic Frame",
            category = TextArtCategory.EMOJI_ART,
            preview = "✨💖✨💖✨\n💖  LOVE  💖\n✨💖✨💖✨",
            generate = { input ->
                val t = cleanInput(input, "LOVE")
                "✨💖✨💖✨\n💖 $t 💖\n✨💖✨💖✨"
            }
        ),
        TextArtTemplate(
            id = "emoji_crown_pyramid",
            title = "Crown & Flame Banner",
            category = TextArtCategory.EMOJI_ART,
            preview = "🔥👑🔥\n⚡ KING ⚡\n💎✨💎",
            generate = { input ->
                val t = cleanInput(input, "ROYAL").uppercase()
                "🔥👑🔥\n⚡ $t ⚡\n💎✨💎"
            }
        ),
        // Dividers
        TextArtTemplate(
            id = "div_stars",
            title = "Starlight Divider",
            category = TextArtCategory.DIVIDERS,
            preview = "•─────⋅☾ ✦ ☽⋅─────•",
            generate = { input ->
                val t = input.trim()
                if (t.isEmpty()) "•─────⋅☾ ✦ ☽⋅─────•" else "•───⋅☾ $t ☽⋅───•"
            }
        ),
        TextArtTemplate(
            id = "div_arrows",
            title = "Arrow Wave Separator",
            category = TextArtCategory.DIVIDERS,
            preview = "»»————-　★　————-««",
            generate = { input ->
                val t = input.trim()
                if (t.isEmpty()) "»»————-　★　————-««" else "»»——　$t　——««"
            }
        ),
        TextArtTemplate(
            id = "div_floral",
            title = "Floral Vine Divider",
            category = TextArtCategory.DIVIDERS,
            preview = "─── ･ ｡ﾟ☆: *.☽ .* :☆ﾟ. ───",
            generate = { input ->
                val t = input.trim()
                if (t.isEmpty()) "─── ･ ｡ﾟ☆: *.☽ .* :☆ﾟ. ───" else "── ｡ﾟ☆ $t ☆ﾟ. ──"
            }
        ),
        TextArtTemplate(
            id = "div_double_bar",
            title = "Geometric Bar Divider",
            category = TextArtCategory.DIVIDERS,
            preview = "▬▬▬▬▬▬▬▬▬ஜ۩۞۩ஜ▬▬▬▬▬▬▬▬▬",
            generate = { input ->
                val t = input.trim()
                if (t.isEmpty()) "▬▬▬▬▬▬ஜ۩۞۩ஜ▬▬▬▬▬▬" else "▬▬▬ஜ $t ஜ▬▬▬"
            }
        ),
    )

    val quickDecorators: List<Pair<String, String>> = listOf(
        "✦ " to " ✦",
        "♛ " to " ♛",
        "꧁ " to " ꧂",
        "『 " to " 』",
        "【 " to " 】",
        "✿ " to " ✿",
        "♥ " to " ♥",
        "⚡ " to " ⚡",
        "༺ " to " ༻",
        "❝ " to " ❞",
    )

    val quickArtSnippets: List<String> = listOf(
        "✦•··············•✦",
        "꧁༒☬ ✦ ☬༒꧂",
        "•─────⋅☾ ✦ ☽⋅─────•",
        "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
        "ʕっ•ᴥ•ʔっ ♥",
        "╔════ ✦ ════╗\n║           ║\n╚════ ✦ ════╝",
        "✧･ﾟ: *✧･ﾟ:*  *:･ﾟ✧*:･ﾟ✧",
        "▓▒░ ✦ ░▒▓",
        "♪┏(・o･)┛♪┗( ･o･)┓♪",
        "─── ･ ｡ﾟ☆: *.☽ .* :☆ﾟ. ───",
    )
}
