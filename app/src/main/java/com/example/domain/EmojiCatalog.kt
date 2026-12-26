package com.example.domain

enum class EmojiCategory(val title: String, val icon: String) {
    SMILEYS("Smileys", "😀"),
    HEARTS_GESTURES("Hearts & Hands", "🫶"),
    NATURE_COSMIC("Cosmic & Nature", "🌙"),
    OBJECTS_MUSIC("Studio & Tech", "🎹"),
    CELEBRATION("Vibes & Awards", "🏆"),
    COMBOS("Emoji Combos", "✨"),
}

data class EmojiItem(
    val glyph: String,
    val label: String,
    val category: EmojiCategory,
)

object EmojiCatalog {
    val allEmojis: List<EmojiItem> = listOf(
        // Smileys
        EmojiItem("😀", "Grinning", EmojiCategory.SMILEYS),
        EmojiItem("😄", "Happy Smile", EmojiCategory.SMILEYS),
        EmojiItem("😁", "Beaming", EmojiCategory.SMILEYS),
        EmojiItem("😂", "Joy Tears", EmojiCategory.SMILEYS),
        EmojiItem("🤣", "ROFL", EmojiCategory.SMILEYS),
        EmojiItem("😊", "Warm Blush", EmojiCategory.SMILEYS),
        EmojiItem("😇", "Halo", EmojiCategory.SMILEYS),
        EmojiItem("🥰", "Smiling Hearts", EmojiCategory.SMILEYS),
        EmojiItem("😍", "Heart Eyes", EmojiCategory.SMILEYS),
        EmojiItem("🤩", "Star Struck", EmojiCategory.SMILEYS),
        EmojiItem("😎", "Cool Shades", EmojiCategory.SMILEYS),
        EmojiItem("🥳", "Party Face", EmojiCategory.SMILEYS),
        EmojiItem("😏", "Smirk", EmojiCategory.SMILEYS),
        EmojiItem("🤔", "Thinking", EmojiCategory.SMILEYS),
        EmojiItem("🤫", "Shushing", EmojiCategory.SMILEYS),
        EmojiItem("🥺", "Pleading", EmojiCategory.SMILEYS),
        EmojiItem("😭", "Loudly Crying", EmojiCategory.SMILEYS),
        EmojiItem("🤯", "Mind Blown", EmojiCategory.SMILEYS),
        EmojiItem("🥹", "Holding Back Tears", EmojiCategory.SMILEYS),
        EmojiItem("🫡", "Salute", EmojiCategory.SMILEYS),

        // Hearts & Gestures
        EmojiItem("❤️", "Red Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🩵", "Light Blue Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🖤", "Black Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🤍", "White Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("💛", "Gold Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("💖", "Sparkling Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("❤️‍🔥", "Heart On Fire", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🫶", "Heart Hands", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🙏", "Folded Hands", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("👏", "Clapping", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🙌", "Raising Hands", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("👍", "Thumbs Up", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("✌️", "Peace Sign", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("🫰", "Finger Heart", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("✍️", "Writing Hand", EmojiCategory.HEARTS_GESTURES),
        EmojiItem("💪", "Flexed Bicep", EmojiCategory.HEARTS_GESTURES),

        // Cosmic & Nature
        EmojiItem("✨", "Sparkles", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌙", "Crescent Moon", EmojiCategory.NATURE_COSMIC),
        EmojiItem("⭐", "Star", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌟", "Glowing Star", EmojiCategory.NATURE_COSMIC),
        EmojiItem("💫", "Dizzy", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🔥", "Fire", EmojiCategory.NATURE_COSMIC),
        EmojiItem("⚡", "Lightning", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌈", "Rainbow", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌊", "Ocean Wave", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌸", "Sakura", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌹", "Rose", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🦋", "Butterfly", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🕊️", "Dove", EmojiCategory.NATURE_COSMIC),
        EmojiItem("🌿", "Herb", EmojiCategory.NATURE_COSMIC),
        EmojiItem("❄️", "Snowflake", EmojiCategory.NATURE_COSMIC),
        EmojiItem("☀️", "Sun", EmojiCategory.NATURE_COSMIC),

        // Studio & Tech
        EmojiItem("⌨️", "Keyboard", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🖋️", "Fountain Pen", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🎨", "Artist Palette", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🎵", "Musical Note", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🎶", "Notes", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🎧", "Headphones", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("📱", "Smartphone", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("💻", "Laptop", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("📸", "Camera Flash", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🎬", "Clapper Board", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("📖", "Open Book", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("🕯️", "Candle", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("☕", "Coffee", EmojiCategory.OBJECTS_MUSIC),
        EmojiItem("💎", "Diamond", EmojiCategory.OBJECTS_MUSIC),

        // Celebration
        EmojiItem("👑", "Crown", EmojiCategory.CELEBRATION),
        EmojiItem("🏆", "Trophy", EmojiCategory.CELEBRATION),
        EmojiItem("🚀", "Rocket", EmojiCategory.CELEBRATION),
        EmojiItem("💯", "100 Points", EmojiCategory.CELEBRATION),
        EmojiItem("🎉", "Party Popper", EmojiCategory.CELEBRATION),
        EmojiItem("🎊", "Confetti Ball", EmojiCategory.CELEBRATION),
        EmojiItem("🥇", "Gold Medal", EmojiCategory.CELEBRATION),
        EmojiItem("🎯", "Bullseye", EmojiCategory.CELEBRATION),
        EmojiItem("🥂", "Cheers", EmojiCategory.CELEBRATION),
        EmojiItem("🎁", "Gift", EmojiCategory.CELEBRATION),
        EmojiItem("🔔", "Bell", EmojiCategory.CELEBRATION),
        EmojiItem("📢", "Megaphone", EmojiCategory.CELEBRATION),

        // Combos
        EmojiItem("✨👑✨", "Royal Spark", EmojiCategory.COMBOS),
        EmojiItem("🔥💯🚀", "Launch Mode", EmojiCategory.COMBOS),
        EmojiItem("🌙✨🦋", "Night Dreamer", EmojiCategory.COMBOS),
        EmojiItem("☕📖🕯️", "Late Night Study", EmojiCategory.COMBOS),
        EmojiItem("🎧🎶⚡", "Studio Flow", EmojiCategory.COMBOS),
        EmojiItem("🌸🤍✨", "Soft Blossom", EmojiCategory.COMBOS),
        EmojiItem("🖤💎👑", "Obsidian Luxe", EmojiCategory.COMBOS),
        EmojiItem("🌍🤝✨", "Global Connect", EmojiCategory.COMBOS),
    )

    fun byCategory(category: EmojiCategory): List<EmojiItem> =
        allEmojis.filter { it.category == category }

    fun search(query: String): List<EmojiItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allEmojis
        return allEmojis.filter {
            it.glyph.contains(q) || it.label.lowercase().contains(q) || it.category.title.lowercase().contains(q)
        }
    }
}
