package com.example.ime

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.SavedCreation
import com.example.domain.EmojiCatalog
import com.example.domain.EmojiCategory
import com.example.domain.SymbolCategory
import com.example.domain.SymbolsCatalog
import com.example.domain.TextArtCatalog
import com.example.domain.UnicodeFontEngine
import kotlin.math.abs

class ImeKeyboardView(
    context: Context,
    private val listener: KeyboardActionListener,
) : FrameLayout(context) {

    interface KeyboardActionListener {
        fun onCharacter(text: String)
        fun onBackspace()
        fun onEnter()
        fun onSpace()
        fun onMoveCursor(deltaChars: Int)
        fun onModeSelected(mode: KeyboardMode)
        fun onFontSelected(fontId: String)
        fun onLanguageCycle()
        fun onSwitchImePicker()
        fun onOpenStudioApp()
        fun onClipboardToggle()
        fun onClipboardPaste(text: String)
        fun onClipboardPin(entry: ClipboardEntry)
        fun onClipboardDelete(entry: ClipboardEntry)
        fun onDecorWrap(prefix: String, suffix: String)
        fun onAdjustHeight(deltaDp: Int)
        fun onKeyPressFeedback(role: KeySoundRole = KeySoundRole.REGULAR)
    }

    enum class AlphaSubPage { LETTERS, SYMBOLS_1, SYMBOLS_2 }
    enum class ShiftState { OFF, SINGLE, CAPS_LOCK }

    private data class BoundLetterKey(
        val view: TextView,
        val baseLetter: String,
        var currentCommit: String,
    )

    private var settings: KeyboardSettings = KeyboardSettings()
    private var shiftState: ShiftState = ShiftState.OFF
    private var alphaSubPage: AlphaSubPage = AlphaSubPage.LETTERS
    private var selectedSymbolCategory: SymbolCategory = SymbolCategory.HEARTS
    private var selectedEmojiCategory: EmojiCategory = EmojiCategory.SMILEYS
    private var textArtTab: Int = 0
    private var clipboardOpen: Boolean = false
    private var isRestrictedMode: Boolean = false
    private var restrictedMessage: String = ""
    private var enterLabel: String = "↵"
    private var bottomSystemInsetPx: Int = 0

    private var clipboardItems: List<ClipboardEntry> = emptyList()
    private var savedCreations: List<SavedCreation> = emptyList()
    private var favoriteItems: List<FavoriteItem> = emptyList()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val touchSlopPx = ViewConfiguration.get(context).scaledTouchSlop
    private val bounceInterpolator = OvershootInterpolator(2.2f)
    private var lastShiftTapMs: Long = 0L

    // Cached references for zero-allocation in-place updates during typing!
    private var lastLayoutSignature: String = ""
    private var lastModeStripSignature: String = ""
    private var lastContextStripSignature: String = ""
    private val boundLetterKeys = mutableListOf<BoundLetterKey>()
    private var shiftKeyView: TextView? = null
    private var enterKeyView: TextView? = null
    private var spaceKeyView: TextView? = null

    private val rootColumn: LinearLayout
    private val modeStripContainer: LinearLayout
    private val contextStripContainer: LinearLayout
    private val bodyContainer: FrameLayout
    private val fxOverlay: KeyboardFxOverlay
    private val altPopupContainer: FrameLayout
    private var altPopupDismissView: View? = null

    private val tempLoc = IntArray(2)
    private val rootLoc = IntArray(2)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        clipChildren = false
        clipToPadding = false

        rootColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            clipChildren = false
            clipToPadding = false
        }

        val topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(4))
        }

        modeStripContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val modeStripScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = false
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            addView(modeStripContainer)
        }
        topBar.addView(modeStripScroll)

        // Quick utility icons on the right
        val utilRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        utilRow.addView(buildUtilChip("📋") { listener.onClipboardToggle() })
        utilRow.addView(buildUtilChip("↕") {
            val nextDelta = if (settings.keyboardHeightDp >= 300) -50 else 25
            listener.onAdjustHeight(nextDelta)
        })
        utilRow.addView(buildUtilChip("⚙") { listener.onOpenStudioApp() })
        topBar.addView(utilRow)

        rootColumn.addView(topBar)

        contextStripContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        rootColumn.addView(contextStripContainer)

        bodyContainer = FrameLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(256))
            clipChildren = false
            clipToPadding = false
        }
        rootColumn.addView(bodyContainer)

        addView(rootColumn)

        // In-view alternatives overlay container (crash-free replacement for PopupWindow!)
        altPopupContainer = FrameLayout(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            visibility = View.GONE
            isClickable = false
        }
        addView(altPopupContainer)

        // Topmost FX overlay (key preview bubble + sparkle bursts)
        fxOverlay = KeyboardFxOverlay(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }
        addView(fxOverlay)

        rebuildAll(force = true)
    }

    fun setBottomSystemInset(bottomPx: Int) {
        if (bottomSystemInsetPx != bottomPx) {
            bottomSystemInsetPx = bottomPx
            rootColumn.setPadding(0, 0, 0, bottomPx)
        }
    }

    fun cancelPendingInteractions() {
        mainHandler.removeCallbacksAndMessages(null)
        dismissAlternativesOverlay()
        fxOverlay.clearAll()
    }

    override fun onDetachedFromWindow() {
        cancelPendingInteractions()
        super.onDetachedFromWindow()
    }

    fun updateClipboardData(entries: List<ClipboardEntry>) {
        clipboardItems = entries
        if (clipboardOpen) {
            rebuildBodyOnly()
        }
    }

    fun updateVaultData(creations: List<SavedCreation>, favorites: List<FavoriteItem>) {
        savedCreations = creations
        favoriteItems = favorites
        if (!clipboardOpen && effectiveMode() == KeyboardMode.TEXT_ART && textArtTab == 1) {
            rebuildBodyOnly()
        }
    }

    fun updateState(
        newSettings: KeyboardSettings,
        restrictedMode: Boolean,
        restrictedMessage: String,
        enterActionLabel: String,
        clipboard: List<ClipboardEntry>,
        creations: List<SavedCreation>,
        favorites: List<FavoriteItem>,
        showClipboard: Boolean,
        forceRebuild: Boolean = false,
    ) {
        this.settings = newSettings
        this.isRestrictedMode = restrictedMode
        this.restrictedMessage = restrictedMessage
        this.enterLabel = enterActionLabel
        this.clipboardItems = clipboard
        this.savedCreations = creations
        this.favoriteItems = favorites
        this.clipboardOpen = showClipboard

        rebuildAll(force = forceRebuild)
    }

    fun setShiftState(state: ShiftState) {
        if (this.shiftState != state) {
            this.shiftState = state
            applyShiftStateInPlace()
        }
    }

    fun getShiftState(): ShiftState = shiftState

    private fun effectiveMode(): KeyboardMode {
        if (isRestrictedMode && settings.skipPasswordFields) return KeyboardMode.NORMAL
        return KeyboardMode.entries.firstOrNull { it.id == settings.activeKeyboardMode } ?: KeyboardMode.NORMAL
    }

    private fun rebuildAll(force: Boolean) {
        applyKeyboardBackground()
        fxOverlay.setThemeColors(
            accent = settings.keyPressedColor.toInt(),
            bg = settings.keyBgColor.toInt(),
            text = settings.keyTextColor.toInt(),
        )
        val bodyHeightPx = dp(settings.keyboardHeightDp.coerceIn(205, 345))
        if (bodyContainer.layoutParams.height != bodyHeightPx) {
            bodyContainer.layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, bodyHeightPx)
        }

        val modeSig = buildString {
            append(effectiveMode().id).append('|')
            append(clipboardOpen).append('|')
            append(isRestrictedMode).append('|')
            append(settings.themeId).append('|')
            append(settings.keyPressedColor).append('|')
            append(settings.keySpecialBgColor).append('|')
            append(settings.keyTextColor).append('|')
            append(settings.keyBorderColor)
        }
        if (force || modeSig != lastModeStripSignature) {
            lastModeStripSignature = modeSig
            rebuildModeStrip()
        }

        val ctxSig = "$modeSig|$restrictedMessage|${settings.activeFontId}|${settings.keyBgColor}"
        if (force || ctxSig != lastContextStripSignature) {
            lastContextStripSignature = ctxSig
            rebuildContextStrip()
        }

        val bodySig = buildString {
            append(effectiveMode().id).append('|')
            append(alphaSubPage.name).append('|')
            append(clipboardOpen).append('|')
            append(settings.activeLanguageCode).append('|')
            append(settings.activeFontId).append('|')
            append(settings.showNumberRow).append('|')
            append(settings.showLanguageKey).append('|')
            append(settings.themeId).append('|')
            append(settings.keyBgColor).append('|')
            append(settings.keySpecialBgColor).append('|')
            append(settings.keyPressedColor).append('|')
            append(settings.keyTextColor).append('|')
            append(settings.keyBorderColor).append('|')
            append(settings.keyBorderWidthDp).append('|')
            append(settings.keyCornerRadiusDp).append('|')
            append(settings.keySpacingDp).append('|')
            append(settings.keyFontSizeSp).append('|')
            append(settings.keyAlpha).append('|')
            append(selectedSymbolCategory.name).append('|')
            append(selectedEmojiCategory.name).append('|')
            append(textArtTab).append('|')
            append(isRestrictedMode)
        }

        if (force || bodySig != lastLayoutSignature) {
            lastLayoutSignature = bodySig
            rebuildBodyOnly()
        } else {
            // Fast in-place text updates with zero view allocation!
            enterKeyView?.text = enterLabel
            spaceKeyView?.text = computeSpaceLabel()
            applyShiftStateInPlace()
        }
    }

    private fun applyShiftStateInPlace() {
        val mode = effectiveMode()
        if (clipboardOpen || alphaSubPage != AlphaSubPage.LETTERS ||
            mode !in setOf(KeyboardMode.NORMAL, KeyboardMode.FONTS, KeyboardMode.DECORATIVE)
        ) {
            return
        }
        val useUnicode = (mode == KeyboardMode.FONTS || mode == KeyboardMode.DECORATIVE)
        val activeFontId = if (useUnicode) settings.activeFontId else "normal"
        val upper = shiftState != ShiftState.OFF

        for (bound in boundLetterKeys) {
            val ch = if (upper) bound.baseLetter.uppercase() else bound.baseLetter
            val display = if (useUnicode && ch.isNotEmpty() && ch[0].isLetter()) {
                UnicodeFontEngine.transformChar(activeFontId, ch[0])
            } else ch
            bound.currentCommit = display
            if (bound.view.text.toString() != display) {
                bound.view.text = display
            }
        }

        shiftKeyView?.let { sv ->
            sv.text = when (shiftState) {
                ShiftState.OFF -> "⇧"
                ShiftState.SINGLE -> "⬆"
                ShiftState.CAPS_LOCK -> "⇪"
            }
            val highlighted = shiftState != ShiftState.OFF
            sv.setTextColor(if (highlighted) contrastingOnColor(settings.keyPressedColor.toInt()) else settings.keyTextColor.toInt())
            sv.background = if (highlighted) {
                createKeyStateDrawable(isSpecial = true, overrideColor = settings.keyPressedColor.toInt())
            } else {
                createKeyStateDrawable(isSpecial = true)
            }
        }
    }

    private fun computeSpaceLabel(): String {
        val language = KeyboardLanguage.fromCode(settings.activeLanguageCode)
        val mode = effectiveMode()
        val useUnicode = (mode == KeyboardMode.FONTS || mode == KeyboardMode.DECORATIVE)
        return when {
            isRestrictedMode && settings.skipPasswordFields -> "⇄ swipe cursor · ${language.shortCode}"
            useUnicode -> "${UnicodeFontEngine.findById(settings.activeFontId).name} · ${language.shortCode}"
            else -> "ALL FONTS · ${language.shortCode}"
        }
    }

    private fun applyKeyboardBackground() {
        val bgStart = settings.keyboardBgColor.toInt()
        val bgEnd = settings.keyboardBgGradientEnd.toInt()
        rootColumn.background = if (bgStart != bgEnd) {
            GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(bgStart, bgEnd))
        } else {
            GradientDrawable().apply { setColor(bgStart) }
        }
    }

    private fun rebuildModeStrip() {
        modeStripContainer.removeAllViews()
        val current = effectiveMode()
        val accentFg = contrastingOnColor(settings.keyPressedColor.toInt())
        KeyboardMode.entries.forEach { mode ->
            val selected = !clipboardOpen && current == mode
            val disabledForRestricted = isRestrictedMode && settings.skipPasswordFields && mode != KeyboardMode.NORMAL
            val pill = TextView(context).apply {
                text = "${mode.badge} ${mode.label}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setPadding(dp(10), dp(6), dp(10), dp(6))
                val fg = when {
                    selected -> accentFg
                    disabledForRestricted -> adjustAlpha(settings.keyTextColor.toInt(), 0.35f)
                    else -> settings.keyTextColor.toInt()
                }
                setTextColor(fg)
                background = GradientDrawable().apply {
                    cornerRadius = dpF(14f)
                    if (selected) {
                        setColor(settings.keyPressedColor.toInt())
                    } else {
                        setColor(adjustAlpha(settings.keySpecialBgColor.toInt(), 0.9f))
                        setStroke(dp(1), adjustAlpha(settings.keyBorderColor.toInt(), 0.55f))
                    }
                }
                layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(5)
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                    animateBounce(this)
                    if (!disabledForRestricted) {
                        alphaSubPage = AlphaSubPage.LETTERS
                        listener.onModeSelected(mode)
                    }
                }
            }
            modeStripContainer.addView(pill)
        }
    }

    private fun rebuildContextStrip() {
        contextStripContainer.removeAllViews()
        if (isRestrictedMode && settings.skipPasswordFields) {
            val privacyBanner = TextView(context).apply {
                text = restrictedMessage.ifBlank { "🔒 Safe standard keyboard active" }
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTextColor(adjustAlpha(settings.keyTextColor.toInt(), 0.8f))
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(2), dp(8), dp(4))
            }
            contextStripContainer.addView(privacyBanner)
            return
        }

        if (clipboardOpen) return

        val accentFg = contrastingOnColor(settings.keyPressedColor.toInt())

        when (effectiveMode()) {
            KeyboardMode.FONTS -> {
                val scroll = HorizontalScrollView(context).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(dp(6), dp(2), dp(6), dp(4))
                }
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                UnicodeFontEngine.allFonts.filter { it.id != "normal" }.forEach { font ->
                    val selected = font.id == settings.activeFontId
                    val chip = TextView(context).apply {
                        text = "${font.transform("Abc")} · ${font.name}"
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                        setPadding(dp(10), dp(5), dp(10), dp(5))
                        setTextColor(if (selected) accentFg else settings.keyTextColor.toInt())
                        background = GradientDrawable().apply {
                            cornerRadius = dpF(10f)
                            setColor(
                                if (selected) settings.keyPressedColor.toInt()
                                else adjustAlpha(settings.keyBgColor.toInt(), 0.95f)
                            )
                            if (!selected && settings.keyBorderWidthDp > 0f) {
                                setStroke(dp(1), settings.keyBorderColor.toInt())
                            }
                        }
                        layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            marginEnd = dp(6)
                        }
                        setOnClickListener {
                            listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                            animateBounce(this)
                            listener.onFontSelected(font.id)
                        }
                    }
                    row.addView(chip)
                }
                scroll.addView(row)
                contextStripContainer.addView(scroll)
            }

            KeyboardMode.DECORATIVE -> {
                val scroll = HorizontalScrollView(context).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(dp(6), dp(2), dp(6), dp(4))
                }
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                TextArtCatalog.quickDecorators.forEach { (prefix, suffix) ->
                    val chip = TextView(context).apply {
                        text = "${prefix}Text$suffix"
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                        setPadding(dp(10), dp(5), dp(10), dp(5))
                        setTextColor(settings.keyTextColor.toInt())
                        background = GradientDrawable().apply {
                            cornerRadius = dpF(10f)
                            setColor(adjustAlpha(settings.keyBgColor.toInt(), 0.95f))
                            setStroke(dp(1), settings.keyBorderColor.toInt())
                        }
                        layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            marginEnd = dp(6)
                        }
                        setOnClickListener {
                            listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                            animateBounce(this)
                            emitSparklesAt(this, big = true)
                            listener.onDecorWrap(prefix, suffix)
                        }
                    }
                    row.addView(chip)
                }
                scroll.addView(row)
                contextStripContainer.addView(scroll)
            }

            KeyboardMode.NORMAL -> {
                // Fun quick-insert strip with kaomoji, sparkles, and favorite vibes!
                val scroll = HorizontalScrollView(context).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(dp(6), dp(1), dp(6), dp(4))
                }
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                val funItems = listOf(
                    "✨", "😂", "🔥", "♥", "👑", "🙌", "✦", "💯", "🥳",
                    "✿", "(◕‿◕)", "¯\\_(ツ)_/¯", "『』", "【】", "★"
                )
                funItems.forEach { glyph ->
                    val chip = TextView(context).apply {
                        text = glyph
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, if (glyph.length > 3) 11.5f else 14f)
                        setPadding(dp(10), dp(5), dp(10), dp(5))
                        setTextColor(settings.keyTextColor.toInt())
                        background = GradientDrawable().apply {
                            cornerRadius = dpF(10f)
                            setColor(adjustAlpha(settings.keySpecialBgColor.toInt(), 0.85f))
                        }
                        layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            marginEnd = dp(5)
                        }
                        setOnClickListener {
                            listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                            animateBounce(this)
                            emitSparklesAt(this, big = false)
                            listener.onCharacter(glyph)
                        }
                    }
                    row.addView(chip)
                }
                scroll.addView(row)
                contextStripContainer.addView(scroll)
            }

            else -> Unit
        }
    }

    private fun rebuildBodyOnly() {
        mainHandler.removeCallbacksAndMessages(null)
        dismissAlternativesOverlay()
        fxOverlay.hideKeyPreview()
        boundLetterKeys.clear()
        shiftKeyView = null
        enterKeyView = null
        spaceKeyView = null
        bodyContainer.removeAllViews()

        if (clipboardOpen) {
            bodyContainer.addView(buildClipboardPanel())
            return
        }

        when (effectiveMode()) {
            KeyboardMode.NORMAL, KeyboardMode.FONTS, KeyboardMode.DECORATIVE -> {
                bodyContainer.addView(buildQwertyKeyboard(effectiveMode()))
            }
            KeyboardMode.SYMBOLS -> bodyContainer.addView(buildSymbolsPanel())
            KeyboardMode.EMOJI -> bodyContainer.addView(buildEmojiPanel())
            KeyboardMode.TEXT_ART -> bodyContainer.addView(buildTextArtPanel())
            KeyboardMode.MATH -> bodyContainer.addView(buildMathPanel())
        }
    }

    private fun buildQwertyKeyboard(mode: KeyboardMode): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            setPadding(dp(3), dp(2), dp(3), dp(4))
            clipChildren = false
            clipToPadding = false
        }

        val useUnicodeStyle = (mode == KeyboardMode.FONTS || mode == KeyboardMode.DECORATIVE)
        val activeFontId = if (useUnicodeStyle) settings.activeFontId else "normal"
        val language = KeyboardLanguage.fromCode(settings.activeLanguageCode)

        if (alphaSubPage == AlphaSubPage.LETTERS) {
            if (settings.showNumberRow) {
                root.addView(
                    buildSimpleCharRow(
                        keys = KeyboardLayoutDefinitions.numberRow,
                        fontId = activeFontId,
                        transformDigits = useUnicodeStyle,
                        trackAsLetters = false,
                    )
                )
            }
            val rows = KeyboardLayoutDefinitions.letterRows(language)
            root.addView(buildSimpleCharRow(rows[0], activeFontId, transformDigits = false, trackAsLetters = true))

            val row2 = buildSimpleCharRow(rows[1], activeFontId, transformDigits = false, trackAsLetters = true)
            if (rows[1].size == 9) {
                row2.setPadding(dp(14), 0, dp(14), 0)
            }
            root.addView(row2)

            val row3Layout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
                gravity = Gravity.CENTER_VERTICAL
            }
            val shiftLabel = when (shiftState) {
                ShiftState.OFF -> "⇧"
                ShiftState.SINGLE -> "⬆"
                ShiftState.CAPS_LOCK -> "⇪"
            }
            val shiftKey = buildSpecialKey(
                label = shiftLabel,
                weight = 1.45f,
                highlighted = shiftState != ShiftState.OFF,
                soundRole = KeySoundRole.MODIFIER,
            ) {
                val now = System.currentTimeMillis()
                val next = when {
                    shiftState == ShiftState.CAPS_LOCK -> ShiftState.OFF
                    shiftState == ShiftState.SINGLE && (now - lastShiftTapMs) < 350L -> ShiftState.CAPS_LOCK
                    shiftState == ShiftState.SINGLE -> ShiftState.OFF
                    else -> ShiftState.SINGLE
                }
                lastShiftTapMs = now
                shiftState = next
                // Instant zero-allocation update!
                applyShiftStateInPlace()
            }
            shiftKeyView = shiftKey
            row3Layout.addView(shiftKey)

            rows[2].forEach { raw ->
                val c = if (shiftState != ShiftState.OFF) raw.uppercase() else raw
                val display = if (useUnicodeStyle && c[0].isLetter()) {
                    UnicodeFontEngine.transformChar(activeFontId, c[0])
                } else c
                val keyView = buildCharKey(
                    displayLabel = display,
                    rawKey = raw,
                    initialCommitText = display,
                    weight = 1f,
                    trackLetter = raw.length == 1 && raw[0].isLetter(),
                )
                row3Layout.addView(keyView)
            }

            row3Layout.addView(buildBackspaceKey(weight = 1.45f))
            root.addView(row3Layout)
        } else {
            val pages = if (alphaSubPage == AlphaSubPage.SYMBOLS_1) KeyboardLayoutDefinitions.symbolsPage1
            else KeyboardLayoutDefinitions.symbolsPage2

            root.addView(buildSimpleCharRow(pages[0], "normal", transformDigits = false, trackAsLetters = false))
            root.addView(buildSimpleCharRow(pages[1], "normal", transformDigits = false, trackAsLetters = false))

            val row3Layout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
                gravity = Gravity.CENTER_VERTICAL
            }
            val togglePageLabel = if (alphaSubPage == AlphaSubPage.SYMBOLS_1) "=\\<" else "?123"
            row3Layout.addView(buildSpecialKey(togglePageLabel, weight = 1.45f, soundRole = KeySoundRole.MODIFIER) {
                alphaSubPage = if (alphaSubPage == AlphaSubPage.SYMBOLS_1) AlphaSubPage.SYMBOLS_2 else AlphaSubPage.SYMBOLS_1
                rebuildAll(force = false)
            })
            pages[2].forEach { ch ->
                row3Layout.addView(buildCharKey(ch, ch, ch, 1f, trackLetter = false))
            }
            row3Layout.addView(buildBackspaceKey(weight = 1.45f))
            root.addView(row3Layout)
        }

        // Bottom control row
        val bottomRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1.06f)
            gravity = Gravity.CENTER_VERTICAL
        }

        val symToggleLabel = if (alphaSubPage == AlphaSubPage.LETTERS) "?123" else "ABC"
        bottomRow.addView(buildSpecialKey(symToggleLabel, weight = 1.4f, soundRole = KeySoundRole.MODIFIER) {
            alphaSubPage = if (alphaSubPage == AlphaSubPage.LETTERS) AlphaSubPage.SYMBOLS_1 else AlphaSubPage.LETTERS
            rebuildAll(force = false)
        })

        bottomRow.addView(buildCharKey(",", ",", ",", weight = 0.85f, trackLetter = false))

        if (settings.showLanguageKey) {
            bottomRow.addView(
                buildSpecialKey(
                    label = "🌐",
                    weight = 0.95f,
                    soundRole = KeySoundRole.MODIFIER,
                    onLongClick = { listener.onSwitchImePicker() },
                ) {
                    listener.onLanguageCycle()
                }
            )
        }

        val spaceKey = buildSpaceKey(weight = if (settings.showLanguageKey) 3.7f else 4.65f)
        spaceKeyView = spaceKey
        bottomRow.addView(spaceKey)

        bottomRow.addView(buildCharKey(".", ".", ".", weight = 0.85f, trackLetter = false))

        val enterKey = buildSpecialKey(
            label = enterLabel,
            weight = 1.55f,
            highlighted = true,
            soundRole = KeySoundRole.ENTER,
            celebrateOnPress = true,
        ) {
            listener.onEnter()
        }
        enterKeyView = enterKey
        bottomRow.addView(enterKey)

        root.addView(bottomRow)
        return root
    }

    private fun buildSimpleCharRow(
        keys: List<String>,
        fontId: String,
        transformDigits: Boolean,
        trackAsLetters: Boolean,
    ): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
            gravity = Gravity.CENTER_VERTICAL
        }
        keys.forEach { raw ->
            val isLetter = raw.length == 1 && raw[0].isLetter()
            val c = if (shiftState != ShiftState.OFF && isLetter) raw.uppercase() else raw
            val shouldTransform = fontId != "normal" && (isLetter || (transformDigits && raw[0].isDigit()))
            val display = if (shouldTransform) UnicodeFontEngine.transformChar(fontId, c[0]) else c
            row.addView(
                buildCharKey(
                    displayLabel = display,
                    rawKey = raw,
                    initialCommitText = display,
                    weight = 1f,
                    trackLetter = trackAsLetters && isLetter,
                )
            )
        }
        return row
    }

    private fun buildSpaceKey(weight: Float): TextView {
        val marginPx = dp(settings.keySpacingDp / 2f).coerceAtLeast(1)
        val view = TextView(context).apply {
            text = computeSpaceLabel()
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(settings.keyTextColor.toInt())
            background = createKeyStateDrawable(isSpecial = false)
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
        }

        var downX = 0f
        var lastMoveX = 0f
        var isSwipingCursor = false
        val stepPx = dpF(16f)

        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    v.isPressed = true
                    downX = event.x
                    lastMoveX = event.x
                    isSwipingCursor = false
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(0.95f).scaleY(0.92f).setDuration(45).start()
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (settings.swipeSpaceCursor) {
                        val totalDx = event.x - downX
                        if (!isSwipingCursor && abs(totalDx) > touchSlopPx * 1.4f) {
                            isSwipingCursor = true
                        }
                        if (isSwipingCursor) {
                            val dx = event.x - lastMoveX
                            if (abs(dx) >= stepPx) {
                                val steps = (dx / stepPx).toInt()
                                if (steps != 0) {
                                    listener.onMoveCursor(steps)
                                    lastMoveX += steps * stepPx
                                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                                }
                            }
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(110).setInterpolator(bounceInterpolator).start()
                    }
                    if (!isSwipingCursor) {
                        listener.onKeyPressFeedback(KeySoundRole.SPACE)
                        listener.onSpace()
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                    }
                    true
                }
                else -> false
            }
        }
        return view
    }

    private fun buildSymbolsPanel(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }
        val accentFg = contrastingOnColor(settings.keyPressedColor.toInt())

        val catScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(dp(6), dp(2), dp(6), dp(4))
        }
        val catRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        SymbolCategory.entries.forEach { cat ->
            val selected = cat == selectedSymbolCategory
            val chip = TextView(context).apply {
                text = "${cat.iconGlyph} ${cat.title}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                setPadding(dp(10), dp(5), dp(10), dp(5))
                setTextColor(if (selected) accentFg else settings.keyTextColor.toInt())
                background = GradientDrawable().apply {
                    cornerRadius = dpF(10f)
                    setColor(if (selected) settings.keyPressedColor.toInt() else settings.keySpecialBgColor.toInt())
                }
                layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(5)
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                    selectedSymbolCategory = cat
                    rebuildAll(force = false)
                }
            }
            catRow.addView(chip)
        }
        catScroll.addView(catRow)
        root.addView(catScroll)

        val items = SymbolsCatalog.byCategory(selectedSymbolCategory)
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val grid = GridLayout(context).apply {
            columnCount = if (selectedSymbolCategory == SymbolCategory.EMOJI_COMBOS) 3 else 6
            setPadding(dp(6), dp(2), dp(6), dp(6))
        }
        items.forEach { sym ->
            val btn = TextView(context).apply {
                text = sym.glyph
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (selectedSymbolCategory == SymbolCategory.EMOJI_COMBOS) 16f else 19f)
                setTextColor(settings.keyTextColor.toInt())
                setPadding(dp(4), dp(10), dp(4), dp(10))
                background = createKeyStateDrawable(isSpecial = false)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                    animateBounce(this)
                    emitSparklesAt(this, big = false)
                    listener.onCharacter(sym.glyph)
                }
            }
            grid.addView(btn)
        }
        scroll.addView(grid)
        root.addView(scroll)

        root.addView(buildUtilityBottomFooter())
        return root
    }

    private fun buildEmojiPanel(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }
        val accentFg = contrastingOnColor(settings.keyPressedColor.toInt())

        val catScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(dp(6), dp(2), dp(6), dp(4))
        }
        val catRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        EmojiCategory.entries.forEach { cat ->
            val selected = cat == selectedEmojiCategory
            val chip = TextView(context).apply {
                text = "${cat.icon} ${cat.title}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                setPadding(dp(10), dp(5), dp(10), dp(5))
                setTextColor(if (selected) accentFg else settings.keyTextColor.toInt())
                background = GradientDrawable().apply {
                    cornerRadius = dpF(10f)
                    setColor(if (selected) settings.keyPressedColor.toInt() else settings.keySpecialBgColor.toInt())
                }
                layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(5)
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                    selectedEmojiCategory = cat
                    rebuildAll(force = false)
                }
            }
            catRow.addView(chip)
        }
        catScroll.addView(catRow)
        root.addView(catScroll)

        val emojis = EmojiCatalog.byCategory(selectedEmojiCategory)
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val grid = GridLayout(context).apply {
            columnCount = if (selectedEmojiCategory == EmojiCategory.COMBOS) 3 else 7
            setPadding(dp(6), dp(2), dp(6), dp(6))
        }
        emojis.forEach { item ->
            val btn = TextView(context).apply {
                text = item.glyph
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (selectedEmojiCategory == EmojiCategory.COMBOS) 18f else 23f)
                setPadding(dp(4), dp(8), dp(4), dp(8))
                background = createKeyStateDrawable(isSpecial = false)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                    animateBounce(this)
                    emitSparklesAt(this, big = true)
                    listener.onCharacter(item.glyph)
                }
            }
            grid.addView(btn)
        }
        scroll.addView(grid)
        root.addView(scroll)

        root.addView(buildUtilityBottomFooter())
        return root
    }

    private fun buildTextArtPanel(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }
        val accentFg = contrastingOnColor(settings.keyPressedColor.toInt())

        val tabs = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(6), dp(2), dp(6), dp(4))
        }
        listOf("✦ Art & Dividers", "★ Saved & Favorites").forEachIndexed { idx, label ->
            val selected = textArtTab == idx
            val chip = TextView(context).apply {
                text = label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setPadding(dp(12), dp(6), dp(12), dp(6))
                setTextColor(if (selected) accentFg else settings.keyTextColor.toInt())
                background = GradientDrawable().apply {
                    cornerRadius = dpF(10f)
                    setColor(if (selected) settings.keyPressedColor.toInt() else settings.keySpecialBgColor.toInt())
                }
                layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(6)
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                    textArtTab = idx
                    rebuildAll(force = false)
                }
            }
            tabs.addView(chip)
        }
        root.addView(tabs)

        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val listCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(2), dp(8), dp(8))
        }

        if (textArtTab == 0) {
            TextArtCatalog.quickArtSnippets.forEach { snippet ->
                listCol.addView(buildInsertCard(title = "Text Art", content = snippet))
            }
            TextArtCatalog.templates.take(10).forEach { tpl ->
                listCol.addView(buildInsertCard(title = tpl.title, content = tpl.preview))
            }
        } else {
            if (savedCreations.isEmpty() && favoriteItems.isEmpty()) {
                listCol.addView(TextView(context).apply {
                    text = "No saved creations or favorites yet.\nCreate and save art in the ALL FONTS KEYS studio!"
                    gravity = Gravity.CENTER
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    setTextColor(adjustAlpha(settings.keyTextColor.toInt(), 0.7f))
                    setPadding(dp(16), dp(32), dp(16), dp(32))
                })
            } else {
                savedCreations.forEach { creation ->
                    listCol.addView(buildInsertCard(title = creation.title, content = creation.content))
                }
                favoriteItems.filter { it.itemType != "FONT" }.forEach { fav ->
                    listCol.addView(buildInsertCard(title = fav.title, content = fav.value))
                }
            }
        }

        scroll.addView(listCol)
        root.addView(scroll)
        root.addView(buildUtilityBottomFooter())
        return root
    }

    private fun buildMathPanel(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            setPadding(dp(4), dp(2), dp(4), dp(4))
        }
        KeyboardLayoutDefinitions.mathRows.forEach { row ->
            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
                gravity = Gravity.CENTER_VERTICAL
            }
            row.forEach { key ->
                rowLayout.addView(buildCharKey(key, key, key, 1f, trackLetter = false))
            }
            root.addView(rowLayout)
        }
        root.addView(buildUtilityBottomFooter())
        return root
    }

    private fun buildClipboardPanel(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(4), dp(10), dp(4))
        }
        header.addView(TextView(context).apply {
            text = "📋 Local Clipboard & Saved Clips"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(settings.keyTextColor.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        header.addView(TextView(context).apply {
            text = "Close ✕"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(settings.keyPressedColor.toInt())
            setPadding(dp(10), dp(4), dp(6), dp(4))
            setOnClickListener {
                listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                listener.onClipboardToggle()
            }
        })
        root.addView(header)

        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(2), dp(8), dp(6))
        }

        if (clipboardItems.isEmpty()) {
            col.addView(TextView(context).apply {
                text = "Your local clipboard history is empty.\nCopy fonts, symbols, or text to paste here anytime."
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTextColor(adjustAlpha(settings.keyTextColor.toInt(), 0.7f))
                setPadding(dp(16), dp(36), dp(16), dp(36))
            })
        } else {
            clipboardItems.forEach { entry ->
                val card = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(10), dp(8), dp(8), dp(8))
                    background = createKeyStateDrawable(isSpecial = false)
                    layoutParams = MarginLayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                        bottomMargin = dp(6)
                    }
                    setOnClickListener {
                        listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                        listener.onClipboardPaste(entry.content)
                    }
                }

                val textCol = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                }
                if (entry.label.isNotBlank() || entry.isPinned) {
                    textCol.addView(TextView(context).apply {
                        text = (if (entry.isPinned) "📌 " else "") + entry.label.ifBlank { entry.itemType }
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                        setTextColor(settings.keyPressedColor.toInt())
                    })
                }
                textCol.addView(TextView(context).apply {
                    text = entry.content
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                    setTextColor(settings.keyTextColor.toInt())
                })
                card.addView(textCol)

                card.addView(TextView(context).apply {
                    text = if (entry.isPinned) "★" else "☆"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    setTextColor(settings.keyTextColor.toInt())
                    setPadding(dp(8), dp(6), dp(8), dp(6))
                    setOnClickListener {
                        listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                        listener.onClipboardPin(entry)
                    }
                })
                card.addView(TextView(context).apply {
                    text = "🗑"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                    setOnClickListener {
                        listener.onKeyPressFeedback(KeySoundRole.BACKSPACE)
                        listener.onClipboardDelete(entry)
                    }
                })
                col.addView(card)
            }
        }
        scroll.addView(col)
        root.addView(scroll)
        return root
    }

    private fun buildInsertCard(title: String, content: String): View {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = createKeyStateDrawable(isSpecial = false)
            layoutParams = MarginLayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(6)
            }
            setOnClickListener {
                listener.onKeyPressFeedback(KeySoundRole.ENTER)
                animateBounce(this)
                emitSparklesAt(this, big = true)
                listener.onCharacter(content)
            }
        }
        card.addView(TextView(context).apply {
            text = title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setTextColor(settings.keyPressedColor.toInt())
        })
        card.addView(TextView(context).apply {
            text = content
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTextColor(settings.keyTextColor.toInt())
            maxLines = 4
        })
        return card
    }

    private fun buildUtilityBottomFooter(): View {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(48))
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(4))
        }
        row.addView(buildSpecialKey("ABC", weight = 1.4f, soundRole = KeySoundRole.MODIFIER) {
            listener.onModeSelected(KeyboardMode.NORMAL)
        })
        row.addView(buildSpaceKey(weight = 3.2f))
        row.addView(buildBackspaceKey(weight = 1.3f))
        row.addView(
            buildSpecialKey(
                label = enterLabel,
                weight = 1.4f,
                highlighted = true,
                soundRole = KeySoundRole.ENTER,
                celebrateOnPress = true,
            ) {
                listener.onEnter()
            }
        )
        return row
    }

    private fun buildUtilChip(label: String, onClick: () -> Unit): View =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(settings.keyTextColor.toInt())
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dpF(10f)
                setColor(adjustAlpha(settings.keySpecialBgColor.toInt(), 0.9f))
            }
            layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(4)
            }
            setOnClickListener {
                listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                animateBounce(this)
                onClick()
            }
        }

    private fun buildCharKey(
        displayLabel: String,
        rawKey: String,
        initialCommitText: String,
        weight: Float,
        trackLetter: Boolean,
    ): TextView {
        val marginPx = dp(settings.keySpacingDp / 2f).coerceAtLeast(1)
        val alternatives = KeyboardLayoutDefinitions.longPressAlternatives[rawKey.lowercase()]
        val keyView = TextView(context).apply {
            text = displayLabel
            gravity = Gravity.CENTER
            maxLines = 1
            includeFontPadding = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, settings.keyFontSizeSp)
            setTextColor(settings.keyTextColor.toInt())
            background = createKeyStateDrawable(isSpecial = false)
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
        }

        val bound = if (trackLetter) {
            BoundLetterKey(keyView, rawKey.lowercase(), initialCommitText).also { boundLetterKeys.add(it) }
        } else null

        var longPressed = false
        val longPressRunnable = Runnable {
            if (!alternatives.isNullOrEmpty() && keyView.isAttachedToWindow) {
                longPressed = true
                fxOverlay.hideKeyPreview()
                listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                showAlternativesOverlay(keyView, alternatives)
            }
        }

        keyView.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    longPressed = false
                    v.isPressed = true
                    listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(0.91f).scaleY(0.91f).setDuration(40).start()
                    }
                    if (settings.keyPopupPreview) {
                        val (cx, topY) = viewCoordsInRoot(v)
                        fxOverlay.showKeyPreview(keyView.text.toString(), cx, topY)
                    }
                    if (!alternatives.isNullOrEmpty()) {
                        mainHandler.postDelayed(longPressRunnable, settings.longPressDelayMs.toLong())
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    mainHandler.removeCallbacks(longPressRunnable)
                    fxOverlay.hideKeyPreview()
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(110).setInterpolator(bounceInterpolator).start()
                    }
                    if (!longPressed) {
                        val textToCommit = bound?.currentCommit ?: initialCommitText
                        emitSparklesAt(v, big = false)
                        listener.onCharacter(textToCommit)
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    mainHandler.removeCallbacks(longPressRunnable)
                    fxOverlay.hideKeyPreview()
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                    }
                    // On rapid 2-thumb typing, commit the key if it wasn't long-pressed so letters aren't dropped
                    if (!longPressed && event.eventTime - event.downTime < 220L) {
                        val textToCommit = bound?.currentCommit ?: initialCommitText
                        listener.onCharacter(textToCommit)
                    }
                    true
                }
                else -> false
            }
        }
        return keyView
    }

    private fun buildSpecialKey(
        label: String,
        weight: Float,
        highlighted: Boolean = false,
        soundRole: KeySoundRole = KeySoundRole.MODIFIER,
        textSizeSp: Float = 15f,
        celebrateOnPress: Boolean = false,
        onLongClick: (() -> Unit)? = null,
        onClick: () -> Unit,
    ): TextView {
        val marginPx = dp(settings.keySpacingDp / 2f).coerceAtLeast(1)
        val fgColor = if (highlighted) contrastingOnColor(settings.keyPressedColor.toInt()) else settings.keyTextColor.toInt()
        return TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            setTypeface(typeface, if (highlighted) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(fgColor)
            background = if (highlighted) {
                createKeyStateDrawable(isSpecial = true, overrideColor = settings.keyPressedColor.toInt())
            } else {
                createKeyStateDrawable(isSpecial = true)
            }
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
            setOnClickListener {
                listener.onKeyPressFeedback(soundRole)
                animateBounce(this)
                if (celebrateOnPress) emitSparklesAt(this, big = true)
                onClick()
            }
            if (onLongClick != null) {
                setOnLongClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.MODIFIER)
                    onLongClick()
                    true
                }
            }
        }
    }

    private fun buildBackspaceKey(weight: Float): View {
        val marginPx = dp(settings.keySpacingDp / 2f).coerceAtLeast(1)
        val view = TextView(context).apply {
            text = "⌫"
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setTextColor(settings.keyTextColor.toInt())
            background = createKeyStateDrawable(isSpecial = true)
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
        }

        val repeatRunnable = object : Runnable {
            override fun run() {
                if (!view.isAttachedToWindow) return
                listener.onKeyPressFeedback(KeySoundRole.BACKSPACE)
                listener.onBackspace()
                mainHandler.postDelayed(this, 52L)
            }
        }

        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    v.isPressed = true
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(40).start()
                    }
                    listener.onKeyPressFeedback(KeySoundRole.BACKSPACE)
                    listener.onBackspace()
                    mainHandler.postDelayed(repeatRunnable, 320L)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    mainHandler.removeCallbacks(repeatRunnable)
                    if (settings.keyBounceEnabled) {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).setInterpolator(bounceInterpolator).start()
                    }
                    true
                }
                else -> false
            }
        }
        return view
    }

    /**
     * Crash-free in-keyboard overlay replacing PopupWindow so WindowManager$BadTokenException
     * can NEVER happen on any Android device or app transition.
     */
    private fun showAlternativesOverlay(anchor: View, alternatives: List<String>) {
        dismissAlternativesOverlay()
        altPopupContainer.visibility = View.VISIBLE

        val scrim = View(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            setBackgroundColor(Color.argb(60, 0, 0, 0))
            setOnClickListener { dismissAlternativesOverlay() }
        }
        altPopupDismissView = scrim
        altPopupContainer.addView(scrim)

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dpF(14f)
                setColor(settings.keyboardBgColor.toInt())
                setStroke(dp(1.4f), settings.keyPressedColor.toInt())
            }
            elevation = dpF(10f)
        }

        val hScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }

        alternatives.forEach { alt ->
            val item = TextView(context).apply {
                text = alt
                gravity = Gravity.CENTER
                minWidth = dp(40)
                minHeight = dp(42)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
                setTextColor(settings.keyTextColor.toInt())
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = createKeyStateDrawable(isSpecial = false)
                layoutParams = MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = dp(4)
                }
                setOnClickListener {
                    listener.onKeyPressFeedback(KeySoundRole.REGULAR)
                    emitSparklesAt(this, big = false)
                    listener.onCharacter(alt)
                    dismissAlternativesOverlay()
                }
            }
            row.addView(item)
        }

        val (_, anchorTopY) = viewCoordsInRoot(anchor)
        val topMargin = (anchorTopY - dp(62f)).toInt().coerceAtLeast(dp(6))
        val lp = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setMargins(dp(10), topMargin, dp(10), 0)
        }
        altPopupContainer.addView(hScroll, lp)
    }

    private fun dismissAlternativesOverlay() {
        altPopupContainer.removeAllViews()
        altPopupContainer.visibility = View.GONE
        altPopupDismissView = null
    }

    private fun animateBounce(view: View) {
        if (!settings.keyBounceEnabled) return
        view.animate().cancel()
        view.scaleX = 0.92f
        view.scaleY = 0.92f
        view.animate().scaleX(1f).scaleY(1f).setDuration(140).setInterpolator(bounceInterpolator).start()
    }

    private fun emitSparklesAt(target: View, big: Boolean) {
        if (!settings.funEffectsEnabled || !target.isAttachedToWindow) return
        val (cx, topY) = viewCoordsInRoot(target)
        val cy = topY + target.height * 0.45f
        fxOverlay.emitBurst(cx, cy, count = if (big) 11 else 5, bigCelebration = big)
    }

    private fun viewCoordsInRoot(v: View): Pair<Float, Float> {
        v.getLocationOnScreen(tempLoc)
        getLocationOnScreen(rootLoc)
        val cx = (tempLoc[0] - rootLoc[0]) + v.width / 2f
        val topY = (tempLoc[1] - rootLoc[1]).toFloat()
        return cx to topY
    }

    /**
     * Tactile 3D-style keycap drawable with subtle bottom lip shadow for a polished mechanical feel.
     */
    private fun createKeyStateDrawable(isSpecial: Boolean, overrideColor: Int? = null): StateListDrawable {
        val baseColor = overrideColor ?: if (isSpecial) settings.keySpecialBgColor.toInt() else settings.keyBgColor.toInt()
        val normalColor = adjustAlpha(baseColor, settings.keyAlpha)
        val pressedColor = settings.keyPressedColor.toInt()
        val radius = dpF(settings.keyCornerRadiusDp)
        val strokePx = if (settings.keyBorderWidthDp > 0f) dp(settings.keyBorderWidthDp).coerceAtLeast(1) else 0
        val lipColor = darkenColor(normalColor, 0.72f)
        val lipPx = dp(2f)

        val lipDrawable = GradientDrawable().apply {
            cornerRadius = radius
            setColor(lipColor)
        }
        val topDrawable = GradientDrawable().apply {
            cornerRadius = radius
            setColor(normalColor)
            if (strokePx > 0) setStroke(strokePx, settings.keyBorderColor.toInt())
        }
        val normalLayer: Drawable = LayerDrawable(arrayOf(lipDrawable, topDrawable)).apply {
            setLayerInset(1, 0, 0, 0, lipPx)
        }

        val pressedDrawable = GradientDrawable().apply {
            cornerRadius = radius
            setColor(pressedColor)
            if (strokePx > 0) setStroke(strokePx, settings.keyBorderColor.toInt())
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedDrawable)
            addState(intArrayOf(), normalLayer)
        }
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }

    private fun contrastingOnColor(bg: Int): Int {
        val luma = 0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)
        return if (luma > 145) Color.BLACK else Color.WHITE
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor.coerceIn(0.15f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun dp(value: Int): Int = dpF(value.toFloat()).toInt()
    private fun dp(value: Float): Int = dpF(value).toInt()
    private fun dpF(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)
}
