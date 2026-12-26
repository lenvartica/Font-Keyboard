package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object SplashRoute
@Serializable object OnboardingRoute
@Serializable object DashboardRoute
@Serializable object KeyboardSetupRoute
@Serializable object FontLibraryRoute
@Serializable data class FontPreviewRoute(val fontId: String)
@Serializable data class TextArtStudioRoute(val seedText: String = "")
@Serializable object SymbolsLibraryRoute
@Serializable object EmojiCollectionRoute
@Serializable object ClipboardManagerRoute
@Serializable object SavedCreationsRoute
@Serializable object FavoritesRoute
@Serializable object KeyboardThemesRoute
@Serializable object KeyboardCustomizationRoute
@Serializable object LanguageSettingsRoute
@Serializable object GeneralSettingsRoute
@Serializable object AboutRoute
