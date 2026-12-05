package io.github.nagornuk2004.tasky.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CenterAlignedTopAppBar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.nagornuk2004.tasky.R
import io.github.nagornuk2004.tasky.data.model.Due
import io.github.nagornuk2004.tasky.data.model.Priority
import io.github.nagornuk2004.tasky.data.model.Task
import io.github.nagornuk2004.tasky.ui.components.FilterOption
import io.github.nagornuk2004.tasky.ui.components.TaskListItem
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(
    tasksViewModel: TasksViewModel,
    navigateToForm: (Task?) -> Unit,
    navigateToPreferences: () -> Unit
) {
    val searchFieldState = rememberTextFieldState("")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val completedMessage = stringResource(R.string.tasks_marked_completed)
    val undoLabel = stringResource(R.string.action_undo)
    var priorityFilter by remember { mutableStateOf<Priority?>(null) }
    var dueFilter by remember { mutableStateOf<Due?>(null) }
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
                            label = { Text(stringResource(R.string.tasks_search_label)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp)
                        )
                    },
                    actions = {
                        IconButton(onClick = navigateToPreferences) {
                            Icon(
                                painter = painterResource(R.drawable.ic_settings),
                                contentDescription = stringResource(R.string.preferences_title)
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
                        labelRes = R.string.tasks_filter_priority,
                        options = Priority.entries,
                        selected = priorityFilter,
                        onSelected = { priorityFilter = it },
                        optionLabelRes = { it.labelRes }
                    )
                    FilterOption(
                        labelRes = R.string.tasks_filter_due,
                        options = Due.entries,
                        selected = dueFilter,
                        onSelected = { dueFilter = it },
                        optionLabelRes = { it.labelRes }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton({ navigateToForm(null) }) {
                Icon(
                    painterResource(R.drawable.ic_create_item),
                    contentDescription = stringResource(R.string.tasks_create)
                )
            }
        }
    ) { innerPadding ->
        val searchedTasks = tasksViewModel.tasks.filter {
            it.name.contains(searchFieldState.text, ignoreCase = true) ||
                    it.description.contains(searchFieldState.text, ignoreCase = true)
        }
        val filteredTasks = searchedTasks.filter {
            (priorityFilter == null || it.priority == priorityFilter) &&
                    (dueFilter == null || it.due?.atStartOfDay() == Due.getTime(dueFilter!!))
        }
        if (tasksViewModel.tasks.isNotEmpty())
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(count = filteredTasks.size) {
                    val task = filteredTasks[it]
                    TaskListItem(
                        task = task,
                        markTaskAsDone = {
                            tasksViewModel.deleteTask(task.id) {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState
                                        .showSnackbar(
                                            message = completedMessage,
                                            actionLabel = undoLabel,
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
                            }
                        },
                        modifyTask = { navigateToForm(task) }
                    )
                }
            }
        else
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                Text(
                    text = stringResource(R.string.tasks_empty_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(4.dp)
                )
                Text(stringResource(R.string.tasks_empty_hint))
            }
    }
}