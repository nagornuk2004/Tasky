package io.github.nagornuk2004.tasky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nagornuk2004.tasky.data.TaskRepository
import io.github.nagornuk2004.tasky.ui.navigation.TaskyNavigator
import io.github.nagornuk2004.tasky.ui.screens.TasksViewModel
import io.github.nagornuk2004.tasky.ui.theme.TaskyTheme
import java.io.File

class MainActivity : ComponentActivity() {

    private val tasksViewModel: TasksViewModel by viewModels {
        viewModelFactory {
            initializer {
                TasksViewModel(TaskRepository(File(filesDir, "tasks.json")))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskyTheme {
                TaskyApp(tasksViewModel)
            }
        }
    }
}

@Composable
fun TaskyApp(tasksViewModel: TasksViewModel) {
    TaskyNavigator(tasksViewModel)
}
