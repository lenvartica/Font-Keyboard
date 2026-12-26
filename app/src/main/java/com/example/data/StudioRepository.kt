package com.example.data

import com.example.data.local.ClipboardDao
import com.example.data.local.ClipboardEntry
import com.example.data.local.FavoriteItem
import com.example.data.local.FavoriteItemDao
import com.example.data.local.RecentUsageDao
import com.example.data.local.RecentUsageItem
import com.example.data.local.SavedCreation
import com.example.data.local.SavedCreationDao
import kotlinx.coroutines.flow.Flow

class StudioRepository(
    private val clipboardDao: ClipboardDao,
    private val savedCreationDao: SavedCreationDao,
    private val favoriteItemDao: FavoriteItemDao,
    private val recentUsageDao: RecentUsageDao,
) {
    val clipboardEntries: Flow<List<ClipboardEntry>> = clipboardDao.observeAll()
    val savedCreations: Flow<List<SavedCreation>> = savedCreationDao.observeAll()
    val favorites: Flow<List<FavoriteItem>> = favoriteItemDao.observeAll()
    val recentUsage: Flow<List<RecentUsageItem>> = recentUsageDao.observeRecent()

    suspend fun recordCopy(content: String, itemType: String, label: String = "") {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        val existing = clipboardDao.findByContent(trimmed)
        if (existing != null) {
            clipboardDao.insert(
                existing.copy(
                    itemType = itemType,
                    label = label.ifBlank { existing.label },
                    createdAt = System.currentTimeMillis(),
                )
            )
        } else {
            clipboardDao.insert(
                ClipboardEntry(
                    content = trimmed,
                    itemType = itemType,
                    label = label,
                )
            )
        }
    }

    suspend fun getRecentClipboard(limit: Int = 25): List<ClipboardEntry> =
        clipboardDao.getRecent(limit)

    suspend fun toggleClipboardPin(id: Long, currentPinned: Boolean) {
        clipboardDao.setPinned(id, !currentPinned)
    }

    suspend fun renameClipboard(id: Long, newLabel: String) {
        clipboardDao.rename(id, newLabel.trim())
    }

    suspend fun deleteClipboard(id: Long) {
        clipboardDao.deleteById(id)
    }

    suspend fun clearUnpinnedClipboard() {
        clipboardDao.clearUnpinned()
    }

    suspend fun clearAllClipboard() {
        clipboardDao.clearAll()
    }

    suspend fun saveCreation(title: String, content: String, category: String, isFavorite: Boolean = false) {
        if (content.isBlank()) return
        savedCreationDao.insert(
            SavedCreation(
                title = title.ifBlank { "Untitled Creation" },
                content = content,
                category = category,
                isFavorite = isFavorite,
            )
        )
    }

    suspend fun getRecentCreations(limit: Int = 20): List<SavedCreation> =
        savedCreationDao.getRecent(limit)

    suspend fun renameCreation(id: Long, title: String) {
        savedCreationDao.rename(id, title.trim().ifBlank { "Untitled Creation" })
    }

    suspend fun toggleCreationFavorite(id: Long, currentFav: Boolean) {
        savedCreationDao.setFavorite(id, !currentFav)
    }

    suspend fun deleteCreation(id: Long) {
        savedCreationDao.deleteById(id)
    }

    suspend fun toggleFavoriteItem(id: String, itemType: String, value: String, title: String) {
        if (favoriteItemDao.exists(id)) {
            favoriteItemDao.deleteById(id)
        } else {
            favoriteItemDao.insert(
                FavoriteItem(
                    id = id,
                    itemType = itemType,
                    value = value,
                    title = title,
                )
            )
        }
    }

    suspend fun removeFavoriteById(id: String) {
        favoriteItemDao.deleteById(id)
    }

    suspend fun recordRecent(id: String, itemType: String, value: String, title: String) {
        recentUsageDao.upsert(
            RecentUsageItem(
                id = id,
                itemType = itemType,
                value = value,
                title = title,
                usedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun getRecentByType(type: String, limit: Int = 12): List<RecentUsageItem> =
        recentUsageDao.getRecentByType(type, limit)
}
