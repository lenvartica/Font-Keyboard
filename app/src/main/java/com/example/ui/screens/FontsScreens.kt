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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardSettings
import com.example.data.local.FavoriteItem
import com.example.domain.FontCategory
import com.example.domain.UnicodeFontEngine
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.LiveKeyboardPreviewCard
import com.example.ui.components.StudioTopBar
import com.example.ui.components.UnicodeCompatibilityBanner

@Composable
fun FontLibraryScreen(
    settings: KeyboardSettings,
    favorites: List<FavoriteItem>,
    onOpenPreview: (String) -> Unit,
    onCopy: (String, String, String) -> Unit,
    onActivateOnKeyboard: (String) -> Unit,
    onToggleFavorite: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    var previewInput by remember { mutableStateOf("Every Font. Every Creation.") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FontCategory.ALL) }

    val favoriteIds = remember(favorites) {
        favorites.filter { it.itemType == "FONT" }.map { it.value }.toSet()
    }

    val filteredFonts = remember(searchQuery, selectedCategory) {
        UnicodeFontEngine.allFonts.filter { style ->
            val matchesCat = selectedCategory == FontCategory.ALL || style.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                style.name.lowercase().contains(q) ||
                style.description.lowercase().contains(q) ||
                style.category.label.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Font Library",
                subtitle = "${UnicodeFontEngine.allFonts.size} Unicode styles",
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
                        value = previewInput,
                        onValueChange = { previewInput = it },
                        label = { Text("Live Font Preview Text") },
                        placeholder = { Text("Type any text to transform...") },
                        trailingIcon = {
                            if (previewInput.isNotEmpty()) {
                                IconButton(onClick = { previewInput = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear preview text")
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("font_library_preview_input"),
                    )
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search font style name...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search fonts") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("font_library_search"),
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) },
                            )
                        }
                    }
                }

                item {
                    UnicodeCompatibilityBanner()
                }

                items(filteredFonts, key = { it.id }) { style ->
                    val sampleText = previewInput.ifBlank { "All Fonts Keys" }
                    val transformed = style.transform(sampleText)
                    val isFav = style.id in favoriteIds
                    val isActive = settings.activeFontId == style.id

                    GlassStudioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("font_card_${style.id}"),
                        accentBorder = isActive,
                        onClick = { onOpenPreview(style.id) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.name,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = style.category.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onToggleFavorite("font:${style.id}", "FONT", style.id, style.name)
                                    },
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Favorite ${style.name}",
                                        tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = { onCopy(transformed, "FONT", style.name) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy ${style.name}",
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = transformed,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onActivateOnKeyboard(style.id) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Filled.Check else Icons.Filled.Keyboard,
                                    contentDescription = "Use on keyboard",
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                                Text(if (isActive) "Active on Keyboard" else "Use on Keyboard")
                            }
                            Button(
                                onClick = { onCopy(transformed, "FONT", style.name) },
                            ) {
                                Text("Copy")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FontPreviewScreen(
    fontId: String,
    settings: KeyboardSettings,
    favorites: List<FavoriteItem>,
    onCopy: (String, String, String) -> Unit,
    onShare: (String) -> Unit,
    onSaveCreation: (String, String, String) -> Unit,
    onActivateOnKeyboard: (String) -> Unit,
    onToggleFavorite: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    val style = remember(fontId) { UnicodeFontEngine.findById(fontId) }
    var customInput by remember { mutableStateOf("ALL FONTS KEYS · Decan Konnect") }
    val transformed = style.transform(customInput.ifBlank { "All Fonts Keys" })
    val isFav = favorites.any { it.id == "font:${style.id}" }
    val charMap = remember(fontId) { UnicodeFontEngine.getCharacterMap(fontId) }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = style.name,
                subtitle = style.category.label,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onToggleFavorite("font:${style.id}", "FONT", style.id, style.name) },
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Toggle favorite",
                            tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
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
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    label = { Text("Type to Transform") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("font_preview_input"),
                )

                GlassStudioCard(accentBorder = true) {
                    Text("Live Unicode Output", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(transformed, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(style.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onCopy(transformed, "FONT", style.name) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("font_preview_copy"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy")
                    }
                    OutlinedButton(
                        onClick = { onShare(transformed) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onActivateOnKeyboard(style.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("font_preview_activate"),
                    ) {
                        Icon(Icons.Filled.Keyboard, contentDescription = "Activate on keyboard")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use on Keyboard")
                    }
                    OutlinedButton(
                        onClick = { onSaveCreation("${style.name} Sample", transformed, "Styled Font") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save creation")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save")
                    }
                }

                UnicodeCompatibilityBanner(customNote = style.compatibilityNote)

                Text("Keyboard Keycap Preview", style = MaterialTheme.typography.titleMedium)
                LiveKeyboardPreviewCard(settings = settings, previewFontId = style.id)

                Text("Full Character Map", style = MaterialTheme.typography.titleMedium)
                val rows = charMap.chunked(6)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            row.forEach { (plain, styled) ->
                                Surface(
                                    onClick = { onCopy(styled, "SYMBOL", "${style.name} $plain") },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    ) {
                                        Text(styled, style = MaterialTheme.typography.titleMedium)
                                        Text(plain, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            repeat(6 - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
