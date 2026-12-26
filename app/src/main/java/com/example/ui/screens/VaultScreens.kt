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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.SavedCreation
import com.example.domain.UnicodeFontEngine
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.StudioTopBar

@Composable
fun ClipboardManagerScreen(
    entries: List<ClipboardEntry>,
    onSyncSystemClipboard: () -> Unit,
    onCopy: (String, String, String) -> Unit,
    onTogglePin: (Long, Boolean) -> Unit,
    onRename: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onClearUnpinned: () -> Unit,
    onOpenInStudio: (String) -> Unit,
    onBack: () -> Unit,
) {
    var filter by remember { mutableStateOf("ALL") }
    var search by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<ClipboardEntry?>(null) }
    var renameInput by remember { mutableStateOf("") }

    val filtered = remember(entries, filter, search) {
        val q = search.trim().lowercase()
        entries.filter { entry ->
            val matchType = when (filter) {
                "PINNED" -> entry.isPinned
                "ALL" -> true
                else -> entry.itemType == filter
            }
            val matchQ = q.isEmpty() || entry.content.lowercase().contains(q) || entry.label.lowercase().contains(q)
            matchType && matchQ
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Clip Label") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("Label") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRename(target.id, renameInput)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Clipboard Manager",
                subtitle = "Stored privately on this device",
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
                    GlassStudioCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Private clipboard", tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "Clipboard clips stay strictly on your device. Password fields are never captured.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSyncSystemClipboard,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clipboard_sync_button"),
                            ) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = "Import clip")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import System Clip")
                            }
                            OutlinedButton(onClick = onClearUnpinned) {
                                Text("Clear Unpinned")
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search copied text, fonts, symbols...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search clipboard") },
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
                        listOf("ALL" to "All", "PINNED" to "Pinned", "FONT" to "Fonts", "SYMBOL" to "Symbols", "ART" to "Text Art", "TEXT" to "Text").forEach { (key, label) ->
                            FilterChip(
                                selected = filter == key,
                                onClick = { filter = key },
                                label = { Text(label) },
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        GlassStudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    Icons.Filled.ContentPaste,
                                    contentDescription = "Empty clipboard",
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No clipboard entries yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Copy any styled font, symbol, or creation — it appears here and inside the keyboard's 📋 Clipboard drawer.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        GlassStudioCard(accentBorder = entry.isPinned) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = (if (entry.isPinned) "Pinned · " else "") + entry.label.ifBlank { entry.itemType },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Row {
                                    IconButton(onClick = { onTogglePin(entry.id, entry.isPinned) }) {
                                        Icon(
                                            imageVector = if (entry.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = "Pin clip",
                                        )
                                    }
                                    IconButton(onClick = {
                                        renameInput = entry.label
                                        renameTarget = entry
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Rename clip")
                                    }
                                    IconButton(onClick = { onDelete(entry.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete clip")
                                    }
                                }
                            }
                            Text(entry.content, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onCopy(entry.content, entry.itemType, entry.label) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                OutlinedButton(
                                    onClick = { onOpenInStudio(entry.content) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Reuse in Studio")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedCreationsScreen(
    creations: List<SavedCreation>,
    onCopy: (String, String, String) -> Unit,
    onShare: (String) -> Unit,
    onRename: (Long, String) -> Unit,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onOpenInStudio: (String) -> Unit,
    onBack: () -> Unit,
) {
    var renameTarget by remember { mutableStateOf<SavedCreation?>(null) }
    var renameText by remember { mutableStateOf("") }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Creation") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Title") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRename(target.id, renameText)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Saved Creations",
                subtitle = "${creations.size} local creations",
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
                if (creations.isEmpty()) {
                    item {
                        GlassStudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = "No creations", modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No Saved Creations Yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Design something in the Text Art Studio or Symbols Library and tap Save to access it directly from your keyboard.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(creations, key = { it.id }) { item ->
                        GlassStudioCard(accentBorder = item.isFavorite) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                                    Text(item.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Row {
                                    IconButton(onClick = { onToggleFavorite(item.id, item.isFavorite) }) {
                                        Icon(
                                            imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Favorite creation",
                                            tint = if (item.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = {
                                        renameText = item.title
                                        renameTarget = item
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Rename")
                                    }
                                    IconButton(onClick = { onDelete(item.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.content, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onCopy(item.content, "ART", item.title) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Copy")
                                }
                                OutlinedButton(
                                    onClick = { onOpenInStudio(item.content) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Remix")
                                }
                                IconButton(onClick = { onShare(item.content) }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    savedCreations: List<SavedCreation>,
    onCopy: (String, String, String) -> Unit,
    onOpenFontPreview: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onUnfavoriteCreation: (Long, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val favCreations = remember(savedCreations) { savedCreations.filter { it.isFavorite } }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Favorites",
                subtitle = "Pinned fonts, symbols & creations",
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
                if (favorites.isEmpty() && favCreations.isEmpty()) {
                    item {
                        GlassStudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Empty favorites", modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No Favorites Yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Tap the heart icon on any Font Style, Symbol, Emoji, or Saved Creation to pin it here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(favorites, key = { it.id }) { fav ->
                        GlassStudioCard(
                            onClick = {
                                if (fav.itemType == "FONT") onOpenFontPreview(fav.value)
                                else onCopy(fav.value, fav.itemType, fav.title)
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${fav.itemType} · ${fav.title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (fav.itemType == "FONT") UnicodeFontEngine.findById(fav.value).sample else fav.value,
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                Row {
                                    IconButton(onClick = {
                                        val copyVal = if (fav.itemType == "FONT") UnicodeFontEngine.findById(fav.value).sample else fav.value
                                        onCopy(copyVal, fav.itemType, fav.title)
                                    }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy favorite")
                                    }
                                    IconButton(onClick = { onRemoveFavorite(fav.id) }) {
                                        Icon(Icons.Filled.Favorite, contentDescription = "Remove favorite", tint = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                            }
                        }
                    }

                    items(favCreations, key = { "fc_${it.id}" }) { creation ->
                        GlassStudioCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("CREATION · ${creation.title}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                IconButton(onClick = { onUnfavoriteCreation(creation.id, creation.isFavorite) }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Unfavorite", tint = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                            Text(creation.content, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { onCopy(creation.content, "ART", creation.title) }) {
                                Text("Copy Creation")
                            }
                        }
                    }
                }
            }
        }
    }
}
