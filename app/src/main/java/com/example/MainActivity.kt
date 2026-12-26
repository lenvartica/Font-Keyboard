package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.StudioViewModel
import com.example.ui.navigation.AboutRoute
import com.example.ui.navigation.ClipboardManagerRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.EmojiCollectionRoute
import com.example.ui.navigation.FavoritesRoute
import com.example.ui.navigation.FontLibraryRoute
import com.example.ui.navigation.FontPreviewRoute
import com.example.ui.navigation.GeneralSettingsRoute
import com.example.ui.navigation.KeyboardCustomizationRoute
import com.example.ui.navigation.KeyboardSetupRoute
import com.example.ui.navigation.KeyboardThemesRoute
import com.example.ui.navigation.LanguageSettingsRoute
import com.example.ui.navigation.OnboardingRoute
import com.example.ui.navigation.SavedCreationsRoute
import com.example.ui.navigation.SplashRoute
import com.example.ui.navigation.SymbolsLibraryRoute
import com.example.ui.navigation.TextArtStudioRoute
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ClipboardManagerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmojiCollectionScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FontLibraryScreen
import com.example.ui.screens.FontPreviewScreen
import com.example.ui.screens.GeneralSettingsScreen
import com.example.ui.screens.KeyboardCustomizationScreen
import com.example.ui.screens.KeyboardSetupScreen
import com.example.ui.screens.KeyboardThemesScreen
import com.example.ui.screens.LanguageSettingsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SavedCreationsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SymbolsLibraryScreen
import com.example.ui.screens.TextArtStudioScreen
import com.example.ui.theme.AllFontsKeysTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AllFontsKeysTheme {
                AllFontsKeysRoot()
            }
        }
    }
}

