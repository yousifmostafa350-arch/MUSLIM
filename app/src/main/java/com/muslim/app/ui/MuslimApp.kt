package com.muslim.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.muslim.app.focus.FocusReminderWorker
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
import com.muslim.app.ui.theme.AuroraBackground
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.MuslimSplash
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private data class BottomDestination(
    val route: String,
    val ar: String,
    val en: String,
    val icon: ImageVector,
    val activeIcon: ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination("home", "الرئيسية", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    BottomDestination("planner", "المخطط", "Planner", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    BottomDestination("focus", "التركيز", "Focus", Icons.Outlined.CenterFocusStrong, Icons.Filled.CenterFocusStrong),
    BottomDestination("assistant", "المساعد", "Assistant", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
    BottomDestination("more", "المزيد", "More", Icons.Outlined.GridView, Icons.Filled.GridView)
)

@Composable
private fun MuslimBottomBar(route: String, arabic: Boolean, onNavigate: (String) -> Unit) {
    val p = LocalMuslimPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 22.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = p.violet.copy(alpha = 0.65f),
                    spotColor = p.blue.copy(alpha = 0.5f)
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            p.navBackground.copy(alpha = if (p.isDark) 0.96f else 0.97f),
                            p.navBackground.copy(alpha = if (p.isDark) 0.90f else 0.94f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (p.isDark) 0.30f else 0.95f),
                            p.navBorder.copy(alpha = 0.45f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomDestinations.forEach { item ->
                val selected = route == item.route
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = tween(240),
                    label = "navIconScale"
                )
                val labelColor by animateColorAsState(
                    targetValue = when {
                        selected && p.isDark -> Color.White
                        selected -> p.violet
                        else -> p.navInactive
                    },
                    animationSpec = tween(240),
                    label = "navLabel"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate(item.route) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .width(if (selected) 52.dp else 40.dp)
                            .then(
                                if (selected) {
                                    Modifier
                                        .shadow(
                                            elevation = 8.dp,
                                            shape = RoundedCornerShape(50),
                                            ambientColor = p.violet.copy(alpha = 0.7f),
                                            spotColor = p.blue.copy(alpha = 0.5f)
                                        )
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(p.violet, p.blue)))
                                        .border(
                                            1.dp,
                                            Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.05f))
                                            ),
                                            RoundedCornerShape(50)
                                        )
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.activeIcon else item.icon,
                            contentDescription = if (arabic) item.ar else item.en,
                            tint = if (selected) Color.White else p.navInactive,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(iconScale)
                        )
                    }
                    Text(
                        text = if (arabic) item.ar else item.en,
                        color = labelColor,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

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
    var showSplash by rememberSaveable { mutableStateOf(true) }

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
        val focusReminder = PeriodicWorkRequestBuilder<FocusReminderWorker>(2, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "muslim_focus_motivation", ExistingPeriodicWorkPolicy.KEEP, focusReminder
        )
        FocusCompletion.completeIfNeeded(context)
        viewModel.onAppForeground()
    }
    LifecycleResumeEffect(Unit) {
        CoroutineScope(Dispatchers.Main.immediate).launch { FocusCompletion.completeIfNeeded(context) }
        viewModel.onAppForeground()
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
        AuroraBackground {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        MuslimBottomBar(route = route, arabic = arabic) { navigateTop(it) }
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
            if (showSplash) {
                Box(Modifier.fillMaxSize().alpha(1f)) {
                    MuslimSplash(arabic = arabic) { showSplash = false }
                }
            }
        }
    }
}
