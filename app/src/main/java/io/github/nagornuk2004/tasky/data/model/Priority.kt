package io.github.nagornuk2004.tasky.data.model

import androidx.annotation.StringRes
import io.github.nagornuk2004.tasky.R

enum class Priority(@StringRes val labelRes: Int) {
    LOW(R.string.priority_low),
    MEDIUM(R.string.priority_medium),
    HIGH(R.string.priority_high)
}
