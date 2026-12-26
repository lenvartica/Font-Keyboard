package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AllFontsKeysApp
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemePreset
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.RecentUsageItem
import com.example.data.local.SavedCreation
import com.example.domain.UnicodeFontEngine
import com.example.util.ImeStatus
import com.example.util.SystemKeyboardHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AllFontsKeysApp
    private val repo = app.container.repository
    private val prefs = app.container.preferencesStore

    val settings: StateFlow<KeyboardSettings> = prefs.settings

    val clipboardEntries: StateFlow<List<ClipboardEntry>> = repo.clipboardEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedCreations: StateFlow<List<SavedCreation>> = repo.savedCreations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteItem>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentUsage: StateFlow<List<RecentUsageItem>> = repo.recentUsage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _imeStatus = MutableStateFlow(SystemKeyboardHelper.getImeStatus(application))
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private val _symbolComposerText = MutableStateFlow("")
    val symbolComposerText: StateFlow<String> = _symbolComposerText.asStateFlow()

    fun refreshImeStatus() {
        _imeStatus.value = SystemKeyboardHelper.getImeStatus(app)
    }

    fun completeOnboarding() {
        prefs.update { it.copy(onboardingCompleted = true) }
    }

    fun resetOnboarding() {
        prefs.update { it.copy(onboardingCompleted = false) }
    }

    fun copyText(text: String, itemType: String, label: String = "") {
        if (text.isBlank()) return
        SystemKeyboardHelper.copyToSystemClipboard(app, text, label.ifBlank { "ALL FONTS KEYS" })
        viewModelScope.launch {
            repo.recordCopy(text, itemType, label)
            _snackbar.emit("Copied to clipboard")
        }
    }

    fun shareText(text: String) {
        if (text.isBlank()) return
        SystemKeyboardHelper.shareText(app, text)
    }

    fun syncFromSystemClipboard() {
        val clip = SystemKeyboardHelper.readSystemClipboard(app)
        if (clip.isNullOrBlank()) {
            _snackbar.tryEmit("System clipboard is empty")
            return
        }
        viewModelScope.launch {
            repo.recordCopy(clip, "TEXT", "Imported Clip")
            _snackbar.emit("Imported clip locally")
        }
    }

    fun recordRecent(id: String, itemType: String, value: String, title: String) {
        viewModelScope.launch {
            repo.recordRecent(id, itemType, value, title)
        }
    }

    fun activateFontOnKeyboard(fontId: String) {
        val style = UnicodeFontEngine.findById(fontId)
        prefs.setActiveFont(fontId, switchToFontMode = fontId != "normal")
        viewModelScope.launch {
            repo.recordRecent("font:$fontId", "FONT", fontId, style.name)
            _snackbar.emit("${style.name} active on keyboard")
        }
    }

    fun setKeyboardMode(mode: KeyboardMode) {
        prefs.setKeyboardMode(mode)
    }

    fun toggleFavorite(id: String, itemType: String, value: String, title: String) {
        viewModelScope.launch {
            repo.toggleFavoriteItem(id, itemType, value, title)
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repo.removeFavoriteById(id)
        }
    }

    fun saveCreation(title: String, content: String, category: String, favorite: Boolean = false) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repo.saveCreation(title, content, category, favorite)
            repo.recordRecent("art:${title.hashCode()}", "ART", content, title)
            _snackbar.emit("Saved to Creations")
        }
    }

    fun renameCreation(id: Long, title: String) {
        viewModelScope.launch { repo.renameCreation(id, title) }
    }

    fun toggleCreationFavorite(id: Long, currentFav: Boolean) {
        viewModelScope.launch { repo.toggleCreationFavorite(id, currentFav) }
    }

    fun deleteCreation(id: Long) {
        viewModelScope.launch { repo.deleteCreation(id) }
    }

    fun toggleClipboardPin(id: Long, currentPinned: Boolean) {
        viewModelScope.launch { repo.toggleClipboardPin(id, currentPinned) }
    }

    fun renameClipboard(id: Long, newLabel: String) {
        viewModelScope.launch { repo.renameClipboard(id, newLabel) }
    }

    fun deleteClipboard(id: Long) {
        viewModelScope.launch { repo.deleteClipboard(id) }
    }

    fun clearUnpinnedClipboard() {
        viewModelScope.launch {
            repo.clearUnpinnedClipboard()
            _snackbar.emit("Cleared unpinned clips")
        }
    }

    fun clearAllClipboard() {
        viewModelScope.launch {
            repo.clearAllClipboard()
            _snackbar.emit("Clipboard history cleared")
        }
    }

    fun appendToComposer(glyph: String) {
        _symbolComposerText.value += glyph
    }

    fun clearComposer() {
        _symbolComposerText.value = ""
    }

    fun backspaceComposer() {
        val current = _symbolComposerText.value
        if (current.isNotEmpty()) {
            val idx = current.offsetByCodePoints(current.length, -1)
            _symbolComposerText.value = current.substring(0, idx)
        }
    }

    fun setComposerText(text: String) {
        _symbolComposerText.value = text
    }

    fun applyThemePreset(preset: KeyboardThemePreset) {
        prefs.applyThemePreset(preset)
        _snackbar.tryEmit("${preset.name} theme applied")
    }

    fun updateSettings(block: (KeyboardSettings) -> KeyboardSettings) {
        prefs.update(block)
    }

    fun toggleLanguageEnabled(language: KeyboardLanguage) {
        prefs.update { current ->
            val nextSet = current.enabledLanguages.toMutableSet()
            if (language.code in nextSet) {
                if (nextSet.size > 1) {
                    nextSet.remove(language.code)
                }
            } else {
                nextSet.add(language.code)
            }
            val nextActive = if (current.activeLanguageCode in nextSet) {
                current.activeLanguageCode
            } else {
                nextSet.first()
            }
            current.copy(enabledLanguages = nextSet, activeLanguageCode = nextActive)
        }
    }

    fun setActiveLanguage(language: KeyboardLanguage) {
        prefs.update { current ->
            val nextSet = current.enabledLanguages + language.code
            current.copy(enabledLanguages = nextSet, activeLanguageCode = language.code)
        }
    }
}
