package io.github.nagornuk2004.tasky.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.nagornuk2004.tasky.data.SettingsRepository
import io.github.nagornuk2004.tasky.data.TaskRepository
import io.github.nagornuk2004.tasky.data.calendar.CalendarManager
import io.github.nagornuk2004.tasky.data.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

class TasksViewModel(
    private val repo: TaskRepository,
    private val calendarManager: CalendarManager,
    private val settings: SettingsRepository
) : ViewModel() {
    var tasks by mutableStateOf(emptyList<Task>())
        private set

    var deletedTask: Pair<Task, Int>? = null

    init {
        viewModelScope.launch {
            tasks = withContext(Dispatchers.IO) { repo.load() }
        }
    }

    fun createTask(task: Task) {
        if (settings.pushToCalendar && task.due != null) pushToCalendar(task)
        tasks = tasks + task
        persist()
    }

    fun deleteTask(uuid: UUID, showSnackbar: () -> Unit) {
        tasks = tasks.filter {
            if (it.id != uuid) true
            else {
                deletedTask = Pair(it, tasks.indexOf(it))
                false
            }
        }
        persist()
        showSnackbar()
    }

    fun restoreDeletedTask() {
        val [task, index] = deletedTask!!
        tasks = tasks.toMutableList().apply {
            add(index, task)
        }
        persist()
    }

    fun updateTask(task: Task) {
        if (settings.pushToCalendar && task.due != null) pushToCalendar(task)
        tasks = tasks.map { if (it.id == task.id) task else it }
        persist()
    }

    private val ioDispatcher = Dispatchers.IO.limitedParallelism(1)

    private fun persist() {
        val snapshot = tasks
        viewModelScope.launch(ioDispatcher) { repo.save(snapshot) }
    }

    private fun pushToCalendar(task: Task) {
        val localMiddayMillis = task.due!!
            .atTime(LocalTime.NOON)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        calendarManager.insertEvent(task.name, task.description, localMiddayMillis)
    }
}
