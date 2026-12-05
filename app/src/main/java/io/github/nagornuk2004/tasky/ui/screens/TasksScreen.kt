package io.github.nagornuk2004.tasky.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.nagornuk2004.tasky.R
import io.github.nagornuk2004.tasky.data.model.Due
import io.github.nagornuk2004.tasky.data.model.Priority
import io.github.nagornuk2004.tasky.data.model.Task
import io.github.nagornuk2004.tasky.ui.components.FilterOption
import io.github.nagornuk2004.tasky.ui.components.TaskListItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasksViewModel: TasksViewModel,
    navigateToForm: (Task?) -> Unit,
    navigateToPreferences: () -> Unit
) {
    val searchFieldState = rememberTextFieldState("")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var priorityFilter by remember { mutableStateOf<String?>(null) }
    var dueFilter by remember { mutableStateOf<String?>(null) }
    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        TextField(
                            state = searchFieldState,
                            label = { Text("Search") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp)
                        )
                    },
                    actions = {
                        IconButton(onClick = navigateToPreferences) {
                            Icon(
                                painter = painterResource(R.drawable.ic_settings),
                                contentDescription = "Preferences"
                            )
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 6.dp, end = 6.dp)
                ) {
                    FilterOption(
                        "Priority",
                        Priority.entries.map { it.label },
                        priorityFilter,
                        onSelected = { priorityFilter = it }
                    )
                    FilterOption(
                        "Due",
                        Due.entries.map { it.label },
                        dueFilter,
                        onSelected = { dueFilter = it }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton({ navigateToForm(null) }) {
                Icon(painterResource(R.drawable.ic_create_item), "Create Task")
            }
        }
    ) { innerPadding ->
        val searchedTasks = tasksViewModel.tasks.filter {
            it.name.contains(searchFieldState.text, ignoreCase = true) ||
                    it.description.contains(searchFieldState.text, ignoreCase = true)
        }
        val filteredTasks = searchedTasks.filter {
            (priorityFilter == null || it.priority?.label == priorityFilter) &&
                    (dueFilter == null || it.due?.atStartOfDay() == Due.getTime(
                        Due.fromString(
                            dueFilter!!
                        )
                    ))
        }
        if (tasksViewModel.tasks.isNotEmpty())
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(count = filteredTasks.size) {
                    val task = filteredTasks[it]
                    TaskListItem(
                        task = task,
                        markTaskAsDone = {
                            tasksViewModel.deleteTask(task.id, {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState
                                        .showSnackbar(
                                            message = "Task marked as completed.",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                    when (result) {
                                        SnackbarResult.ActionPerformed -> {
                                            tasksViewModel.restoreDeletedTask()
                                        }

                                        SnackbarResult.Dismissed -> {

                                        }
                                    }
                                }
                            })
                        },
                        modifyTask = { navigateToForm(task) }
                    )
                }
            }
        else
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(innerPadding).fillMaxSize()
            ) {
                Text("No tasks", fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                Text("Press '+' button to create a new task")
            }
    }
}