package io.github.nagornuk2004.tasky.ui.theme

import android.content.Context
import androidx.core.content.edit

class ThemePreferences(context: Context) {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): ThemeMode {
        val saved = preferences.getString(KEY_THEME_MODE, null) ?: return ThemeMode.SYSTEM
        return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    fun save(mode: ThemeMode) {
        preferences.edit { putString(KEY_THEME_MODE, mode.name) }
    }

    private companion object {
        const val PREFERENCES_NAME = "settings"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
