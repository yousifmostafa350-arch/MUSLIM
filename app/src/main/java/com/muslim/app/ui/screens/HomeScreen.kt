package com.muslim.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.data.AppSettings
import com.muslim.app.data.DashboardProgress
import com.muslim.app.data.PlannerValidation
import com.muslim.app.data.PrayerMethods
import com.muslim.app.data.PrayerTimesCalculator
import com.muslim.app.data.TaskEntity
import com.muslim.app.data.cityTimeZoneOffsetHours
import com.muslim.app.data.findPrayerCity
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.HeroActionChip
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.StatTile
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDate
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.components.formatTime
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.MuslimEmblem
import com.muslim.app.ui.theme.RingGauge
import com.muslim.app.ui.theme.glassSurface
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
private fun MomentumRow(label: String, value: Float, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${(value.coerceIn(0f, 1f) * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        ProgressBar(progress = value, color = accent, modifier = Modifier.height(5.dp))
    }
}

@Composable
fun HomeScreen(
    viewModel: MuslimViewModel,
    settings: AppSettings,
    arabic: Boolean,
    onNavigate: (String) -> Unit
) {
    val p = LocalMuslimPalette.current
    val dashboard by viewModel.dashboard.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val weeklyCheckIns by viewModel.weeklyCheckIns.collectAsState()
    val focusSessions by viewModel.focusSessionCount.collectAsState()
    val focusMinutes by viewModel.focusSessionMinutes.collectAsState()
    val weeklyIslamicDays by viewModel.weeklyIslamicDays.collectAsState()
    val events by viewModel.events.collectAsState()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(30_000L)
        }
    }
    var renaming by remember { mutableStateOf(false) }
    var nameDraft by remember(dashboard?.dashboard?.name) { mutableStateOf(dashboard?.dashboard?.name ?: "") }

    val progress = remember(tasks, habits, weeklyCheckIns, focusSessions, focusMinutes, weeklyIslamicDays, viewModel.weeklyDaysElapsed) {
        DashboardProgress.calculate(
            tasks = tasks,
            habits = habits,
            checkIns = weeklyCheckIns,
            focusSessions = focusSessions,
            focusMinutes = focusMinutes,
            islamicDays = weeklyIslamicDays,
            daysElapsedThisWeek = viewModel.weeklyDaysElapsed
        )
    }

    val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        arabic && hour < 12 -> "صباح الخير"
        arabic && hour < 18 -> "نهارك سعيد"
        arabic -> "مساء الخير"
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    val city = findPrayerCity(settings.prayerCity)
    val method = PrayerMethods.byId(settings.prayerMethod)
    val prayerInfo = remember(now / 60_000L, settings.prayerCity, settings.prayerMethod) {
        val calendar = Calendar.getInstance().apply { timeInMillis = now }
        val times = PrayerTimesCalculator.calculate(
            calendar, city.latitude, city.longitude, cityTimeZoneOffsetHours(city, calendar), method
        )
        val nowMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val next = PrayerTimesCalculator.nextPrayer(times, nowMinute)
        Triple(times, next, nowMinute)
    }
    val prayerNamesAr = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
    val prayerNamesEn = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    val nextPrayerIndex = prayerInfo.second.first
    val nextPrayerMinute = listOf(
        prayerInfo.first.fajr, prayerInfo.first.dhuhr, prayerInfo.first.asr,
        prayerInfo.first.maghrib, prayerInfo.first.isha
    )[nextPrayerIndex]
    val remaining = prayerInfo.second.second
    val remainingLabel = if (arabic) {
        if (remaining >= 60) "بعد ${remaining / 60} ساعة و${remaining % 60} دقيقة" else "بعد $remaining دقيقة"
    } else {
        if (remaining >= 60) "in ${remaining / 60}h ${remaining % 60}m" else "in $remaining min"
    }

    val openTasks = tasks.filter { !it.isCompleted }
    val todayStart = remember(now / 3_600_000L) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayEnd = todayStart + 24 * 3_600_000L
    val overdueCount = openTasks.count { it.dueAt != null && it.dueAt!! < now }
    val todayTasks = openTasks.sortedWith(
        compareBy<TaskEntity> { task ->
            when {
                task.dueAt != null && task.dueAt!! < now -> 0
                task.dueAt != null && task.dueAt!! < todayEnd -> 1
                task.priority == 2 -> 2
                else -> 3
            }
        }.thenBy { it.dueAt ?: Long.MAX_VALUE }
    ).take(4)
    val upcomingEvents = remember(events, now / 3_600_000L) {
        events.flatMap { event ->
            PlannerValidation.occurrencesBetween(event, now, now + 3 * 24 * 3_600_000L)
                .map { event to it }
        }.sortedBy { it.second }.take(3)
    }
    val verse = remember((now / 86_400_000L).toInt()) {
        listOf(
            Triple("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship comes ease.", "Ash-Sharh 94:5"),
            Triple("وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ", "Whoever relies upon Allah — He is sufficient for him.", "At-Talaq 65:3"),
            Triple("لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا", "Allah does not burden a soul beyond its capacity.", "Al-Baqarah 2:286")
        )[(now / 86_400_000L).toInt().mod(3)]
    }
    val quranRatio = (progress.quranPages.toFloat() / (settings.quranDailyTarget * viewModel.weeklyDaysElapsed.coerceAtLeast(1))).coerceIn(0f, 1f)
    val overallMomentum = remember(progress, quranRatio) {
        listOf(progress.taskRatio, progress.habitRatio, progress.prayerRatio, quranRatio).average().toFloat()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MuslimEmblem(modifier = Modifier.size(52.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "MUSLIM",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.2.sp),
                        fontWeight = FontWeight.Bold,
                        color = p.violet
                    )
                    Text(greeting, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        formatDate(now, arabic),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .glassSurface(shape = CircleShape, elevation = 6.dp)
                        .clickable {
                            nameDraft = dashboard?.dashboard?.name ?: ""
                            renaming = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = if (arabic) "تعديل اسم اللوحة" else "Rename dashboard",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        item {
            GradientHero {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.Bolt,
                            tint = Color(0xFFFFD37A),
                            size = 42.dp,
                            iconSize = 21.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (arabic) "الصلاة القادمة" else "NEXT PRAYER",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                color = Color.White.copy(alpha = 0.70f)
                            )
                            Text(
                                if (arabic) city.nameAr else city.nameEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                (if (arabic) prayerNamesAr else prayerNamesEn)[nextPrayerIndex],
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                PrayerTimesCalculator.format(nextPrayerMinute),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD37A))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            remainingLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeroActionChip(
                            icon = Icons.Outlined.CenterFocusStrong,
                            label = if (arabic) "ابدأ تركيز" else "Start focus",
                            onClick = { onNavigate("focus") },
                            modifier = Modifier.weight(1f)
                        )
                        HeroActionChip(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            label = if (arabic) "اسأل مساعدك" else "Ask assistant",
                            onClick = { onNavigate("assistant") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (overdueCount > 0) {
            item {
                SurfaceCard(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                    onClick = { onNavigate("planner") }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.Warning,
                            tint = MaterialTheme.colorScheme.error,
                            size = 40.dp,
                            iconSize = 20.dp,
                            shape = RoundedCornerShape(13.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (arabic) "عندك $overdueCount مهمة متأخرة" else "$overdueCount overdue tasks",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (arabic) "اضغط لمراجعتها وترتيب أولوياتك." else "Tap to review and re-prioritize.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(if (arabic) "نبض إنجازك" else "Your momentum")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SurfaceCard {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RingGauge(
                            progress = overallMomentum,
                            modifier = Modifier.size(98.dp),
                            strokeWidth = 9.dp,
                            colors = listOf(p.violet, p.blue, p.cyan)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${(overallMomentum * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (arabic) "زخم" else "momentum",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (arabic) "إيقاع أسبوعك" else "This week's rhythm",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            MomentumRow(if (arabic) "المهام" else "Tasks", progress.taskRatio, p.violet)
                            MomentumRow(if (arabic) "العادات" else "Habits", progress.habitRatio, p.blue)
                            MomentumRow(if (arabic) "الصلوات" else "Prayers", progress.prayerRatio, p.cyan)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        Icons.Outlined.CheckCircle,
                        if (arabic) "المهام" else "Tasks",
                        "${progress.completedTasks} / ${progress.totalTasks}",
                        p.violet,
                        Modifier.weight(1f),
                        onClick = { onNavigate("planner") }
                    )
                    StatTile(
                        Icons.Outlined.Event,
                        if (arabic) "العادات هذا الأسبوع" else "Habits this week",
                        "${progress.completedHabitDays} / ${progress.targetHabitDays}",
                        p.blue,
                        Modifier.weight(1f),
                        onClick = { onNavigate("planner") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        Icons.Outlined.SelfImprovement,
                        if (arabic) "الصلوات المسجلة" else "Prayers logged",
                        "${progress.completedPrayers} / ${progress.prayerTarget}",
                        p.cyan,
                        Modifier.weight(1f),
                        onClick = { onNavigate("islamic") }
                    )
                    StatTile(
                        Icons.Outlined.CenterFocusStrong,
                        if (arabic) "جلسات التركيز" else "Focus sessions",
                        "$focusSessions",
                        p.gold,
                        Modifier.weight(1f),
                        caption = if (arabic) "$focusMinutes دقيقة" else "$focusMinutes min",
                        onClick = { onNavigate("focus") }
                    )
                }
                SurfaceCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlowIconBadge(
                                icon = Icons.Outlined.MenuBook,
                                tint = p.cyan,
                                size = 36.dp,
                                iconSize = 18.dp,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (arabic) "ورد القرآن هذا الأسبوع" else "Quran pages this week", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (arabic) "الهدف اليومي ${settings.quranDailyTarget} صفحة" else "Daily goal · ${settings.quranDailyTarget} pages",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${progress.quranPages}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        ProgressBar(progress = quranRatio, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        item {
            SectionTitle(
                if (arabic) "مهام النهارده" else "Today's tasks",
                action = {
                    TextButton(onClick = { onNavigate("planner") }) {
                        Text(if (arabic) "كل المهام" else "All tasks")
                    }
                }
            )
            Spacer(Modifier.height(6.dp))
            if (todayTasks.isEmpty()) {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.CheckCircle,
                        if (arabic) "مفيش مهام مفتوحة" else "No open tasks",
                        if (arabic) "ابدأ بإضافة مهمة صغيرة من المخطط." else "Add a small task from Planner to get going."
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todayTasks.forEach { task ->
                        SurfaceCard {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = false,
                                    onCheckedChange = { viewModel.toggleTask(task) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = p.violet,
                                        uncheckedColor = MaterialTheme.colorScheme.outline,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (task.dueAt != null) {
                                            val overdue = task.dueAt!! < now
                                            Text(
                                                formatDateTime(task.dueAt!!, arabic),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else if (task.priority == 2) {
                                            Pill(if (arabic) "أولوية عالية" else "High", p.violet)
                                        }
                                        if (task.category.isNotBlank() && task.category != "GENERAL") {
                                            Text("#${task.category}", style = MaterialTheme.typography.bodySmall, color = p.blue)
                                        }
                                    }
                                }
                                if (task.priority == 2) {
                                    Icon(Icons.Outlined.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(if (arabic) "مواعيد قريبة" else "Coming up")
            Spacer(Modifier.height(6.dp))
            SurfaceCard {
                if (upcomingEvents.isEmpty()) {
                    EmptyState(
                        Icons.Outlined.CalendarMonth,
                        if (arabic) "مفيش مواعيد قريبة" else "Nothing upcoming",
                        if (arabic) "أي موعد أو اجتماع تضيفه هيظهر هنا." else "Events and meetings you add will appear here."
                    )
                } else {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        upcomingEvents.forEach { (event, at) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(p.violet.copy(alpha = 0.30f), p.blue.copy(alpha = 0.18f))
                                            )
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            SimpleDateFormat("d", Locale.US).format(Date(at)),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            SimpleDateFormat("MMM", if (arabic) Locale("ar") else Locale.US).format(Date(at)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(event.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        formatTime(at, arabic) + if (event.recurrence != "NONE") (if (arabic) " · متكرر" else " · repeats") else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (event.reminderMinutes != null) {
                                    Icon(Icons.Outlined.Event, contentDescription = null, tint = p.violet, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SurfaceCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        Modifier
                            .width(3.dp)
                            .height(116.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.verticalGradient(listOf(p.gold, p.gold.copy(alpha = 0.15f))))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = p.gold, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                if (arabic) "تأمل اليوم" else "Reflection for today",
                                style = MaterialTheme.typography.labelLarge,
                                color = p.gold
                            )
                        }
                        Text(
                            verse.first,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 36.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start
                        )
                        Text(
                            "\"${verse.second}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill(verse.third, p.gold)
                        }
                    }
                }
            }
        }
    }

    if (renaming) {
        FormDialog(
            title = if (arabic) "اسم لوحة التحكم" else "Dashboard name",
            onDismiss = { renaming = false },
            onConfirm = {
                viewModel.renameDashboard(nameDraft)
                renaming = false
            },
            confirmLabel = if (arabic) "حفظ" else "Save",
            arabic = arabic
        ) {
            FormTextField(
                value = nameDraft,
                onValueChange = { if (it.length <= 40) nameDraft = it },
                label = if (arabic) "الاسم" else "Name"
            )
        }
    }
}
