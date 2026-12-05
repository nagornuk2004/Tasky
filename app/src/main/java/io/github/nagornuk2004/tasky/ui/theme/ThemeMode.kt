package io.github.nagornuk2004.tasky.ui.theme

import androidx.annotation.StringRes
import io.github.nagornuk2004.tasky.R

enum class ThemeMode(@StringRes val labelRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}
