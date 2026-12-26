package com.example.domain

enum class SymbolCategory(val title: String, val iconGlyph: String) {
    HEARTS("Hearts", "♥"),
    STARS("Stars", "✦"),
    ARROWS("Arrows", "➔"),
    FLOWERS("Flowers", "✿"),
    CROWNS("Crowns", "♛"),
    MUSIC("Music", "♫"),
    MATHEMATICAL("Math", "∑"),
    CURRENCY("Currency", "€"),
    WEATHER("Weather", "☀"),
    RELIGIOUS_CULTURAL("Cultural", "☯"),
    GEOMETRIC("Geometric", "◆"),
    CHESS("Chess", "♞"),
    CARDS("Cards", "♠"),
    BRACKETS("Brackets", "『』"),
    DIVIDERS("Lines & Dividers", "═"),
    ZODIAC("Zodiac", "♌"),
    ROMAN("Roman Numerals", "Ⅹ"),
    GREEK("Greek Letters", "Ω"),
    JAPANESE("Japanese", "桜"),
    KOREAN("Korean", "한"),
    CHINESE("Chinese", "龍"),
    SPECIAL("Special Unicode", "⌘"),
    EMOJI_COMBOS("Emoji Combos", "✨🌙"),
}

data class SymbolItem(
    val glyph: String,
    val name: String,
    val category: SymbolCategory,
    val keywords: List<String> = emptyList(),
)

object SymbolsCatalog {

    private fun items(category: SymbolCategory, entries: List<Pair<String, String>>): List<SymbolItem> =
        entries.map { (glyph, name) ->
            SymbolItem(
                glyph = glyph,
                name = name,
                category = category,
                keywords = name.lowercase().split(" ", "-", "/") + category.title.lowercase(),
            )
        }

