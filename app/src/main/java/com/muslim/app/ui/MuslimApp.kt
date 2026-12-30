package com.muslim.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.muslim.app.notifications.AutomationScheduler
import com.muslim.app.notifications.CalendarEventReminderScheduler
import com.muslim.app.notifications.FocusCompletion
import com.muslim.app.notifications.HabitReminderScheduler
import com.muslim.app.notifications.NotificationSettingsStore
import com.muslim.app.notifications.OverdueTasksWorker
import com.muslim.app.notifications.PrayerReminderScheduler
import com.muslim.app.notifications.TaskReminderScheduler
import com.muslim.app.ui.screens.AssistantScreen
import com.muslim.app.ui.screens.AutomationsScreen
import com.muslim.app.ui.screens.CommunicationsScreen
import com.muslim.app.ui.screens.FocusScreen
import com.muslim.app.ui.screens.HomeScreen
import com.muslim.app.ui.screens.InboxScreen
import com.muslim.app.ui.screens.IslamicLifeScreen
import com.muslim.app.ui.screens.MoreScreen
import com.muslim.app.ui.screens.OperatorScreen
import com.muslim.app.ui.screens.PlannerScreen
import com.muslim.app.ui.screens.SettingsScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private data class BottomDestination(
    val route: String,
    val ar: String,
    val en: String,
    val icon: ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination("home", "الرئيسية", "Home", Icons.Outlined.Home),
    BottomDestination("planner", "المخطط", "Planner", Icons.Outlined.CalendarMonth),
    BottomDestination("focus", "التركيز", "Focus", Icons.Outlined.CenterFocusStrong),
    BottomDestination("assistant", "المساعد", "Assistant", Icons.Outlined.AutoAwesome),
    BottomDestination("more", "المزيد", "More", Icons.Outlined.GridView)
)

@Composable
fun MuslimApp(viewModel: MuslimViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val events by viewModel.events.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val rules by viewModel.automationRules.collectAsState()
    val sharedRoute by viewModel.sharedRoute.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val operatorMessage by viewModel.operatorMessage.collectAsState()
    val arabic = settings.language == "ar"
    val nav = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    // Keep receivers/workers in sync with user data and settings.
    LaunchedEffect(settings.taskNotificationsEnabled, settings.focusNotificationsEnabled,
        settings.automationNotificationsEnabled, settings.habitNotificationsEnabled,
        settings.quietHoursEnabled, settings.quietStart, settings.quietEnd, settings.language) {
        NotificationSettingsStore.write(context, settings)
    }
    LaunchedEffect(settings.prayerNotificationsEnabled, settings.prayerCity, settings.prayerMethod, settings.language) {
        if (settings.prayerNotificationsEnabled) {
            PrayerReminderScheduler.schedule(context, settings.prayerCity, settings.prayerMethod, arabic)
        } else {
            PrayerReminderScheduler.cancel(context)
        }
    }
    LaunchedEffect(tasks, arabic) {
        TaskReminderScheduler.schedule(context, tasks, arabic)
    }
    LaunchedEffect(events, arabic) {
        CalendarEventReminderScheduler.schedule(context, events, arabic)
    }
    LaunchedEffect(habits, arabic) {
        HabitReminderScheduler.schedule(context, habits, arabic)
    }
    LaunchedEffect(rules) {
        AutomationScheduler.sync(context, rules)
    }
    LaunchedEffect(Unit) {
        val work = PeriodicWorkRequestBuilder<OverdueTasksWorker>(1, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "muslim_overdue_tasks", ExistingPeriodicWorkPolicy.KEEP, work
        )
        FocusCompletion.completeIfNeeded(context)
    }
    LifecycleResumeEffect(Unit) {
        CoroutineScope(Dispatchers.Main.immediate).launch { FocusCompletion.completeIfNeeded(context) }
        onPauseOrDispose { }
    }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeUiMessage()
        }
    }
    LaunchedEffect(operatorMessage) {
        operatorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeOperatorMessage()
        }
    }
    LaunchedEffect(sharedRoute) {
        sharedRoute?.let { route ->
            viewModel.consumeSharedRoute()
            nav.navigate(route) { launchSingleTop = true }
        }
    }

    val backStackEntry by nav.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: "home"
    val showBottomBar = bottomDestinations.any { it.route == route }

    fun navigateTop(routeToOpen: String) {
        nav.navigate(routeToOpen) {
            popUpTo("home") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomDestinations.forEach { item ->
                            NavigationBarItem(
                                selected = route == item.route,
                                onClick = { navigateTop(item.route) },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(if (arabic) item.ar else item.en, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier.padding(padding)
            ) {
                composable("home") {
                    HomeScreen(viewModel, settings, arabic) { target -> navigateTop(target) }
                }
                composable("planner") {
                    PlannerScreen(viewModel, arabic)
                }
                composable("focus") {
                    FocusScreen(viewModel, arabic)
                }
                composable("assistant") {
                    AssistantScreen(viewModel, settings, arabic)
                }
                composable("more") {
                    MoreScreen(viewModel, settings, arabic) { target -> nav.navigate(target) { launchSingleTop = true } }
                }
                composable("islamic") {
                    IslamicLifeScreen(viewModel, settings, arabic) { nav.popBackStack() }
                }
                composable("inbox") {
                    InboxScreen(viewModel, settings, arabic) { nav.popBackStack() }
                }
                composable("communications") {
                    CommunicationsScreen(viewModel, arabic) { nav.popBackStack() }
                }
                composable("automations") {
                    AutomationsScreen(viewModel, arabic) { nav.popBackStack() }
                }
                composable("operator") {
                    OperatorScreen(viewModel, arabic) { nav.popBackStack() }
                }
                composable("settings") {
                    SettingsScreen(viewModel, settings, arabic) { nav.popBackStack() }
                }
            }
        }
    }
}
