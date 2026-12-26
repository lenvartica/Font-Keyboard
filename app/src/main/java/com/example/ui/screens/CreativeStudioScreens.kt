package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteItem
import com.example.domain.EmojiCatalog
import com.example.domain.EmojiCategory
import com.example.domain.SymbolCategory
import com.example.domain.SymbolsCatalog
import com.example.domain.TextArtCatalog
import com.example.domain.TextArtCategory
import com.example.domain.UnicodeFontEngine
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.StudioTopBar

@Composable
fun TextArtStudioScreen(
    initialSeedText: String = "",
    onCopy: (String, String, String) -> Unit,
    onShare: (String) -> Unit,
    onSaveCreation: (String, String, String, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var baseText by remember { mutableStateOf(initialSeedText.ifBlank { "Decan Konnect" }) }
    var selectedFontId by remember { mutableStateOf("bold_script") }
    var selectedPrefix by remember { mutableStateOf("꧁♛ ") }
    var selectedSuffix by remember { mutableStateOf(" ♛꧂") }
    var selectedCategory by remember { mutableStateOf(TextArtCategory.ALL) }
    var customArtOverride by remember { mutableStateOf<String?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    val styledBase = remember(baseText, selectedFontId) {
        UnicodeFontEngine.findById(selectedFontId).transform(baseText.ifBlank { "ALL FONTS" })
    }
    val liveOutput = customArtOverride ?: "$selectedPrefix$styledBase$selectedSuffix"

    val templates = remember(selectedCategory) {
        if (selectedCategory == TextArtCategory.ALL) TextArtCatalog.templates
        else TextArtCatalog.templates.filter { it.category == selectedCategory }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Text Art") },
            text = {
                OutlinedTextField(
                    value = saveTitle,
                    onValueChange = { saveTitle = it },
                    label = { Text("Creation Title") },
                    placeholder = { Text("e.g., My Profile Banner") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCreation(saveTitle.ifBlank { "Studio Art" }, liveOutput, "Text Art", false)
                    showSaveDialog = false
                    saveTitle = ""
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Text Art Studio",
                subtitle = "Compose banners, bios, borders & ASCII art",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = baseText,
                        onValueChange = {
                            baseText = it
                            customArtOverride = null
                        },
                        label = { Text("Your Text / Name / Bio") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("text_art_input"),
                    )
                }

                // Font selector row
                item {
                    Text("Style Font", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(UnicodeFontEngine.allFonts.take(20), key = { it.id }) { font ->
                            FilterChip(
                                selected = selectedFontId == font.id && customArtOverride == null,
                                onClick = {
                                    selectedFontId = font.id
                                    customArtOverride = null
                                },
                                label = { Text("${font.transform("Aa")} ${font.name}") },
                            )
                        }
                    }
                }

                // Decorator Frame Chips
                item {
                    Text("Decorative Wrappers", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedPrefix.isEmpty() && selectedSuffix.isEmpty() && customArtOverride == null,
                            onClick = {
                                selectedPrefix = ""
                                selectedSuffix = ""
                                customArtOverride = null
                            },
                            label = { Text("None") },
                        )
                        TextArtCatalog.quickDecorators.forEach { (pre, suf) ->
                            FilterChip(
                                selected = selectedPrefix == pre && selectedSuffix == suf && customArtOverride == null,
                                onClick = {
                                    selectedPrefix = pre
                                    selectedSuffix = suf
                                    customArtOverride = null
                                },
                                label = { Text("${pre}Text$suf") },
                            )
                        }
                    }
                }

                // Live Editable Output Preview
                item {
                    GlassStudioCard(accentBorder = true) {
                        Text(
                            "Live Composition Preview",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = liveOutput,
                            onValueChange = { customArtOverride = it },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_art_output"),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onCopy(liveOutput, "ART", "Text Art") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("text_art_copy"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy art")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { showSaveDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("text_art_save"),
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save art")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                            IconButton(onClick = { onShare(liveOutput) }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share art")
                            }
                        }
                    }
                }

                // Template Category Filters
                item {
                    Text("Templates & Generators", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextArtCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.title) },
                            )
                        }
                    }
                }

                items(templates, key = { it.id }) { tpl ->
                    val generated = tpl.generate(baseText)
                    GlassStudioCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { customArtOverride = generated },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tpl.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    tpl.category.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Row {
                                TextButton(onClick = { customArtOverride = generated }) {
                                    Text("Edit")
                                }
                                IconButton(onClick = { onCopy(generated, "ART", tpl.title) }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ${tpl.title}")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(generated, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun SymbolsLibraryScreen(
    composerText: String,
    favorites: List<FavoriteItem>,
    onAppendComposer: (String) -> Unit,
    onBackspaceComposer: () -> Unit,
    onClearComposer: () -> Unit,
    onCopy: (String, String, String) -> Unit,
    onSaveCreation: (String, String, String, Boolean) -> Unit,
    onToggleFavorite: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SymbolCategory?>(null) }

    val favoriteGlyphs = remember(favorites) {
        favorites.filter { it.itemType == "SYMBOL" }.map { it.value }.toSet()
    }

    val filtered = remember(searchQuery, selectedCategory) {
        val base = if (selectedCategory == null) SymbolsCatalog.allSymbols
        else SymbolsCatalog.byCategory(selectedCategory!!)
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.glyph.contains(q) || it.name.lowercase().contains(q) || it.keywords.any { k -> k.contains(q) }
        }
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Symbols Library",
                subtitle = "${SymbolsCatalog.allSymbols.size} glyphs · 23 categories",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Multi-Select Combo Builder Tray
                item {
                    GlassStudioCard(accentBorder = composerText.isNotEmpty()) {
                        Text(
                            "Multi-Symbol Combo Builder",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = composerText.ifEmpty { "Tap + on symbols below to combine them into one creation..." },
                            style = MaterialTheme.typography.titleLarge,
                            color = if (composerText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onCopy(composerText, "SYMBOL", "Symbol Combo") },
                                enabled = composerText.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy combo")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy Combo")
                            }
                            OutlinedButton(
                                onClick = { onSaveCreation("Symbol Combo", composerText, "Symbol Combo", false) },
                                enabled = composerText.isNotEmpty(),
                            ) {
                                Text("Save")
                            }
                            IconButton(
                                onClick = onBackspaceComposer,
                                enabled = composerText.isNotEmpty(),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace")
                            }
                            IconButton(
                                onClick = onClearComposer,
                                enabled = composerText.isNotEmpty(),
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear combo")
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search hearts, stars, chess, zodiac, Japanese...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search symbols") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("symbols_search_input"),
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All (${SymbolsCatalog.allSymbols.size})") },
                        )
                        SymbolCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text("${cat.iconGlyph} ${cat.title}") },
                            )
                        }
                    }
                }

                val rows = filtered.chunked(3)
                items(rows.size) { rowIdx ->
                    val chunk = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        chunk.forEach { sym ->
                            val isFav = sym.glyph in favoriteGlyphs
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = sym.glyph,
                                        fontSize = 24.sp,
                                        maxLines = 1,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = sym.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                    ) {
                                        IconButton(
                                            onClick = { onAppendComposer(sym.glyph) },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Add ${sym.name}", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { onCopy(sym.glyph, "SYMBOL", sym.name) },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ${sym.name}", modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(
                                            onClick = { onToggleFavorite("sym:${sym.glyph}", "SYMBOL", sym.glyph, sym.name) },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                contentDescription = "Favorite ${sym.name}",
                                                tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        repeat(3 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmojiCollectionScreen(
    favorites: List<FavoriteItem>,
    onCopy: (String, String, String) -> Unit,
    onToggleFavorite: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<EmojiCategory?>(null) }
    var comboTray by remember { mutableStateOf("") }
    val favSet = remember(favorites) { favorites.filter { it.itemType == "EMOJI" }.map { it.value }.toSet() }

    val items = remember(searchQuery, selectedCategory) {
        val base = if (selectedCategory == null) EmojiCatalog.allEmojis else EmojiCatalog.byCategory(selectedCategory!!)
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter { it.glyph.contains(q) || it.label.lowercase().contains(q) }
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Emoji Collection",
                subtitle = "Emojis & curated emoji combinations",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    GlassStudioCard(accentBorder = comboTray.isNotEmpty()) {
                        Text("Emoji Combo Tray", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = comboTray.ifEmpty { "Tap any emoji to copy or long-build combos here..." },
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onCopy(comboTray, "SYMBOL", "Emoji Combo") },
                                enabled = comboTray.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            ) { Text("Copy Combo") }
                            OutlinedButton(
                                onClick = { comboTray = "" },
                                enabled = comboTray.isNotEmpty(),
                            ) { Text("Clear") }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search emojis or vibes...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search emojis") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") },
                        )
                        EmojiCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text("${cat.icon} ${cat.title}") },
                            )
                        }
                    }
                }

                val rows = items.chunked(4)
                items(rows.size) { idx ->
                    val chunk = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        chunk.forEach { emoji ->
                            val isFav = emoji.glyph in favSet
                            Surface(
                                onClick = {
                                    comboTray += emoji.glyph
                                    onCopy(emoji.glyph, "SYMBOL", emoji.label)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(8.dp),
                                ) {
                                    Text(emoji.glyph, fontSize = 26.sp)
                                    Text(
                                        emoji.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(
                                        onClick = { onToggleFavorite("emoji:${emoji.glyph}", "EMOJI", emoji.glyph, emoji.label) },
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Favorite ${emoji.label}",
                                            tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                        repeat(4 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
