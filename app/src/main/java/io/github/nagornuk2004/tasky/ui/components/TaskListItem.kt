package io.github.nagornuk2004.tasky.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.nagornuk2004.tasky.R
import io.github.nagornuk2004.tasky.data.model.Task
import java.time.format.DateTimeFormatter
import java.util.UUID

private val dueFormatter = DateTimeFormatter.ofPattern("d MMM")

@Composable
fun TaskListItem(task: Task, markTaskAsDone: (UUID) -> Unit, modifyTask: (Task) -> Unit) {
    val priority = task.priority
    val due = task.due
    val priorityLabel = if (priority == null) null else stringResource(priority.labelRes)
    val dueLabel = if (due == null) {
        null
    } else {
        stringResource(R.string.task_due, due.format(dueFormatter))
    }

    ListItem(
        overlineContent = {
            SpacedRow(task.tag, priorityLabel)
        },
        supportingContent = {
            SpacedRow(task.description, dueLabel)
        },
        trailingContent = {
            IconButton(onClick = { markTaskAsDone(task.id) }) {
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.task_mark_done)
                )
            }
        },
        modifier = Modifier.clickable { modifyTask(task) }
    ) {
        Text(task.name)
    }
}

@Composable
private fun SpacedRow(start: String, end: String?) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
            Text(start)
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
            Text(end ?: "")
        }
    }
}
