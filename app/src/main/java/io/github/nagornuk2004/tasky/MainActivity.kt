package io.github.nagornuk2004.tasky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nagornuk2004.tasky.data.TaskRepository
import io.github.nagornuk2004.tasky.data.calendar.CalendarManager
import io.github.nagornuk2004.tasky.ui.navigation.TaskyNavigator
import io.github.nagornuk2004.tasky.ui.screens.TasksViewModel
import io.github.nagornuk2004.tasky.ui.theme.TaskyTheme
import io.github.nagornuk2004.tasky.ui.theme.ThemeMode
import io.github.nagornuk2004.tasky.ui.theme.ThemePreferences
import java.io.File

class MainActivity : ComponentActivity() {

    private val calendarManager by lazy { CalendarManager(applicationContext) }

    private val tasksViewModel: TasksViewModel by viewModels {
        viewModelFactory {
            initializer {
                TasksViewModel(TaskRepository(File(filesDir, "tasks.json")), calendarManager)
            }
        }
    }

    private val themePreferences by lazy { ThemePreferences(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(themePreferences.load()) }
            TaskyTheme(themeMode = themeMode) {
                TaskyApp(
                    tasksViewModel = tasksViewModel,
                    themeMode = themeMode,
                    onThemeModeChange = {
                        themeMode = it
                        themePreferences.save(it)
                    }
                )
            }
        }
    }
}

@Composable
fun TaskyApp(
    tasksViewModel: TasksViewModel,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    TaskyNavigator(tasksViewModel, themeMode, onThemeModeChange)
}
