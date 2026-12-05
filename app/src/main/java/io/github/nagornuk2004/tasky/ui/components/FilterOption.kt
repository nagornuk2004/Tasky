package io.github.nagornuk2004.tasky.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.nagornuk2004.tasky.R

@Composable
fun <T> FilterOption(
    @StringRes labelRes: Int,
    options: List<T>,
    selected: T?,
    onSelected: (T?) -> Unit,
    optionLabelRes: (T) -> Int
) {
    var expanded by remember { mutableStateOf(false) }
    val label = stringResource(labelRes)
    val selectedLabel = if (selected == null) {
        label
    } else {
        stringResource(optionLabelRes(selected))
    }

    Box(modifier = Modifier.padding(4.dp)) {
        OutlinedButton(onClick = { expanded = !expanded }) {
            Text(selectedLabel)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_none)) },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(optionLabelRes(option))) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
