package io.github.nagornuk2004.tasky.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.nagornuk2004.tasky.R
import io.github.nagornuk2004.tasky.ui.theme.ThemeMode

@Composable
fun PreferencesScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    pushToCalendar: Boolean,
    onPushToCalendarChange: () -> Unit,
    navigateToTasks: () -> Unit
) {
    val context = LocalContext.current

    val calendarPermissions = arrayOf(
        Manifest.permission.READ_CALENDAR,
        Manifest.permission.WRITE_CALENDAR
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) onPushToCalendarChange()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.preferences_title)) },
                navigationIcon = {
                    IconButton(onClick = navigateToTasks) {
                        Icon(
                            painterResource(R.drawable.ic_back),
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.preferences_theme),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            ThemeMode.entries.forEach { mode ->
                ListItem(
                    trailingContent = {
                        RadioButton(
                            selected = mode == themeMode,
                            onClick = null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == themeMode,
                            onClick = { onThemeModeChange(mode) }
                        )
                ) {
                    Text(stringResource(mode.labelRes))
                }
            }

            Text(
                text = stringResource(R.string.preferences_export),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Column {
                ListItem(
                    trailingContent = {
                        Switch(
                            checked = pushToCalendar,
                            onCheckedChange = null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = pushToCalendar,
                            onClick = {
                                val granted = calendarPermissions.all {
                                    context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
                                }
                                if (pushToCalendar || granted) {
                                    // Toggle if turning off or have permission
                                    onPushToCalendarChange()
                                } else {
                                    permissionLauncher.launch(calendarPermissions)
                                }
                            }
                        )
                ) {
                    Text(stringResource(R.string.preferences_push_to_calendar))
                }
            }
        }
    }
}
