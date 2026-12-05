package io.github.nagornuk2004.tasky.data.model

import androidx.annotation.StringRes
import io.github.nagornuk2004.tasky.R
import java.time.LocalDate
import java.time.LocalDateTime

enum class Due(@StringRes val labelRes: Int) {
    TODAY(R.string.due_today),
    TOMORROW(R.string.due_tomorrow);

    companion object {
        fun getTime(dueTime: Due): LocalDateTime {
            return when (dueTime) {
                TODAY -> LocalDate.now().atStartOfDay()
                TOMORROW -> LocalDate.now().atStartOfDay().plusDays(1)
            }
        }
    }
}
