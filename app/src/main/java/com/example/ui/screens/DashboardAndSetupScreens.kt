package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.KeyboardSettings
import com.example.data.local.RecentUsageItem
import com.example.data.local.SavedCreation
import com.example.domain.EmojiCatalog
import com.example.domain.SymbolsCatalog
import com.example.domain.TextArtCatalog
import com.example.domain.UnicodeFontEngine
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.LiveKeyboardPreviewCard
import com.example.ui.components.StudioTopBar
import com.example.util.ImeStatus
import com.example.util.SystemKeyboardHelper

private data class StudioNavTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
fun DashboardScreen(
    settings: KeyboardSettings,
    imeStatus: ImeStatus,
    recentUsage: List<RecentUsageItem>,
    savedCreations: List<SavedCreation>,
    onRefreshImeStatus: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenFonts: () -> Unit,
    onOpenFontPreview: (String) -> Unit,
    onOpenTextArt: () -> Unit,
    onOpenSymbols: () -> Unit,
    onOpenEmojis: () -> Unit,
    onOpenClipboard: () -> Unit,
    onOpenCreations: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenLanguages: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onCopy: (String, String, String) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onRefreshImeStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var searchQuery by remember { mutableStateOf("") }
    var searchFilter by remember { mutableStateOf("All") }

    val navTiles = remember(
        onOpenFonts, onOpenTextArt, onOpenSymbols, onOpenEmojis,
        onOpenThemes, onOpenCustomization, onOpenClipboard, onOpenCreations,
        onOpenFavorites, onOpenSetup, onOpenLanguages, onOpenSettings, onOpenAbout,
    ) {
        listOf(
            StudioNavTile("Font Library", "42 Unicode styles", Icons.Filled.FontDownload, "tile_fonts", onOpenFonts),
            StudioNavTile("Text Art Studio", "Bios, ASCII & borders", Icons.Filled.AutoAwesome, "tile_text_art", onOpenTextArt),
            StudioNavTile("Symbols Library", "23 categories", Icons.Filled.Star, "tile_symbols", onOpenSymbols),
            StudioNavTile("Emoji Collection", "Emojis & combos", Icons.Filled.EmojiEmotions, "tile_emojis", onOpenEmojis),
            StudioNavTile("Keyboard Themes", "10 curated presets", Icons.Filled.ColorLens, "tile_themes", onOpenThemes),
            StudioNavTile("Customize Keys", "Colors, radius & height", Icons.Filled.Tune, "tile_custom", onOpenCustomization),
            StudioNavTile("Clipboard Manager", "Local copy history", Icons.Filled.ContentPaste, "tile_clipboard", onOpenClipboard),
            StudioNavTile("Saved Creations", "Your saved designs", Icons.Filled.Bookmark, "tile_creations", onOpenCreations),
            StudioNavTile("Favorites", "Pinned styles & art", Icons.Filled.Favorite, "tile_favorites", onOpenFavorites),
            StudioNavTile("Keyboard Setup", "Activate & test typing", Icons.Filled.Keyboard, "tile_setup", onOpenSetup),
            StudioNavTile("Languages", "QWERTY, AZERTY & more", Icons.Filled.Language, "tile_languages", onOpenLanguages),
            StudioNavTile("General Settings", "Haptics, sound & privacy", Icons.Filled.Settings, "tile_settings", onOpenSettings),
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_brand_emblem),
                                contentDescription = "ALL FONTS KEYS logo",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Column {
                                Text("ALL FONTS KEYS", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Every Font. Every Symbol. Every Creation.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenAbout,
                            modifier = Modifier.testTag("dashboard_about_button"),
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = "About ALL FONTS KEYS")
                        }
                    }
                }

                // Hero Card with Keyboard Status
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenSetup)
                            .testTag("dashboard_hero_setup"),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_hero),
                            contentDescription = "Typographic studio hero",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (imeStatus.isSelectedAsDefault) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                            contentDescription = "Keyboard status",
                                            tint = if (imeStatus.isSelectedAsDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = when {
                                                imeStatus.isSelectedAsDefault -> "Keyboard Active & Ready"
                                                imeStatus.isEnabledInSystem -> "Enabled — Tap to Select Keyboard"
                                                else -> "Setup Required — Tap to Enable"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Active Font: ${UnicodeFontEngine.findById(settings.activeFontId).name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.8f),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                ) {
                                    Text(
                                        text = if (imeStatus.isSelectedAsDefault) "Test" else "Setup",
                                        color = Color.Black,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Global Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search fonts, symbols, emojis, text art, creations...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Global search") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_global_search"),
                    )
                }

                // Global Search Results (shown when query is non-blank)
                if (searchQuery.isNotBlank()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("All", "Fonts", "Symbols", "Emojis", "Text Art", "Creations").forEach { filter ->
                                FilterChip(
                                    selected = searchFilter == filter,
                                    onClick = { searchFilter = filter },
                                    label = { Text(filter) },
                                )
                            }
                        }
                    }

                    val q = searchQuery.trim().lowercase()
                    val matchedFonts = if (searchFilter in setOf("All", "Fonts")) {
                        UnicodeFontEngine.allFonts.filter {
                            it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
                        }.take(8)
                    } else emptyList()

                    val matchedSymbols = if (searchFilter in setOf("All", "Symbols")) {
                        SymbolsCatalog.search(q).take(16)
                    } else emptyList()

                    val matchedEmojis = if (searchFilter in setOf("All", "Emojis")) {
                        EmojiCatalog.search(q).take(16)
                    } else emptyList()

                    val matchedArt = if (searchFilter in setOf("All", "Text Art")) {
                        TextArtCatalog.templates.filter {
                            it.title.lowercase().contains(q) || it.category.title.lowercase().contains(q)
                        }.take(6)
                    } else emptyList()

                    val matchedSaved = if (searchFilter in setOf("All", "Creations")) {
                        savedCreations.filter {
                            it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
                        }.take(6)
                    } else emptyList()

                    if (matchedFonts.isEmpty() && matchedSymbols.isEmpty() && matchedEmojis.isEmpty() && matchedArt.isEmpty() && matchedSaved.isEmpty()) {
                        item {
                            GlassStudioCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No matches found for \"$searchQuery\".", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    items(matchedFonts, key = { "sf_${it.id}" }) { font ->
                        GlassStudioCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenFontPreview(font.id) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Font · ${font.name}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(font.transform(searchQuery), style = MaterialTheme.typography.titleMedium)
                                }
                                IconButton(onClick = { onCopy(font.transform(searchQuery), "FONT", font.name) }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy styled text")
                                }
                            }
                        }
                    }

                    if (matchedSymbols.isNotEmpty()) {
                        item {
                            Text("Symbols", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(matchedSymbols) { sym ->
                                    AssistChip(
                                        onClick = { onCopy(sym.glyph, "SYMBOL", sym.name) },
                                        label = { Text("${sym.glyph}  ${sym.name}") },
                                    )
                                }
                            }
                        }
                    }

                    if (matchedEmojis.isNotEmpty()) {
                        item {
                            Text("Emojis", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(matchedEmojis) { em ->
                                    AssistChip(
                                        onClick = { onCopy(em.glyph, "SYMBOL", em.label) },
                                        label = { Text("${em.glyph}  ${em.label}") },
                                    )
                                }
                            }
                        }
                    }

                    items(matchedArt, key = { "sa_${it.id}" }) { art ->
                        GlassStudioCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onCopy(art.generate(searchQuery), "ART", art.title) },
                        ) {
                            Text("Text Art · ${art.title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(art.generate(searchQuery), style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    items(matchedSaved, key = { "sc_${it.id}" }) { saved ->
                        GlassStudioCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onCopy(saved.content, "ART", saved.title) },
                        ) {
                            Text("Saved · ${saved.title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(saved.content, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    // Recently Used Section
                    if (recentUsage.isNotEmpty()) {
                        item {
                            Text("Recently Used", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recentUsage.take(10), key = { it.id }) { recent ->
                                    GlassStudioCard(
                                        onClick = {
                                            if (recent.itemType == "FONT") {
                                                onOpenFontPreview(recent.value)
                                            } else {
                                                onCopy(recent.value, recent.itemType, recent.title)
                                            }
                                        },
                                    ) {
                                        Text(
                                            recent.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            if (recent.itemType == "FONT") {
                                                UnicodeFontEngine.findById(recent.value).sample
                                            } else recent.value,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Studio Navigation Grid (2-column)
                    item {
                        Text("Studio & Keyboard Tools", style = MaterialTheme.typography.titleLarge)
                    }

                    val chunked = navTiles.chunked(2)
                    items(chunked.size) { rowIdx ->
                        val pair = chunked[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { tile ->
                                GlassStudioCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(tile.tag),
                                    onClick = tile.onClick,
                                ) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.title,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = tile.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ALL FONTS KEYS · Made by Decan Konnect",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardSetupScreen(
    settings: KeyboardSettings,
    imeStatus: ImeStatus,
    onRefreshImeStatus: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var testText by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onRefreshImeStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Keyboard Setup & Test",
                subtitle = "Activate & try ALL FONTS KEYS",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GlassStudioCard(accentBorder = imeStatus.isEnabledInSystem) {
                    Text("1. Enable in Android Settings", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (imeStatus.isEnabledInSystem) {
                            "Enabled: ALL FONTS KEYS Keyboard is turned on in Android Settings."
                        } else {
                            "Turn on ALL FONTS KEYS Keyboard under System Languages & Input."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { SystemKeyboardHelper.openInputMethodSettings(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_enable_button"),
                    ) {
                        Text(if (imeStatus.isEnabledInSystem) "Open Input Settings" else "Enable ALL FONTS KEYS")
                    }
                }

                GlassStudioCard(accentBorder = imeStatus.isSelectedAsDefault) {
                    Text("2. Select as Active Keyboard", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (imeStatus.isSelectedAsDefault) {
                            "Active: ALL FONTS KEYS Keyboard is currently selected."
                        } else {
                            "Open the Android input switcher and choose ALL FONTS KEYS Keyboard."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { SystemKeyboardHelper.showInputMethodPicker(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_select_picker_button"),
                    ) {
                        Text("Switch Active Keyboard")
                    }
                }

                GlassStudioCard {
                    Text("3. Test Typing Playground", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        label = { Text("Tap here to test your keyboard") },
                        placeholder = { Text("Switch between ABC, 𝒜𝒶 Fonts, ✦ Symbols & ✨ Emoji...") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_test_textfield"),
                    )
                }

                Text("Current Keyboard Appearance", style = MaterialTheme.typography.titleMedium)
                LiveKeyboardPreviewCard(settings = settings)
            }
        }
    }
}
