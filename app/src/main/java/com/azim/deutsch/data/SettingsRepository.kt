package com.azim.deutsch.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) {
    LIGHT("Light"), DARK("Dark"), SEPIA("Sepia"), SYSTEM("System");

    fun isDark(systemDark: Boolean) = when (this) {
        DARK -> true
        SYSTEM -> systemDark
        LIGHT, SEPIA -> false
    }
}

enum class FontSize(val label: String, val scale: Float) {
    NORMAL("Normal", 1.0f), LARGE("Large", 1.15f), EXTRA_LARGE("Extra Large", 1.3f)
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSize: FontSize = FontSize.NORMAL,
)

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val fontKey = stringPreferencesKey("font_size")

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = p[themeKey]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            fontSize = p[fontKey]?.let { runCatching { FontSize.valueOf(it) }.getOrNull() } ?: FontSize.NORMAL,
        )
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setFontSize(size: FontSize) {
        context.dataStore.edit { it[fontKey] = size.name }
    }
}
