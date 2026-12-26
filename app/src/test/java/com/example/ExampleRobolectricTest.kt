package com.example

import android.content.Context
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.test.core.app.ApplicationProvider
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardPreferencesStore
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemes
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.SavedCreation
import com.example.ime.AllFontsImeService
import com.example.ime.ImeKeyboardView
import com.example.ime.KeySoundRole
import com.example.ime.KeyboardSoundEngine
import com.example.ime.KeyboardSoundPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches ALL FONTS KEYS`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ALL FONTS KEYS", context.getString(R.string.app_name))
    }

    @Test
    fun `surrogate safe backspace deletes entire mathematical unicode character`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val editText = EditText(context)
        val ic = editText.onCreateInputConnection(EditorInfo())!!

        ic.commitText("𝐀𝐛", 1)
        assertEquals("𝐀𝐛", editText.text.toString())

        AllFontsImeService.deleteLastCodePointSafe(ic)
        assertEquals("𝐀", editText.text.toString())

        AllFontsImeService.deleteLastCodePointSafe(ic)
        assertEquals("", editText.text.toString())
    }

    @Test
    fun `surrogate safe backspace deletes combining underline characters cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val editText = EditText(context)
        val ic = editText.onCreateInputConnection(EditorInfo())!!

        ic.commitText("A\u0332B\u0332", 1)
        AllFontsImeService.deleteLastCodePointSafe(ic)
        assertEquals("A\u0332", editText.text.toString())
    }

    @Test
    fun `password input detection identifies sensitive fields`() {
        val passwordInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val normalInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
        }
        assertTrue(AllFontsImeService.isPasswordInput(passwordInfo))
        assertFalse(AllFontsImeService.isPasswordInput(normalInfo))
    }

    @Test
    fun `keyboard preferences persist theme, mode, and language cycling`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = KeyboardPreferencesStore(context)

        val cyber = KeyboardThemes.byId("cyber_teal")
        store.applyThemePreset(cyber)
        store.setKeyboardMode(KeyboardMode.FONTS)
        store.setActiveFont("bold_script", switchToFontMode = true)

        val nextLang = store.cycleLanguage()
        assertEquals(KeyboardLanguage.SW, nextLang)

        val reloaded = KeyboardPreferencesStore(context).settings.value
        assertEquals("cyber_teal", reloaded.themeId)
        assertEquals(KeyboardMode.FONTS.id, reloaded.activeKeyboardMode)
        assertEquals("bold_script", reloaded.activeFontId)
        assertEquals("sw", reloaded.activeLanguageCode)
    }

    @Test
    fun `ime keyboard view renders across all 7 modes without crashing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val noopListener = object : ImeKeyboardView.KeyboardActionListener {
            override fun onCharacter(text: String) {}
            override fun onBackspace() {}
            override fun onEnter() {}
            override fun onSpace() {}
            override fun onMoveCursor(deltaChars: Int) {}
            override fun onModeSelected(mode: KeyboardMode) {}
            override fun onFontSelected(fontId: String) {}
            override fun onLanguageCycle() {}
            override fun onSwitchImePicker() {}
            override fun onOpenStudioApp() {}
            override fun onClipboardToggle() {}
            override fun onClipboardPaste(text: String) {}
            override fun onClipboardPin(entry: ClipboardEntry) {}
            override fun onClipboardDelete(entry: ClipboardEntry) {}
            override fun onDecorWrap(prefix: String, suffix: String) {}
            override fun onAdjustHeight(deltaDp: Int) {}
            override fun onKeyPressFeedback(role: KeySoundRole) {}
        }
        val view = ImeKeyboardView(context, noopListener)
        KeyboardMode.entries.forEach { mode ->
            view.updateState(
                newSettings = KeyboardSettings(activeKeyboardMode = mode.id),
                restrictedMode = false,
                restrictedMessage = "",
                enterActionLabel = "↵",
                clipboard = listOf(ClipboardEntry(id = 1, content = "✦ Test", itemType = "SYMBOL")),
                creations = listOf(SavedCreation(id = 1, title = "Art", content = "♛ Art ♛", category = "Text Art")),
                favorites = listOf(FavoriteItem(id = "sym:✦", itemType = "SYMBOL", value = "✦", title = "Star")),
                showClipboard = false,
            )
            assertTrue(view.childCount > 0)
        }
        // Verify in-place shift toggling does not crash or change root child count
        view.updateState(
            newSettings = KeyboardSettings(activeKeyboardMode = KeyboardMode.NORMAL.id),
            restrictedMode = false,
            restrictedMessage = "",
            enterActionLabel = "↵",
            clipboard = emptyList(),
            creations = emptyList(),
            favorites = emptyList(),
            showClipboard = false,
        )
        val initialChild = view.getChildAt(0)
        view.setShiftState(ImeKeyboardView.ShiftState.SINGLE)
        assertEquals(initialChild, view.getChildAt(0))
        view.setShiftState(ImeKeyboardView.ShiftState.CAPS_LOCK)
        assertEquals(initialChild, view.getChildAt(0))
        view.setShiftState(ImeKeyboardView.ShiftState.OFF)
        assertEquals(initialChild, view.getChildAt(0))

        // Also verify clipboard drawer overlay
        view.updateState(
            newSettings = KeyboardSettings(),
            restrictedMode = false,
            restrictedMessage = "",
            enterActionLabel = "↵",
            clipboard = listOf(ClipboardEntry(id = 1, content = "Saved clip", itemType = "TEXT")),
            creations = emptyList(),
            favorites = emptyList(),
            showClipboard = true,
        )
        assertTrue(view.childCount > 0)
    }

    @Test
    fun `sound engine synthesizes bounded non-empty waveforms for every pack and role`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = KeyboardSoundEngine(context)
        try {
            KeyboardSoundPack.entries
                .filter { it != KeyboardSoundPack.SILENT }
                .forEach { pack ->
                    KeySoundRole.entries.forEach { role ->
                        val pcm = engine.synthesizePcm(pack, role)
                        assertTrue("PCM empty for $pack/$role", pcm.size > 100)
                        assertTrue("PCM silent for $pack/$role", pcm.any { it != 0.toShort() })
                    }
                }
        } finally {
            engine.release()
        }
    }

    @Test
    fun `restricted input classifier protects password email and url fields`() {
        val password = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val email = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }
        val uri = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        val normal = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
        }

        assertNotNull(AllFontsImeService.classifyRestrictedInput(password))
        assertNotNull(AllFontsImeService.classifyRestrictedInput(email))
        assertNotNull(AllFontsImeService.classifyRestrictedInput(uri))
        assertNull(AllFontsImeService.classifyRestrictedInput(normal))
    }

    @Test
    fun `new sound and fun fx preferences persist accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = KeyboardPreferencesStore(context)
        store.update {
            it.copy(
                soundPackId = KeyboardSoundPack.BUBBLE_POP.id,
                soundVolume = 0.73f,
                keyPopupPreview = false,
                funEffectsEnabled = false,
                keyBounceEnabled = false,
                swipeSpaceCursor = false,
            )
        }

        val reloaded = KeyboardPreferencesStore(context).settings.value
        assertEquals(KeyboardSoundPack.BUBBLE_POP.id, reloaded.soundPackId)
        assertEquals(0.73f, reloaded.soundVolume, 0.001f)
        assertFalse(reloaded.keyPopupPreview)
        assertFalse(reloaded.funEffectsEnabled)
        assertFalse(reloaded.keyBounceEnabled)
        assertFalse(reloaded.swipeSpaceCursor)
    }
}
