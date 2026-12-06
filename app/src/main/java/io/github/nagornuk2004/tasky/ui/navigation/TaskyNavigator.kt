package io.github.nagornuk2004.tasky.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.nagornuk2004.tasky.data.model.Task
import io.github.nagornuk2004.tasky.ui.screens.FormScreen
import io.github.nagornuk2004.tasky.ui.screens.PreferencesScreen
import io.github.nagornuk2004.tasky.ui.screens.TasksScreen
import io.github.nagornuk2004.tasky.ui.screens.TasksViewModel
import io.github.nagornuk2004.tasky.ui.theme.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
object Tasks

@Serializable
object Form

@Serializable
object Preferences

@Composable
fun TaskyNavigator(
    tasksViewModel: TasksViewModel,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    pushToCalendar: Boolean,
    onPushToCalendarChange: () -> Unit
) {
    val navController = rememberNavController()
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    NavHost(
        navController = navController,
        startDestination = Tasks,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        predictivePopEnterTransition = { EnterTransition.None },
        predictivePopExitTransition = {
            slideOutOfContainer(
                animationSpec = tween(300),
                towards = AnimatedContentTransitionScope.SlideDirection.Right
            )
        }
    ) {
        composable<Tasks> {
            TasksScreen(
                tasksViewModel = tasksViewModel,
                navigateToForm = {
                    selectedTask = it
                    navController.navigate(Form)
                },
                navigateToPreferences = {
                    navController.navigate(Preferences)
                }
            )
        }
        composable<Form>(
            enterTransition = {
                slideIntoContainer(
                    animationSpec = tween(300),
                    towards = AnimatedContentTransitionScope.SlideDirection.Left
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    animationSpec = tween(300),
                    towards = AnimatedContentTransitionScope.SlideDirection.Right
                )
            }
        ) {
            FormScreen(tasksViewModel, selectedTask) {
                selectedTask = null
                navController.popBackStack()
            }
        }
        composable<Preferences>(
            enterTransition = {
                slideIntoContainer(
                    animationSpec = tween(300),
                    towards = AnimatedContentTransitionScope.SlideDirection.Left
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    animationSpec = tween(300),
                    towards = AnimatedContentTransitionScope.SlideDirection.Right
                )
            }
        ) {
            PreferencesScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                pushToCalendar = pushToCalendar,
                onPushToCalendarChange = onPushToCalendarChange,
                navigateToTasks = { navController.popBackStack() }
            )
        }
    }
}