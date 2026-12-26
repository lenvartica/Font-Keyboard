package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class KeyboardMode(val id: String, val label: String, val badge: String) {
    NORMAL("NORMAL", "Normal", "ABC"),
    FONTS("FONTS", "Fancy Fonts", "𝒜𝒶"),
    SYMBOLS("SYMBOLS", "Symbols", "✦"),
    EMOJI("EMOJI", "Emoji", "✨"),
    TEXT_ART("TEXT_ART", "Text Art", "꧁꧂"),
    MATH("MATH", "Math & Num", "∑"),
    DECORATIVE("DECORATIVE", "Decorative", "♛"),
}

enum class KeyboardLanguage(val code: String, val displayName: String, val shortCode: String) {
    EN("en", "English (QWERTY)", "EN"),
    SW("sw", "Kiswahili (QWERTY)", "SW"),
    FR("fr", "Français (AZERTY)", "FR"),
    ES("es", "Español (QWERTY)", "ES"),
    DE("de", "Deutsch (QWERTZ)", "DE"),
    ;

    companion object {
        fun fromCode(code: String): KeyboardLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

data class KeyboardThemePreset(
    val id: String,
    val name: String,
    val category: String,
    val keyboardBgColor: Long,
    val keyboardBgGradientEnd: Long,
    val keyBgColor: Long,
    val keySpecialBgColor: Long,
    val keyPressedColor: Long,
    val keyTextColor: Long,
    val keyBorderColor: Long,
    val keyBorderWidthDp: Float,
    val keyCornerRadiusDp: Float,
    val keyAlpha: Float,
)

object KeyboardThemes {
    val presets: List<KeyboardThemePreset> = listOf(
        KeyboardThemePreset(
            id = "obsidian_studio",
            name = "Obsidian Studio",
            category = "Dark",
            keyboardBgColor = 0xFF0D0F14,
            keyboardBgGradientEnd = 0xFF131722,
            keyBgColor = 0xFF1E2430,
            keySpecialBgColor = 0xFF161B24,
            keyPressedColor = 0xFF00E5C3,
            keyTextColor = 0xFFF4F6FA,
            keyBorderColor = 0xFF2D3545,
            keyBorderWidthDp = 1f,
            keyCornerRadiusDp = 9f,
            keyAlpha = 1f,
        ),
        KeyboardThemePreset(
            id = "amoled_pure",
            name = "AMOLED Midnight",
            category = "AMOLED",
            keyboardBgColor = 0xFF000000,
            keyboardBgGradientEnd = 0xFF000000,
            keyBgColor = 0xFF12141A,
            keySpecialBgColor = 0xFF0A0C10,
            keyPressedColor = 0xFF00E5C3,
            keyTextColor = 0xFFFFFFFF,
            keyBorderColor = 0xFF232834,
            keyBorderWidthDp = 1f,
            keyCornerRadiusDp = 8f,
            keyAlpha = 1f,
        ),
        KeyboardThemePreset(
            id = "cyber_teal",
            name = "Cyber Teal Neon",
            category = "Colorful",
            keyboardBgColor = 0xFF07151A,
            keyboardBgGradientEnd = 0xFF0A2229,
            keyBgColor = 0xFF0F2A33,
            keySpecialBgColor = 0xFF0B2027,
            keyPressedColor = 0xFF00F5D4,
            keyTextColor = 0xFFE0FFF9,
            keyBorderColor = 0xFF00E5C3,
            keyBorderWidthDp = 1.2f,
            keyCornerRadiusDp = 10f,
            keyAlpha = 0.95f,
        ),
        KeyboardThemePreset(
            id = "aurora_gradient",
            name = "Aurora Borealis",
            category = "Gradient",
            keyboardBgColor = 0xFF0E1B2A,
            keyboardBgGradientEnd = 0xFF1A3A3A,
            keyBgColor = 0xFF1B2E3C,
            keySpecialBgColor = 0xFF132430,
            keyPressedColor = 0xFF38BDF8,
            keyTextColor = 0xFFF0FDF4,
            keyBorderColor = 0xFF2DD4BF,
            keyBorderWidthDp = 0.8f,
            keyCornerRadiusDp = 11f,
            keyAlpha = 0.92f,
        ),
        KeyboardThemePreset(
            id = "sunset_amber",
            name = "Amber Sunset",
            category = "Gradient",
            keyboardBgColor = 0xFF1C1018,
            keyboardBgGradientEnd = 0xFF2E1612,
            keyBgColor = 0xFF311D24,
            keySpecialBgColor = 0xFF25141A,
            keyPressedColor = 0xFFFFB84D,
            keyTextColor = 0xFFFFF3E0,
            keyBorderColor = 0xFFFF8C42,
            keyBorderWidthDp = 0.8f,
            keyCornerRadiusDp = 10f,
            keyAlpha = 0.95f,
        ),
        KeyboardThemePreset(
            id = "frost_glass",
            name = "Frost Glass",
            category = "Transparent",
            keyboardBgColor = 0xCC121722,
            keyboardBgGradientEnd = 0xCC1E2638,
            keyBgColor = 0x88323D54,
            keySpecialBgColor = 0x77232B3D,
            keyPressedColor = 0xFF00E5C3,
            keyTextColor = 0xFFFFFFFF,
            keyBorderColor = 0x66FFFFFF,
            keyBorderWidthDp = 1f,
            keyCornerRadiusDp = 12f,
            keyAlpha = 0.72f,
        ),
        KeyboardThemePreset(
            id = "editorial_ivory",
            name = "Editorial Ivory",
            category = "Light",
            keyboardBgColor = 0xFFECEFF4,
            keyboardBgGradientEnd = 0xFFE5E9F0,
            keyBgColor = 0xFFFFFFFF,
            keySpecialBgColor = 0xFFD8DEE9,
            keyPressedColor = 0xFF00A88F,
            keyTextColor = 0xFF0F172A,
            keyBorderColor = 0xFFCBD5E1,
            keyBorderWidthDp = 1f,
            keyCornerRadiusDp = 8f,
            keyAlpha = 1f,
        ),
        KeyboardThemePreset(
            id = "sakura_blossom",
            name = "Sakura Light",
            category = "Light",
            keyboardBgColor = 0xFFFFF0F5,
            keyboardBgGradientEnd = 0xFFFCE4EC,
            keyBgColor = 0xFFFFFFFF,
            keySpecialBgColor = 0xFFF8BBD0,
            keyPressedColor = 0xFFEC407A,
            keyTextColor = 0xFF3E1C2A,
            keyBorderColor = 0xFFF48FB1,
            keyBorderWidthDp = 0.8f,
            keyCornerRadiusDp = 12f,
            keyAlpha = 1f,
        ),
        KeyboardThemePreset(
            id = "minimal_slate",
            name = "Minimal Slate",
            category = "Minimal",
            keyboardBgColor = 0xFF1F242D,
            keyboardBgGradientEnd = 0xFF1F242D,
            keyBgColor = 0xFF2B313C,
            keySpecialBgColor = 0xFF242933,
            keyPressedColor = 0xFF64748B,
            keyTextColor = 0xFFE2E8F0,
            keyBorderColor = 0x00000000,
            keyBorderWidthDp = 0f,
            keyCornerRadiusDp = 6f,
            keyAlpha = 1f,
        ),
        KeyboardThemePreset(
            id = "royal_gold",
            name = "Royal Obsidian Gold",
            category = "Colorful",
            keyboardBgColor = 0xFF0E0D0A,
            keyboardBgGradientEnd = 0xFF1B170E,
            keyBgColor = 0xFF211D14,
            keySpecialBgColor = 0xFF17140D,
            keyPressedColor = 0xFFFFB84D,
            keyTextColor = 0xFFFFE599,
            keyBorderColor = 0xFFB8860B,
            keyBorderWidthDp = 1f,
            keyCornerRadiusDp = 9f,
            keyAlpha = 1f,
        ),
    )

    fun byId(id: String): KeyboardThemePreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}

data class KeyboardSettings(
    val onboardingCompleted: Boolean = false,
    val themeId: String = "obsidian_studio",
    val keyboardBgColor: Long = 0xFF0D0F14,
    val keyboardBgGradientEnd: Long = 0xFF131722,
    val keyBgColor: Long = 0xFF1E2430,
    val keySpecialBgColor: Long = 0xFF161B24,
    val keyPressedColor: Long = 0xFF00E5C3,
    val keyTextColor: Long = 0xFFF4F6FA,
    val keyBorderColor: Long = 0xFF2D3545,
    val keyBorderWidthDp: Float = 1f,
    val keyCornerRadiusDp: Float = 9f,
    val keySpacingDp: Float = 4f,
    val keyFontSizeSp: Float = 18f,
    val keyboardHeightDp: Int = 256,
    val keyAlpha: Float = 1f,
    val showNumberRow: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticStrength: Int = 2,
    val soundEnabled: Boolean = true,
    val soundPackId: String = "soft_thock",
    val soundVolume: Float = 0.42f,
    val keyPopupPreview: Boolean = true,
    val funEffectsEnabled: Boolean = true,
    val keyBounceEnabled: Boolean = true,
    val swipeSpaceCursor: Boolean = true,
    val longPressDelayMs: Int = 340,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val skipPasswordFields: Boolean = true,
    val activeFontId: String = "bold_script",
    val activeLanguageCode: String = "en",
    val enabledLanguages: Set<String> = setOf("en", "sw", "fr", "es", "de"),
    val showLanguageKey: Boolean = true,
    val activeKeyboardMode: String = KeyboardMode.NORMAL.id,
    val activeDecorPrefix: String = "✦ ",
    val activeDecorSuffix: String = " ✦",
)

class KeyboardPreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("all_fonts_keys_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    private fun readSettings(): KeyboardSettings {
        val defaultPreset = KeyboardThemes.presets.first()
        return KeyboardSettings(
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            themeId = prefs.getString("theme_id", defaultPreset.id) ?: defaultPreset.id,
            keyboardBgColor = prefs.getLong("keyboard_bg_color", defaultPreset.keyboardBgColor),
            keyboardBgGradientEnd = prefs.getLong("keyboard_bg_gradient_end", defaultPreset.keyboardBgGradientEnd),
            keyBgColor = prefs.getLong("key_bg_color", defaultPreset.keyBgColor),
            keySpecialBgColor = prefs.getLong("key_special_bg_color", defaultPreset.keySpecialBgColor),
            keyPressedColor = prefs.getLong("key_pressed_color", defaultPreset.keyPressedColor),
            keyTextColor = prefs.getLong("key_text_color", defaultPreset.keyTextColor),
            keyBorderColor = prefs.getLong("key_border_color", defaultPreset.keyBorderColor),
            keyBorderWidthDp = prefs.getFloat("key_border_width_dp", defaultPreset.keyBorderWidthDp),
            keyCornerRadiusDp = prefs.getFloat("key_corner_radius_dp", defaultPreset.keyCornerRadiusDp),
            keySpacingDp = prefs.getFloat("key_spacing_dp", 4f),
            keyFontSizeSp = prefs.getFloat("key_font_size_sp", 18f),
            keyboardHeightDp = prefs.getInt("keyboard_height_dp", 256),
            keyAlpha = prefs.getFloat("key_alpha", defaultPreset.keyAlpha),
            showNumberRow = prefs.getBoolean("show_number_row", true),
            hapticEnabled = prefs.getBoolean("haptic_enabled", true),
            hapticStrength = prefs.getInt("haptic_strength", 2),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            soundPackId = prefs.getString("sound_pack_id", "soft_thock") ?: "soft_thock",
            soundVolume = prefs.getFloat("sound_volume", 0.42f),
            keyPopupPreview = prefs.getBoolean("key_popup_preview", true),
            funEffectsEnabled = prefs.getBoolean("fun_effects_enabled", true),
            keyBounceEnabled = prefs.getBoolean("key_bounce_enabled", true),
            swipeSpaceCursor = prefs.getBoolean("swipe_space_cursor", true),
            longPressDelayMs = prefs.getInt("long_press_delay_ms", 340),
            autoCapitalize = prefs.getBoolean("auto_capitalize", true),
            doubleSpacePeriod = prefs.getBoolean("double_space_period", true),
            skipPasswordFields = prefs.getBoolean("skip_password_fields", true),
            activeFontId = prefs.getString("active_font_id", "bold_script") ?: "bold_script",
            activeLanguageCode = prefs.getString("active_language_code", "en") ?: "en",
            enabledLanguages = prefs.getStringSet("enabled_languages", setOf("en", "sw", "fr", "es", "de"))
                ?: setOf("en", "sw", "fr", "es", "de"),
            showLanguageKey = prefs.getBoolean("show_language_key", true),
            activeKeyboardMode = prefs.getString("active_keyboard_mode", KeyboardMode.NORMAL.id)
                ?: KeyboardMode.NORMAL.id,
            activeDecorPrefix = prefs.getString("active_decor_prefix", "✦ ") ?: "✦ ",
            activeDecorSuffix = prefs.getString("active_decor_suffix", " ✦") ?: " ✦",
        )
    }

    fun update(block: (KeyboardSettings) -> KeyboardSettings) {
        val next = block(_settings.value)
        prefs.edit().apply {
            putBoolean("onboarding_completed", next.onboardingCompleted)
            putString("theme_id", next.themeId)
            putLong("keyboard_bg_color", next.keyboardBgColor)
            putLong("keyboard_bg_gradient_end", next.keyboardBgGradientEnd)
            putLong("key_bg_color", next.keyBgColor)
            putLong("key_special_bg_color", next.keySpecialBgColor)
            putLong("key_pressed_color", next.keyPressedColor)
            putLong("key_text_color", next.keyTextColor)
            putLong("key_border_color", next.keyBorderColor)
            putFloat("key_border_width_dp", next.keyBorderWidthDp)
            putFloat("key_corner_radius_dp", next.keyCornerRadiusDp)
            putFloat("key_spacing_dp", next.keySpacingDp)
            putFloat("key_font_size_sp", next.keyFontSizeSp)
            putInt("keyboard_height_dp", next.keyboardHeightDp)
            putFloat("key_alpha", next.keyAlpha)
            putBoolean("show_number_row", next.showNumberRow)
            putBoolean("haptic_enabled", next.hapticEnabled)
            putInt("haptic_strength", next.hapticStrength)
            putBoolean("sound_enabled", next.soundEnabled)
            putString("sound_pack_id", next.soundPackId)
            putFloat("sound_volume", next.soundVolume)
            putBoolean("key_popup_preview", next.keyPopupPreview)
            putBoolean("fun_effects_enabled", next.funEffectsEnabled)
            putBoolean("key_bounce_enabled", next.keyBounceEnabled)
            putBoolean("swipe_space_cursor", next.swipeSpaceCursor)
            putInt("long_press_delay_ms", next.longPressDelayMs)
            putBoolean("auto_capitalize", next.autoCapitalize)
            putBoolean("double_space_period", next.doubleSpacePeriod)
            putBoolean("skip_password_fields", next.skipPasswordFields)
            putString("active_font_id", next.activeFontId)
            putString("active_language_code", next.activeLanguageCode)
            putStringSet("enabled_languages", next.enabledLanguages)
            putBoolean("show_language_key", next.showLanguageKey)
            putString("active_keyboard_mode", next.activeKeyboardMode)
            putString("active_decor_prefix", next.activeDecorPrefix)
            putString("active_decor_suffix", next.activeDecorSuffix)
        }.apply()
        _settings.value = next
    }

    fun applyThemePreset(preset: KeyboardThemePreset) {
        update {
            it.copy(
                themeId = preset.id,
                keyboardBgColor = preset.keyboardBgColor,
                keyboardBgGradientEnd = preset.keyboardBgGradientEnd,
                keyBgColor = preset.keyBgColor,
                keySpecialBgColor = preset.keySpecialBgColor,
                keyPressedColor = preset.keyPressedColor,
                keyTextColor = preset.keyTextColor,
                keyBorderColor = preset.keyBorderColor,
                keyBorderWidthDp = preset.keyBorderWidthDp,
                keyCornerRadiusDp = preset.keyCornerRadiusDp,
                keyAlpha = preset.keyAlpha,
            )
        }
    }

    fun setActiveFont(fontId: String, switchToFontMode: Boolean = false) {
        update {
            it.copy(
                activeFontId = fontId,
                activeKeyboardMode = if (switchToFontMode) KeyboardMode.FONTS.id else it.activeKeyboardMode,
            )
        }
    }

    fun setKeyboardMode(mode: KeyboardMode) {
        update { it.copy(activeKeyboardMode = mode.id) }
    }

    fun cycleLanguage(): KeyboardLanguage {
        val current = _settings.value
        val enabled = KeyboardLanguage.entries.filter { it.code in current.enabledLanguages }
            .ifEmpty { listOf(KeyboardLanguage.EN) }
        val idx = enabled.indexOfFirst { it.code == current.activeLanguageCode }
        val next = enabled[(idx + 1) % enabled.size]
        update { it.copy(activeLanguageCode = next.code) }
        return next
    }
}
