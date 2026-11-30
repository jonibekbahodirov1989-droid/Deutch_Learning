package com.azim.deutsch.data

import android.content.Context
import androidx.room.Room
import com.azim.deutsch.data.db.AppDatabase

/** Very small manual dependency container (no DI framework needed for a single-user app). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase =
        Room.databaseBuilder(appContext, AppDatabase::class.java, "deutsch.db").build()

    val content = ContentRepository(appContext)
    val progress = ProgressRepository(database)
    val settings = SettingsRepository(appContext)
}
