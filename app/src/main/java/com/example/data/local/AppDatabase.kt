package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "clipboard_items")
data class ClipboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val itemType: String, // "TEXT", "FONT", "SYMBOL", "ART"
    val label: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_creations")
data class SavedCreation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorite_items")
data class FavoriteItem(
    @PrimaryKey val id: String, // e.g., "font:bold_script" or "symbol:✦" or "emoji:✨"
    val itemType: String, // "FONT", "SYMBOL", "EMOJI"
    val value: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_usage")
data class RecentUsageItem(
    @PrimaryKey val id: String,
    val itemType: String, // "FONT", "SYMBOL", "EMOJI", "ART"
    val value: String,
    val title: String,
    val usedAt: Long = System.currentTimeMillis(),
)

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_items ORDER BY isPinned DESC, createdAt DESC")
    fun observeAll(): Flow<List<ClipboardEntry>>

    @Query("SELECT * FROM clipboard_items ORDER BY isPinned DESC, createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 30): List<ClipboardEntry>

    @Query("SELECT * FROM clipboard_items WHERE content = :content LIMIT 1")
    suspend fun findByContent(content: String): ClipboardEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ClipboardEntry): Long

    @Query("UPDATE clipboard_items SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("UPDATE clipboard_items SET label = :label WHERE id = :id")
    suspend fun rename(id: Long, label: String)

    @Query("DELETE FROM clipboard_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM clipboard_items WHERE isPinned = 0")
    suspend fun clearUnpinned()

    @Query("DELETE FROM clipboard_items")
    suspend fun clearAll()
}

@Dao
interface SavedCreationDao {
    @Query("SELECT * FROM saved_creations ORDER BY isFavorite DESC, updatedAt DESC")
    fun observeAll(): Flow<List<SavedCreation>>

    @Query("SELECT * FROM saved_creations ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 20): List<SavedCreation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(creation: SavedCreation): Long

    @Query("UPDATE saved_creations SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, title: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE saved_creations SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM saved_creations WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FavoriteItemDao {
    @Query("SELECT * FROM favorite_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteItem>>

    @Query("SELECT * FROM favorite_items WHERE itemType = :type ORDER BY createdAt DESC")
    suspend fun getByType(type: String): List<FavoriteItem>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_items WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteItem)

    @Query("DELETE FROM favorite_items WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RecentUsageDao {
    @Query("SELECT * FROM recent_usage ORDER BY usedAt DESC LIMIT 40")
    fun observeRecent(): Flow<List<RecentUsageItem>>

    @Query("SELECT * FROM recent_usage WHERE itemType = :type ORDER BY usedAt DESC LIMIT :limit")
    suspend fun getRecentByType(type: String, limit: Int = 15): List<RecentUsageItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecentUsageItem)

    @Query("DELETE FROM recent_usage")
    suspend fun clearAll()
}

@Database(
    entities = [
        ClipboardEntry::class,
        SavedCreation::class,
        FavoriteItem::class,
        RecentUsageItem::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clipboardDao(): ClipboardDao
    abstract fun savedCreationDao(): SavedCreationDao
    abstract fun favoriteItemDao(): FavoriteItemDao
    abstract fun recentUsageDao(): RecentUsageDao
}
