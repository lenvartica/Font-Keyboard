package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.KeyboardPreferencesStore
import com.example.data.StudioRepository
import com.example.data.local.AppDatabase

class AppContainer(application: Application) {
    val database: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "all_fonts_keys.db"
    ).build()

    val repository: StudioRepository = StudioRepository(
        clipboardDao = database.clipboardDao(),
        savedCreationDao = database.savedCreationDao(),
        favoriteItemDao = database.favoriteItemDao(),
        recentUsageDao = database.recentUsageDao(),
    )

    val preferencesStore: KeyboardPreferencesStore = KeyboardPreferencesStore(application)
}

class AllFontsKeysApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
