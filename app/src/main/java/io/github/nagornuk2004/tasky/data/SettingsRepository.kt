package io.github.nagornuk2004.tasky.data

import android.content.Context
import androidx.core.content.edit
import io.github.nagornuk2004.tasky.ui.theme.ThemeMode

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val saved = prefs.getString(KEY_THEME_MODE, null)
            return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        }
        set(value) {
            prefs.edit { putString(KEY_THEME_MODE, value.name) }
        }

    var pushToCalendar: Boolean
        get() = prefs.getBoolean(KEY_PUSH_TO_CALENDAR, false)
        set(value) {
            prefs.edit { putBoolean(KEY_PUSH_TO_CALENDAR, value) }
        }

    private companion object {
        const val PREFERENCES_NAME = "settings"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_PUSH_TO_CALENDAR = "push_to_calendar"
    }
}