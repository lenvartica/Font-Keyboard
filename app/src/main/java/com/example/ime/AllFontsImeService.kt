package com.example.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.AllFontsKeysApp
import com.example.MainActivity
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.SavedCreation
import com.example.domain.UnicodeFontEngine
import com.example.util.SystemKeyboardHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AllFontsImeService : InputMethodService(), ImeKeyboardView.KeyboardActionListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var keyboardView: ImeKeyboardView? = null
    private var soundEngine: KeyboardSoundEngine? = null
    private var cachedVibrator: Vibrator? = null

    private var currentSettings: KeyboardSettings = KeyboardSettings()
    private var clipboardItems: List<ClipboardEntry> = emptyList()
    private var savedCreations: List<SavedCreation> = emptyList()
    private var favoriteItems: List<FavoriteItem> = emptyList()
    private var clipboardDrawerOpen: Boolean = false
    private var isRestrictedField: Boolean = false
    private var restrictedReason: String = ""
    private var enterLabel: String = "↵"
    private var lastSpaceTimeMs: Long = 0L

    private val container by lazy {
        (application as AllFontsKeysApp).container
    }

    override fun onCreate() {
        super.onCreate()
        soundEngine = KeyboardSoundEngine(applicationContext)
        cachedVibrator = resolveVibrator()

        // Preload settings synchronously to avoid first-frame flicker
        currentSettings = container.preferencesStore.settings.value
        soundEngine?.preparePack(KeyboardSoundPack.fromId(currentSettings.soundPackId))

        serviceScope.launch {
            container.preferencesStore.settings.collectLatest { settings ->
                val soundChanged = settings.soundPackId != currentSettings.soundPackId
                currentSettings = settings
                if (soundChanged) {
                    soundEngine?.preparePack(KeyboardSoundPack.fromId(settings.soundPackId))
                }
                refreshView()
            }
        }
        serviceScope.launch {
            container.repository.clipboardEntries.collectLatest { entries ->
                clipboardItems = entries
                // Only refresh if clipboard drawer is actively displayed to keep typing silky smooth
                if (clipboardDrawerOpen) {
                    keyboardView?.updateClipboardData(entries)
                }
            }
        }
        serviceScope.launch {
            container.repository.savedCreations.collectLatest { creations ->
                savedCreations = creations
                if (currentSettings.activeKeyboardMode == KeyboardMode.TEXT_ART.id) {
                    keyboardView?.updateVaultData(creations, favoriteItems)
                }
            }
        }
        serviceScope.launch {
            container.repository.favorites.collectLatest { favs ->
                favoriteItems = favs
                if (currentSettings.activeKeyboardMode == KeyboardMode.TEXT_ART.id) {
                    keyboardView?.updateVaultData(savedCreations, favs)
                }
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // Never hijack the screen in fullscreen mode in landscape/split-screen; feels cleaner and more compatible
        return false
    }

    override fun onCreateInputView(): View {
        val view = ImeKeyboardView(this, this)
        // Properly respect system gesture navigation bar / 3-button nav insets on Android 14–16
        ViewCompat.setOnApplyWindowInsetsListener(view) { _, insets ->
            val navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            view.setBottomSystemInset(navInsets.bottom)
            insets
        }
        keyboardView = view
        refreshView(forceRebuild = true)
        return view
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        updateFieldState(attribute)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        updateFieldState(info)
        clipboardDrawerOpen = false

        val nextShift = if (currentSettings.autoCapitalize && !isRestrictedField && !restarting) {
            safeGetCapsMode(currentInputConnection, info)
        } else {
            ImeKeyboardView.ShiftState.OFF
        }
        keyboardView?.setShiftState(nextShift)
        refreshView(forceRebuild = false)
    }

    override fun onWindowHidden() {
        keyboardView?.cancelPendingInteractions()
        super.onWindowHidden()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        keyboardView?.cancelPendingInteractions()
        super.onFinishInputView(finishingInput)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        // Keep auto-caps accurate when cursor jumps (without rebuilding view tree)
        if (!isRestrictedField && currentSettings.autoCapitalize &&
            keyboardView?.getShiftState() != ImeKeyboardView.ShiftState.CAPS_LOCK
        ) {
            val ic = currentInputConnection ?: return
            val desired = safeGetCapsMode(ic, currentInputEditorInfo)
            keyboardView?.setShiftState(desired)
        }
    }

    override fun onDestroy() {
        keyboardView?.cancelPendingInteractions()
        soundEngine?.release()
        soundEngine = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun updateFieldState(info: EditorInfo?) {
        val restricted = classifyRestrictedInput(info)
        isRestrictedField = restricted != null
        restrictedReason = restricted.orEmpty()
        enterLabel = resolveEnterLabel(info)
    }

    private fun refreshView(forceRebuild: Boolean = false) {
        keyboardView?.updateState(
            newSettings = currentSettings,
            restrictedMode = isRestrictedField,
            restrictedMessage = restrictedReason,
            enterActionLabel = enterLabel,
            clipboard = clipboardItems,
            creations = savedCreations,
            favorites = favoriteItems,
            showClipboard = clipboardDrawerOpen,
            forceRebuild = forceRebuild,
        )
    }

    override fun onCharacter(text: String) {
        val ic = currentInputConnection ?: return
        try {
            ic.commitText(text, 1)
        } catch (t: Throwable) {
            Log.w(TAG, "commitText failed", t)
            return
        }

        // Fast in-place shift reset (no view teardown!)
        if (keyboardView?.getShiftState() == ImeKeyboardView.ShiftState.SINGLE) {
            keyboardView?.setShiftState(ImeKeyboardView.ShiftState.OFF)
        }
    }

    override fun onBackspace() {
        val ic = currentInputConnection ?: return
        try {
            deleteLastCodePointSafe(ic)
            if (currentSettings.autoCapitalize && !isRestrictedField &&
                keyboardView?.getShiftState() != ImeKeyboardView.ShiftState.CAPS_LOCK
            ) {
                keyboardView?.setShiftState(safeGetCapsMode(ic, currentInputEditorInfo))
            }
        } catch (t: Throwable) {
            Log.w(TAG, "backspace failed, falling back to KEYCODE_DEL", t)
            try {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            } catch (_: Throwable) {
            }
        }
    }

    override fun onEnter() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        try {
            val imeOptions = info?.imeOptions ?: 0
            val actionId = imeOptions and EditorInfo.IME_MASK_ACTION
            val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
            val isMultiLine = ((info?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0

            if (!noEnterAction && !isMultiLine &&
                actionId != EditorInfo.IME_ACTION_NONE &&
                actionId != EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                val handled = ic.performEditorAction(actionId)
                if (!handled) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            } else {
                // Inserting '\n' works reliably across messaging apps, notes, and WebViews
                val committed = if (isMultiLine) ic.commitText("\n", 1) else false
                if (!committed) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "enter failed", t)
            try {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            } catch (_: Throwable) {
            }
        }
    }

    override fun onSpace() {
        val ic = currentInputConnection ?: return
        try {
            val now = System.currentTimeMillis()
            if (currentSettings.doubleSpacePeriod && !isRestrictedField && (now - lastSpaceTimeMs) in 60..340) {
                val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
                if (before.endsWith(" ") && !before.endsWith("  ") && before.trim().isNotEmpty()) {
                    ic.deleteSurroundingText(1, 0)
                    ic.commitText(". ", 1)
                    lastSpaceTimeMs = 0L
                    if (currentSettings.autoCapitalize && keyboardView?.getShiftState() != ImeKeyboardView.ShiftState.CAPS_LOCK) {
                        keyboardView?.setShiftState(ImeKeyboardView.ShiftState.SINGLE)
                    }
                    return
                }
            }
            lastSpaceTimeMs = now
            ic.commitText(" ", 1)
            if (currentSettings.autoCapitalize && !isRestrictedField &&
                keyboardView?.getShiftState() != ImeKeyboardView.ShiftState.CAPS_LOCK
            ) {
                keyboardView?.setShiftState(safeGetCapsMode(ic, currentInputEditorInfo))
            }
        } catch (t: Throwable) {
            Log.w(TAG, "space failed", t)
        }
    }

    override fun onMoveCursor(deltaChars: Int) {
        if (deltaChars == 0) return
        val ic = currentInputConnection ?: return
        try {
            val keyCode = if (deltaChars > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
            val steps = kotlin.math.abs(deltaChars).coerceAtMost(4)
            repeat(steps) {
                sendDownUpKeyEvents(keyCode)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "cursor move failed", t)
            try {
                val sel = ic.getExtractedText(android.view.inputmethod.ExtractedTextRequest(), 0)
                if (sel != null) {
                    val target = (sel.selectionStart + deltaChars).coerceIn(0, sel.text.length)
                    ic.setSelection(target, target)
                }
            } catch (_: Throwable) {
            }
        }
    }

    override fun onModeSelected(mode: KeyboardMode) {
        clipboardDrawerOpen = false
        container.preferencesStore.setKeyboardMode(mode)
    }

    override fun onFontSelected(fontId: String) {
        container.preferencesStore.setActiveFont(fontId, switchToFontMode = true)
        serviceScope.launch {
            try {
                container.repository.recordRecent(
                    id = "font:$fontId",
                    itemType = "FONT",
                    value = fontId,
                    title = UnicodeFontEngine.findById(fontId).name,
                )
            } catch (_: Throwable) {
            }
        }
    }

    override fun onLanguageCycle() {
        container.preferencesStore.cycleLanguage()
    }

    override fun onSwitchImePicker() {
        try {
            SystemKeyboardHelper.showInputMethodPicker(this)
        } catch (_: Throwable) {
        }
    }

    override fun onOpenStudioApp() {
        try {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    override fun onClipboardToggle() {
        clipboardDrawerOpen = !clipboardDrawerOpen
        refreshView()
    }

    override fun onClipboardPaste(text: String) {
        val ic = currentInputConnection ?: return
        try {
            ic.commitText(text, 1)
        } catch (_: Throwable) {
        }
        clipboardDrawerOpen = false
        refreshView()
    }

    override fun onClipboardPin(entry: ClipboardEntry) {
        serviceScope.launch {
            try {
                container.repository.toggleClipboardPin(entry.id, entry.isPinned)
            } catch (_: Throwable) {
            }
        }
    }

    override fun onClipboardDelete(entry: ClipboardEntry) {
        serviceScope.launch {
            try {
                container.repository.deleteClipboard(entry.id)
            } catch (_: Throwable) {
            }
        }
    }

    override fun onDecorWrap(prefix: String, suffix: String) {
        val ic = currentInputConnection ?: return
        try {
            val selected = ic.getSelectedText(0)?.toString()
            if (!selected.isNullOrEmpty()) {
                ic.commitText("$prefix$selected$suffix", 1)
            } else {
                ic.commitText("$prefix$suffix", 1)
                // Place cursor right between prefix and suffix so user can immediately type inside the frame!
                if (suffix.isNotEmpty()) {
                    repeat(suffix.codePointCount(0, suffix.length)) {
                        sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    override fun onAdjustHeight(deltaDp: Int) {
        container.preferencesStore.update { s ->
            s.copy(keyboardHeightDp = (s.keyboardHeightDp + deltaDp).coerceIn(205, 335))
        }
    }

    override fun onKeyPressFeedback(role: KeySoundRole) {
        if (currentSettings.hapticEnabled) {
            triggerCrispHaptic(currentSettings.hapticStrength)
        }
        if (currentSettings.soundEnabled) {
            val pack = KeyboardSoundPack.fromId(currentSettings.soundPackId)
            soundEngine?.play(pack, role, currentSettings.soundVolume)
        }
    }

    private fun safeGetCapsMode(ic: InputConnection?, info: EditorInfo?): ImeKeyboardView.ShiftState {
        if (ic == null || info == null) return ImeKeyboardView.ShiftState.OFF
        return try {
            val caps = ic.getCursorCapsMode(info.inputType)
            if (caps != 0) ImeKeyboardView.ShiftState.SINGLE else ImeKeyboardView.ShiftState.OFF
        } catch (_: Throwable) {
            ImeKeyboardView.ShiftState.OFF
        }
    }

    private fun resolveVibrator(): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    private fun triggerCrispHaptic(strength: Int) {
        // Prefer View's ultra-crisp platform keyboard tick first (feels much better than raw buzzer!)
        val view = keyboardView
        if (view != null && strength <= 2) {
            try {
                val performed = view.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
                )
                if (performed && strength == 1) return
            } catch (_: Throwable) {
            }
        }
        val vibrator = cachedVibrator ?: return
        try {
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (strength) {
                    1 -> VibrationEffect.EFFECT_TICK
                    3 -> VibrationEffect.EFFECT_HEAVY_CLICK
                    else -> VibrationEffect.EFFECT_CLICK
                }
                vibrator.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ms = when (strength) {
                    1 -> 6L
                    3 -> 16L
                    else -> 10L
                }
                val amp = when (strength) {
                    1 -> 70
                    3 -> 200
                    else -> 130
                }
                vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (strength == 3) 14L else 8L)
            }
        } catch (_: Throwable) {
            // Never crash on OEM vibrator restrictions
        }
    }

    companion object {
        private const val TAG = "AllFontsImeService"

        /**
         * Deletes one logical Unicode character (including combining marks & UTF-16 surrogate pairs)
         * so mathematical bold/script/emoji glyphs delete cleanly without leaving orphaned surrogates.
         * Falls back to deleteSurroundingText(1, 0) if the host editor lags.
         */
        fun deleteLastCodePointSafe(ic: InputConnection) {
            val selected = try {
                ic.getSelectedText(0)
            } catch (_: Throwable) {
                null
            }
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
                return
            }
            val before = try {
                ic.getTextBeforeCursor(12, 0)?.toString().orEmpty()
            } catch (_: Throwable) {
                ""
            }
            if (before.isEmpty()) {
                ic.deleteSurroundingText(1, 0)
                return
            }
            var index = before.length
            while (index > 0) {
                val cp = Character.codePointBefore(before, index)
                val charCount = Character.charCount(cp)
                index -= charCount
                val type = Character.getType(cp)
                if (type != Character.NON_SPACING_MARK.toInt() &&
                    type != Character.COMBINING_SPACING_MARK.toInt() &&
                    type != Character.ENCLOSING_MARK.toInt()
                ) {
                    break
                }
            }
            val deleteLen = (before.length - index).coerceAtLeast(1)
            val deleted = ic.deleteSurroundingText(deleteLen, 0)
            if (!deleted) {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
            }
        }

        fun isPasswordInput(info: EditorInfo?): Boolean {
            info ?: return false
            val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
            val variation = info.inputType and InputType.TYPE_MASK_VARIATION
            return when (inputClass) {
                InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                else -> false
            }
        }

        fun classifyRestrictedInput(info: EditorInfo?): String? {
            if (info == null) return null
            if (isPasswordInput(info)) return "🔒 Password field — standard safe keyboard active"
            val inputClass = info.inputType and InputType.TYPE_MASK_CLASS
            val variation = info.inputType and InputType.TYPE_MASK_VARIATION
            return when {
                inputClass == InputType.TYPE_CLASS_TEXT &&
                    (variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                        variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS) ->
                    "✉ Email field — standard letters active for compatibility"
                inputClass == InputType.TYPE_CLASS_TEXT &&
                    variation == InputType.TYPE_TEXT_VARIATION_URI ->
                    "🔗 URL field — standard letters active for compatibility"
                else -> null
            }
        }

        fun resolveEnterLabel(info: EditorInfo?): String {
            val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
            return when (action) {
                EditorInfo.IME_ACTION_SEARCH -> "🔍"
                EditorInfo.IME_ACTION_SEND -> "➤"
                EditorInfo.IME_ACTION_NEXT -> "⇥"
                EditorInfo.IME_ACTION_DONE -> "✓"
                EditorInfo.IME_ACTION_GO -> "Go"
                else -> "↵"
            }
        }
    }
}