    val allSymbols: List<SymbolItem> = buildList {
        addAll(
            items(
                SymbolCategory.HEARTS,
                listOf(
                    "♥" to "Black Heart", "♡" to "White Heart", "❤" to "Heavy Heart",
                    "❥" to "Rotated Heart", "❣" to "Heart Exclamation", "ღ" to "Georgian Heart",
                    "❦" to "Floral Heart", "❧" to "Rotated Floral Heart", "💘" to "Cupid Arrow Heart",
                    "💝" to "Ribbon Heart", "💖" to "Sparkling Heart", "💗" to "Growing Heart",
                    "💓" to "Beating Heart", "💞" to "Revolving Hearts", "💕" to "Two Hearts",
                    "🖤" to "Obsidian Heart", "🤍" to "Pure Heart", "🩵" to "Cyan Heart",
                    "💛" to "Amber Heart", "❤️‍🔥" to "Sacred Flame Heart",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.STARS,
                listOf(
                    "★" to "Solid Star", "☆" to "Outline Star", "✦" to "Four Point Star",
                    "✧" to "White Four Point Star", "✩" to "Stress Outlined Star", "✪" to "Circled Star",
                    "✫" to "Open Center Star", "✬" to "Black Center Star", "✭" to "Outlined Black Star",
                    "✮" to "Heavy Outlined Star", "✯" to "Pinwheel Star", "✰" to "Shadowed Star",
                    "✴" to "Eight Pointed Star", "✵" to "Eight Pointed Pinwheel", "✶" to "Six Pointed Star",
                    "✷" to "Heavy Eight Pointed", "✸" to "Heavy Twelve Pointed", "✹" to "Twelve Pointed Star",
                    "✺" to "Sixteen Pointed Star", "❂" to "Sunburst Star", "✨" to "Sparkles",
                    "🌟" to "Glowing Star", "💫" to "Dizzy Star", "🌠" to "Shooting Star",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.ARROWS,
                listOf(
                    "→" to "Right Arrow", "←" to "Left Arrow", "↑" to "Up Arrow", "↓" to "Down Arrow",
                    "↔" to "Left Right Arrow", "↕" to "Up Down Arrow", "➔" to "Heavy Wide Arrow",
                    "➜" to "Heavy Round Tip", "➝" to "Triangle Head Arrow", "➞" to "Heavy Triangle Arrow",
                    "➡" to "Black Right Arrow", "➢" to "Three-D Top Arrow", "➣" to "Three-D Bottom Arrow",
                    "➤" to "Black Arrowhead", "➥" to "Curved Down Right", "➦" to "Curved Up Right",
                    "↺" to "Anticlockwise Circle", "↻" to "Clockwise Circle", "⇄" to "Right Left Arrows",
                    "⇅" to "Up Down Arrows", "⇆" to "Left Right Pair", "⇒" to "Double Right Arrow",
                    "⇐" to "Double Left Arrow", "⇔" to "Double Equivalence", "➳" to "Feathered Arrow",
                    "➴" to "Swallowtail Arrow", "➵" to "Fancy Bow Arrow", "➸" to "Loop Arrow",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.FLOWERS,
                listOf(
                    "✿" to "Black Florette", "❀" to "White Florette", "❁" to "Eight Petalled Florette",
                    "❃" to "Four Teardrop Florette", "❋" to "Heavy Teardrop Asterisk", "✾" to "Six Petalled Florette",
                    "✽" to "Heavy Six Petalled", "✼" to "Open Center Florette", "✻" to "Teardrop Spoked",
                    "❊" to "Eight Petalled Pinwheel", "☘" to "Shamrock", "🍀" to "Four Leaf Clover",
                    "🌸" to "Cherry Blossom", "🌹" to "Rose", "🌺" to "Hibiscus",
                    "🌻" to "Sunflower", "🌼" to "Blossom", "🌷" to "Tulip",
                    "🥀" to "Wilted Rose", "💐" to "Bouquet", "🪷" to "Lotus",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.CROWNS,
                listOf(
                    "👑" to "Royal Crown", "♛" to "Black Queen Crown", "♕" to "White Queen Crown",
                    "♚" to "Black King Crown", "♔" to "White King Crown", "⚜" to "Fleur De Lis",
                    "🔱" to "Trident Emblem", "🏆" to "Championship Trophy", "🎖" to "Honor Medal",
                    "💎" to "Gemstone", "💠" to "Diamond Blossom", "꧁" to "Royal Left Wing",
                    "꧂" to "Royal Right Wing",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.MUSIC,
                listOf(
                    "♪" to "Eighth Note", "♫" to "Beamed Eighth Notes", "♬" to "Beamed Sixteenth Notes",
                    "♩" to "Quarter Note", "♭" to "Music Flat", "♮" to "Music Natural",
                    "♯" to "Music Sharp", "𝄞" to "Treble Clef", "𝄢" to "Bass Clef",
                    "🎵" to "Musical Note", "🎶" to "Musical Notes", "🎼" to "Musical Score",
                    "🎤" to "Studio Mic", "🎧" to "Headphones", "🎸" to "Guitar", "🎹" to "Keyboard Keys",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.MATHEMATICAL,
                listOf(
                    "±" to "Plus Minus", "×" to "Multiply", "÷" to "Divide", "√" to "Square Root",
                    "∞" to "Infinity", "≈" to "Approximately", "≠" to "Not Equal", "≤" to "Less Or Equal",
                    "≥" to "Greater Or Equal", "∑" to "Summation", "∏" to "Product", "∫" to "Integral",
                    "∂" to "Partial Diff", "∇" to "Nabla", "∆" to "Delta Increment", "∈" to "Element Of",
                    "∉" to "Not Element Of", "∩" to "Intersection", "∪" to "Union", "⊂" to "Subset",
                    "⊃" to "Superset", "∀" to "For All", "∃" to "There Exists", "∴" to "Therefore",
                    "∵" to "Because", "∠" to "Angle", "°" to "Degree", "‰" to "Per Mille",
                    "½" to "One Half", "⅓" to "One Third", "¼" to "One Quarter", "¾" to "Three Quarters",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.CURRENCY,
                listOf(
                    "$" to "US Dollar", "€" to "Euro", "£" to "British Pound", "¥" to "Yen / Yuan",
                    "₹" to "Indian Rupee", "₦" to "Nigerian Naira", "₵" to "Ghana Cedi", "₿" to "Bitcoin",
                    "¢" to "Cent", "₩" to "Korean Won", "₽" to "Russian Ruble", "₫" to "Vietnamese Dong",
                    "฿" to "Thai Baht", "₴" to "Ukrainian Hryvnia", "₺" to "Turkish Lira", "₪" to "New Shekel",
                    "₱" to "Philippine Peso", "₣" to "French Franc", "KSh" to "Kenyan Shilling",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.WEATHER,
                listOf(
                    "☀" to "Sun Rays", "☁" to "Cloud", "☂" to "Umbrella", "☃" to "Snowman",
                    "☄" to "Comet", "☼" to "White Sun", "☽" to "First Quarter Moon", "☾" to "Last Quarter Moon",
                    "❄" to "Snowflake", "❅" to "Tight Snowflake", "❆" to "Heavy Snowflake", "⚡" to "High Voltage",
                    "🌈" to "Rainbow", "🌊" to "Ocean Wave", "🔥" to "Flame", "🌪" to "Tornado",
                    "🌙" to "Crescent Moon", "🌤" to "Sun Behind Cloud",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.RELIGIOUS_CULTURAL,
                listOf(
                    "✝" to "Latin Cross", "✞" to "Shadowed Cross", "✟" to "Outlined Cross",
                    "✠" to "Maltese Cross", "✡" to "Star Of David", "☪" to "Star And Crescent",
                    "☸" to "Dharma Wheel", "ॐ" to "Om Symbol", "☯" to "Yin Yang",
                    "☦" to "Orthodox Cross", "☥" to "Ankh", "☬" to "Khanda",
                    "⛩" to "Shinto Torii", "🕊" to "Peace Dove", "♾" to "Eternal Infinity",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.GEOMETRIC,
                listOf(
                    "■" to "Black Square", "□" to "White Square", "▢" to "Rounded Square", "▣" to "Nested Square",
                    "▪" to "Small Black Square", "▫" to "Small White Square", "◆" to "Black Diamond",
                    "◇" to "White Diamond", "◈" to "Nested Diamond", "◉" to "Fisheye Circle",
                    "◊" to "Lozenge", "○" to "White Circle", "●" to "Black Circle", "◐" to "Half Circle Left",
                    "◑" to "Half Circle Right", "▲" to "Up Triangle", "△" to "Outline Up Triangle",
                    "▼" to "Down Triangle", "▽" to "Outline Down Triangle", "◀" to "Left Triangle",
                    "▶" to "Right Triangle", "⬟" to "Black Pentagon", "⬢" to "Black Hexagon", "⬡" to "White Hexagon",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.CHESS,
                listOf(
                    "♔" to "White King", "♕" to "White Queen", "♖" to "White Rook",
                    "♗" to "White Bishop", "♘" to "White Knight", "♙" to "White Pawn",
                    "♚" to "Black King", "♛" to "Black Queen", "♜" to "Black Rook",
                    "♝" to "Black Bishop", "♞" to "Black Knight", "♟" to "Black Pawn",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.CARDS,
                listOf(
                    "♠" to "Black Spade", "♥" to "Black Heart", "♦" to "Black Diamond", "♣" to "Black Club",
                    "♤" to "White Spade", "♡" to "White Heart", "♢" to "White Diamond", "♧" to "White Club",
                    "🃏" to "Joker Card", "🎴" to "Flower Card",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.BRACKETS,
                listOf(
                    "【" to "Left Lenticular", "】" to "Right Lenticular", "『" to "Left Double Corner",
                    "』" to "Right Double Corner", "「" to "Left Corner", "」" to "Right Corner",
                    "《" to "Left Double Angle", "》" to "Right Double Angle", "〈" to "Left Angle",
                    "〉" to "Right Angle", "〚" to "Left White Square", "〛" to "Right White Square",
                    "〖" to "Left White Lenticular", "〗" to "Right White Lenticular",
                    "〔" to "Left Tortoise", "〕" to "Right Tortoise", "༺" to "Tibetan Left Wing",
                    "༻" to "Tibetan Right Wing", "꧁" to "Javanese Left", "꧂" to "Javanese Right",
                    "≪" to "Much Less", "≫" to "Much Greater",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.DIVIDERS,
                listOf(
                    "─" to "Light Horizontal", "━" to "Heavy Horizontal", "│" to "Light Vertical",
                    "┃" to "Heavy Vertical", "┄" to "Triple Dash", "┈" to "Quadruple Dash",
                    "═" to "Double Horizontal", "║" to "Double Vertical", "╔" to "Double Top Left",
                    "╗" to "Double Top Right", "╚" to "Double Bottom Left", "╝" to "Double Bottom Right",
                    "╠" to "Double T Left", "╣" to "Double T Right", "╦" to "Double T Down",
                    "╩" to "Double T Up", "╬" to "Double Cross", "╭" to "Arc Top Left",
                    "╮" to "Arc Top Right", "╯" to "Arc Bottom Right", "╰" to "Arc Bottom Left",
                    "▀" to "Upper Half Block", "▄" to "Lower Half Block", "█" to "Full Block",
                    "░" to "Light Shade", "▒" to "Medium Shade", "▓" to "Dark Shade",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.ZODIAC,
                listOf(
                    "♈" to "Aries", "♉" to "Taurus", "♊" to "Gemini", "♋" to "Cancer",
                    "♌" to "Leo", "♍" to "Virgo", "♎" to "Libra", "♏" to "Scorpio",
                    "♐" to "Sagittarius", "♑" to "Capricorn", "♒" to "Aquarius", "♓" to "Pisces",
                    "⛎" to "Ophiuchus",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.ROMAN,
                listOf(
                    "Ⅰ" to "Roman I", "Ⅱ" to "Roman II", "Ⅲ" to "Roman III", "Ⅳ" to "Roman IV",
                    "Ⅴ" to "Roman V", "Ⅵ" to "Roman VI", "Ⅶ" to "Roman VII", "Ⅷ" to "Roman VIII",
                    "Ⅸ" to "Roman IX", "Ⅹ" to "Roman X", "Ⅺ" to "Roman XI", "Ⅻ" to "Roman XII",
                    "Ⅼ" to "Roman L (50)", "Ⅽ" to "Roman C (100)", "Ⅾ" to "Roman D (500)", "Ⅿ" to "Roman M (1000)",
                    "ⅰ" to "Small i", "ⅱ" to "Small ii", "ⅲ" to "Small iii", "ⅳ" to "Small iv", "ⅴ" to "Small v",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.GREEK,
                listOf(
                    "Α" to "Alpha", "Β" to "Beta", "Γ" to "Gamma", "Δ" to "Delta", "Ε" to "Epsilon",
                    "Ζ" to "Zeta", "Η" to "Eta", "Θ" to "Theta", "Ι" to "Iota", "Κ" to "Kappa",
                    "Λ" to "Lambda", "Μ" to "Mu", "Ν" to "Nu", "Ξ" to "Xi", "Ο" to "Omicron",
                    "Π" to "Pi", "Ρ" to "Rho", "Σ" to "Sigma", "Τ" to "Tau", "Υ" to "Upsilon",
                    "Φ" to "Phi", "Χ" to "Chi", "Ψ" to "Psi", "Ω" to "Omega",
                    "α" to "alpha", "β" to "beta", "γ" to "gamma", "δ" to "delta", "θ" to "theta",
                    "λ" to "lambda", "μ" to "mu", "π" to "pi", "σ" to "sigma", "φ" to "phi", "ψ" to "psi", "ω" to "omega",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.JAPANESE,
                listOf(
                    "あ" to "Hiragana A", "い" to "Hiragana I", "う" to "Hiragana U", "え" to "Hiragana E", "お" to "Hiragana O",
                    "か" to "Hiragana Ka", "き" to "Hiragana Ki", "く" to "Hiragana Ku", "け" to "Hiragana Ke", "こ" to "Hiragana Ko",
                    "桜" to "Sakura Blossom", "夢" to "Yume Dream", "愛" to "Ai Love", "光" to "Hikari Light",
                    "心" to "Kokoro Heart", "星" to "Hoshi Star", "月" to "Tsuki Moon", "風" to "Kaze Wind",
                    "花" to "Hana Flower", "雪" to "Yuki Snow", "龍" to "Ryu Dragon", "ツ" to "Katakana Tsu",
                    "シ" to "Katakana Shi", "ー" to "Long Sound Mark", "〆" to "Shime Seal", "々" to "Iteration Mark",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.KOREAN,
                listOf(
                    "ㄱ" to "Giyeok", "ㄴ" to "Nieun", "ㄷ" to "Digeut", "ㄹ" to "Rieul", "ㅁ" to "Mieum",
                    "ㅂ" to "Bieup", "ㅅ" to "Siot", "ㅇ" to "Ieung", "ㅈ" to "Jieut", "ㅊ" to "Chieut",
                    "ㅎ" to "Hieut", "ㅏ" to "Vowel A", "ㅓ" to "Vowel Eo", "ㅗ" to "Vowel O", "ㅜ" to "Vowel U",
                    "사랑" to "Sarang Love", "별" to "Byeol Star", "달" to "Dal Moon", "빛" to "Bit Light",
                    "꿈" to "Kkum Dream", "꽃" to "Kkot Flower", "하늘" to "Haneul Sky",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.CHINESE,
                listOf(
                    "愛" to "Love", "龍" to "Dragon", "鳳" to "Phoenix", "福" to "Good Fortune",
                    "壽" to "Longevity", "喜" to "Double Happiness", "財" to "Prosperity", "祥" to "Auspicious",
                    "安" to "Peace", "道" to "The Way", "禅" to "Zen", "美" to "Beauty",
                    "樂" to "Joy / Music", "春" to "Spring", "夏" to "Summer", "秋" to "Autumn",
                    "冬" to "Winter", "天" to "Heaven", "地" to "Earth", "水" to "Water", "山" to "Mountain",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.SPECIAL,
                listOf(
                    "§" to "Section Sign", "¶" to "Pilcrow", "†" to "Dagger", "‡" to "Double Dagger",
                    "•" to "Bullet", "‣" to "Triangle Bullet", "◦" to "White Bullet", "※" to "Reference Mark",
                    "⁂" to "Asterism", "⁎" to "Low Asterisk", "⁑" to "Two Asterisks", "℃" to "Celsius",
                    "℉" to "Fahrenheit", "№" to "Numero Sign", "™" to "Trademark", "®" to "Registered",
                    "©" to "Copyright", "℠" to "Service Mark", "⌘" to "Command Loop", "⌥" to "Option Key",
                    "⇧" to "Shift Key", "⏎" to "Return Key", "⌫" to "Delete Key", "⚛" to "Atom Symbol",
                )
            )
        )
        addAll(
            items(
                SymbolCategory.EMOJI_COMBOS,
                listOf(
                    "✨🌙✨" to "Starlight Moon", "🌸💫🦋" to "Blossom Butterfly", "🔥💯🚀" to "Rocket Hype",
                    "👑💎⚡" to "Royal Energy", "🖤🥀⛓️" to "Dark Aesthetic", "🌈☀️🌊" to "Summer Tide",
                    "🎧🎶🌃" to "Midnight Beats", "☕📖🕯️" to "Cozy Study", "💌🌹✨" to "Love Letter",
                    "🎮🏆⚡" to "Pro Gamer", "🌿🍃🕊️" to "Peaceful Nature", "❄️✨🤍" to "Winter Frost",
                )
            )
        )
    }

    fun byCategory(category: SymbolCategory): List<SymbolItem> =
        allSymbols.filter { it.category == category }

    fun search(query: String): List<SymbolItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allSymbols
        return allSymbols.filter {
            it.glyph.contains(q) ||
                it.name.lowercase().contains(q) ||
                it.keywords.any { k -> k.contains(q) }
        }
    }
}