@Composable
fun AllFontsKeysRoot(
    viewModel: StudioViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val clipboardEntries by viewModel.clipboardEntries.collectAsStateWithLifecycle()
    val savedCreations by viewModel.savedCreations.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val recentUsage by viewModel.recentUsage.collectAsStateWithLifecycle()
    val symbolComposerText by viewModel.symbolComposerText.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbar.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            NavHost(
                navController = navController,
                startDestination = SplashRoute,
            ) {
                composable<SplashRoute> {
                    SplashScreen(
                        onboardingCompleted = settings.onboardingCompleted,
                        onFinishSplash = { goToOnboarding ->
                            val target: Any = if (goToOnboarding) OnboardingRoute else DashboardRoute
                            navController.navigate(target) {
                                popUpTo<SplashRoute> { inclusive = true }
                            }
                        },
                    )
                }

                composable<OnboardingRoute> {
                    OnboardingScreen(
                        imeStatus = imeStatus,
                        onRefreshImeStatus = viewModel::refreshImeStatus,
                        onCompleteOnboarding = {
                            viewModel.completeOnboarding()
                            navController.navigate(DashboardRoute) {
                                popUpTo<OnboardingRoute> { inclusive = true }
                            }
                        },
                    )
                }

                composable<DashboardRoute> {
                    DashboardScreen(
                        settings = settings,
                        imeStatus = imeStatus,
                        recentUsage = recentUsage,
                        savedCreations = savedCreations,
                        onRefreshImeStatus = viewModel::refreshImeStatus,
                        onOpenSetup = { navController.navigate(KeyboardSetupRoute) },
                        onOpenFonts = { navController.navigate(FontLibraryRoute) },
                        onOpenFontPreview = { id -> navController.navigate(FontPreviewRoute(id)) },
                        onOpenTextArt = { navController.navigate(TextArtStudioRoute()) },
                        onOpenSymbols = { navController.navigate(SymbolsLibraryRoute) },
                        onOpenEmojis = { navController.navigate(EmojiCollectionRoute) },
                        onOpenClipboard = { navController.navigate(ClipboardManagerRoute) },
                        onOpenCreations = { navController.navigate(SavedCreationsRoute) },
                        onOpenFavorites = { navController.navigate(FavoritesRoute) },
                        onOpenThemes = { navController.navigate(KeyboardThemesRoute) },
                        onOpenCustomization = { navController.navigate(KeyboardCustomizationRoute) },
                        onOpenLanguages = { navController.navigate(LanguageSettingsRoute) },
                        onOpenSettings = { navController.navigate(GeneralSettingsRoute) },
                        onOpenAbout = { navController.navigate(AboutRoute) },
                        onCopy = viewModel::copyText,
                    )
                }

                composable<KeyboardSetupRoute> {
                    KeyboardSetupScreen(
                        settings = settings,
                        imeStatus = imeStatus,
                        onRefreshImeStatus = viewModel::refreshImeStatus,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<FontLibraryRoute> {
                    FontLibraryScreen(
                        settings = settings,
                        favorites = favorites,
                        onOpenPreview = { id -> navController.navigate(FontPreviewRoute(id)) },
                        onCopy = viewModel::copyText,
                        onActivateOnKeyboard = viewModel::activateFontOnKeyboard,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<FontPreviewRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<FontPreviewRoute>()
                    FontPreviewScreen(
                        fontId = route.fontId,
                        settings = settings,
                        favorites = favorites,
                        onCopy = viewModel::copyText,
                        onShare = viewModel::shareText,
                        onSaveCreation = { title, content, cat ->
                            viewModel.saveCreation(title, content, cat, false)
                        },
                        onActivateOnKeyboard = viewModel::activateFontOnKeyboard,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<TextArtStudioRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<TextArtStudioRoute>()
                    TextArtStudioScreen(
                        initialSeedText = route.seedText,
                        onCopy = viewModel::copyText,
                        onShare = viewModel::shareText,
                        onSaveCreation = viewModel::saveCreation,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<SymbolsLibraryRoute> {
                    SymbolsLibraryScreen(
                        composerText = symbolComposerText,
                        favorites = favorites,
                        onAppendComposer = viewModel::appendToComposer,
                        onBackspaceComposer = viewModel::backspaceComposer,
                        onClearComposer = viewModel::clearComposer,
                        onCopy = viewModel::copyText,
                        onSaveCreation = viewModel::saveCreation,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<EmojiCollectionRoute> {
                    EmojiCollectionScreen(
                        favorites = favorites,
                        onCopy = viewModel::copyText,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<ClipboardManagerRoute> {
                    ClipboardManagerScreen(
                        entries = clipboardEntries,
                        onSyncSystemClipboard = viewModel::syncFromSystemClipboard,
                        onCopy = viewModel::copyText,
                        onTogglePin = viewModel::toggleClipboardPin,
                        onRename = viewModel::renameClipboard,
                        onDelete = viewModel::deleteClipboard,
                        onClearUnpinned = viewModel::clearUnpinnedClipboard,
                        onOpenInStudio = { text -> navController.navigate(TextArtStudioRoute(text)) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<SavedCreationsRoute> {
                    SavedCreationsScreen(
                        creations = savedCreations,
                        onCopy = viewModel::copyText,
                        onShare = viewModel::shareText,
                        onRename = viewModel::renameCreation,
                        onToggleFavorite = viewModel::toggleCreationFavorite,
                        onDelete = viewModel::deleteCreation,
                        onOpenInStudio = { text -> navController.navigate(TextArtStudioRoute(text)) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<FavoritesRoute> {
                    FavoritesScreen(
                        favorites = favorites,
                        savedCreations = savedCreations,
                        onCopy = viewModel::copyText,
                        onOpenFontPreview = { id -> navController.navigate(FontPreviewRoute(id)) },
                        onRemoveFavorite = viewModel::removeFavorite,
                        onUnfavoriteCreation = viewModel::toggleCreationFavorite,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<KeyboardThemesRoute> {
                    KeyboardThemesScreen(
                        settings = settings,
                        onApplyTheme = viewModel::applyThemePreset,
                        onOpenCustomization = { navController.navigate(KeyboardCustomizationRoute) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<KeyboardCustomizationRoute> {
                    KeyboardCustomizationScreen(
                        settings = settings,
                        onUpdateSettings = viewModel::updateSettings,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<LanguageSettingsRoute> {
                    LanguageSettingsScreen(
                        settings = settings,
                        onToggleLanguageEnabled = viewModel::toggleLanguageEnabled,
                        onSetActiveLanguage = viewModel::setActiveLanguage,
                        onUpdateSettings = viewModel::updateSettings,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<GeneralSettingsRoute> {
                    GeneralSettingsScreen(
                        settings = settings,
                        onUpdateSettings = viewModel::updateSettings,
                        onClearClipboard = viewModel::clearAllClipboard,
                        onOpenSetup = { navController.navigate(KeyboardSetupRoute) },
                        onRerunOnboarding = {
                            viewModel.resetOnboarding()
                            navController.navigate(OnboardingRoute) {
                                popUpTo<DashboardRoute> { inclusive = false }
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable<AboutRoute> {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
