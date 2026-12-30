package com.muslim.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.compose.*
import com.muslim.app.ui.screens.*

private data class Destination(val route:String,val ar:String,val en:String,val icon:androidx.compose.ui.graphics.vector.ImageVector)
private val destinations = listOf(
    Destination("home","الرئيسية","Home",Icons.Default.Home),
    Destination("planner","المخطط","Planner",Icons.Default.CalendarMonth),
    Destination("focus","التركيز","Focus",Icons.Default.CenterFocusStrong),
    Destination("assistant","المساعد","Assistant",Icons.Default.Chat),
    Destination("inbox","الوارد","Inbox",Icons.Default.Notifications),
    Destination("islamic","حياتي الإسلامية","Islamic Life",Icons.Default.MenuBook),
    Destination("settings","الإعدادات","Settings",Icons.Default.Settings)
)

@Composable
fun MuslimApp(viewModel: MuslimViewModel) {
    val settings by viewModel.settings.collectAsState()
    val dashboard by viewModel.dashboard.collectAsState()
    val arabic = settings.language == "ar"
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route ?: "home"
    CompositionLocalProvider(LocalLayoutDirection provides if(arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(bottomBar = {
            NavigationBar {
                destinations.forEach { item ->
                    NavigationBarItem(
                        selected=route==item.route,
                        onClick={ nav.navigate(item.route) {
                            popUpTo("home") { saveState=true }
                            launchSingleTop=true
                            restoreState=true
                        } },
                        icon={ Icon(item.icon,contentDescription=null) },
                        label={ Text(if(arabic) item.ar else item.en) }
                    )
                }
            }
        }) { padding ->
            NavHost(navController=nav,startDestination="home",modifier=Modifier.padding(padding)) {
                composable("home") { DashboardScreen(dashboard,arabic,settings.compactDashboard,viewModel::renameDashboard) }
                composable("settings") { SettingsScreen(arabic,settings.compactDashboard,viewModel::setLanguage,viewModel::setCompactDashboard) }
                composable("planner") { SectionScreen(if(arabic) "المخطط" else "Planner",if(arabic) "المهام والمشروعات والتقويم ضمن المرحلة الثانية." else "Tasks, projects and calendar are planned for Phase 2.") }
                composable("focus") { SectionScreen(if(arabic) "التركيز" else "Focus",if(arabic) "جلسات التركيز وحظر التطبيقات ضمن المرحلة الرابعة." else "Focus sessions and app blocking are planned for Phase 4.") }
                composable("assistant") { SectionScreen(if(arabic) "المساعد الذكي" else "AI Assistant",if(arabic) "المساعد وتنفيذ الأوامر ضمن المرحلة الثالثة." else "AI assistant and command execution are planned for Phase 3.") }
                composable("inbox") { SectionScreen(if(arabic) "مركز الإشعارات" else "Inbox",if(arabic) "إدارة الإشعارات ضمن المرحلة الخامسة." else "Notification management is planned for Phase 5.") }
                composable("islamic") { SectionScreen(if(arabic) "حياتي الإسلامية" else "Islamic Life",if(arabic) "الصلاة والقرآن والأذكار ضمن المرحلة التاسعة." else "Prayer, Quran and adhkar are planned for Phase 9.") }
            }
        }
    }
}
