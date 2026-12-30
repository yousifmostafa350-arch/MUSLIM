package com.muslim.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muslim.app.notifications.FocusCompletion
import com.muslim.app.notifications.FocusTimerStore
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.DropdownSelector
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.StatTile
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDateTime
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@Composable
fun FocusScreen(viewModel: MuslimViewModel, arabic: Boolean) {
    val context = LocalContext.current
    val initial = remember { FocusTimerStore.read(context) }
    val tasks by viewModel.tasks.collectAsState()
    val sessions by viewModel.focusSessions.collectAsState()
    val sessionCount by viewModel.focusSessionCount.collectAsState()
    val sessionMinutes by viewModel.focusSessionMinutes.collectAsState()

    var duration by rememberSaveable { mutableIntStateOf(initial.durationMinutes.coerceAtLeast(1)) }
    var remaining by rememberSaveable { mutableLongStateOf(initial.remainingMillis) }
    var deadlineAt by rememberSaveable { mutableLongStateOf(initial.deadlineAt) }
    var running by rememberSaveable { mutableStateOf(initial.running) }
    var isBreak by rememberSaveable { mutableStateOf(initial.isBreak) }
    var selectedTaskId by rememberSaveable { mutableStateOf(initial.taskId) }
    var handled by rememberSaveable { mutableStateOf(initial.handled) }

    LaunchedEffect(Unit) {
        FocusCompletion.completeIfNeeded(context)
        val state = FocusTimerStore.read(context)
        duration = state.durationMinutes.coerceAtLeast(1)
        isBreak = state.isBreak
        selectedTaskId = state.taskId
        running = state.running
        deadlineAt = state.deadlineAt
        remaining = if (state.running || (state.remainingMillis > 0L && !state.handled)) state.remainingMillis
        else state.durationMinutes.coerceAtLeast(1) * 60_000L
        handled = true
    }

    LaunchedEffect(running, deadlineAt) {
        while (running) {
            val left = (deadlineAt - System.currentTimeMillis()).coerceAtLeast(0L)
            remaining = left
            if (left == 0L) {
                running = false
                remaining = duration * 60_000L
                deadlineAt = 0L
                FocusCompletion.completeIfNeeded(context)
                handled = true
                break
            }
            delay(minOf(1_000L, left))
        }
    }

    val openTasks = tasks.filter { !it.isCompleted && !it.isArchived }
    val taskOptions = listOf("" to (if (arabic) "بدون مهمة محددة" else "No specific task")) +
        openTasks.map { it.id.toString() to it.title }
    val focusDurations = listOf(15, 25, 45, 60)
    val breakDurations = listOf(5, 10, 15)
    val durations = if (isBreak) breakDurations else focusDurations
    val totalMillis = (duration * 60_000L).coerceAtLeast(1L)
    val progress = if (!running && remaining == totalMillis) 0f else remaining.toFloat() / totalMillis
    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayMinutes = sessions.filter { it.completedAt >= todayStart }.sumOf { it.durationMinutes }
    val todaySessions = sessions.count { it.completedAt >= todayStart }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (arabic) "التركيز" else "Focus",
            subtitle = if (arabic) "خطوة واحدة، بدون تشتيت" else "One thing at a time, without distractions"
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SurfaceCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isBreak,
                                onClick = {
                                    if (!running && isBreak) {
                                        isBreak = false
                                        duration = 25
                                        remaining = 25 * 60_000L
                                        deadlineAt = 0L
                                        handled = true
                                        FocusTimerStore.reset(context, duration, false, selectedTaskId)
                                    }
                                },
                                label = { Text(if (arabic) "تركيز" else "Focus") },
                                enabled = !running,
                                leadingIcon = { Icon(Icons.Outlined.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                            FilterChip(
                                selected = isBreak,
                                onClick = {
                                    if (!running && !isBreak) {
                                        isBreak = true
                                        duration = 5
                                        remaining = 5 * 60_000L
                                        deadlineAt = 0L
                                        handled = true
                                        FocusTimerStore.reset(context, duration, true, selectedTaskId)
                                    }
                                },
                                label = { Text(if (arabic) "استراحة" else "Break") },
                                enabled = !running,
                                leadingIcon = { Icon(Icons.Outlined.Coffee, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            durations.forEach { value ->
                                FilterChip(
                                    selected = duration == value,
                                    onClick = {
                                        if (!running) {
                                            duration = value
                                            remaining = value * 60_000L
                                            deadlineAt = 0L
                                            handled = true
                                            FocusTimerStore.reset(context, value, isBreak, selectedTaskId)
                                        }
                                    },
                                    enabled = !running,
                                    label = { Text("$value " + (if (arabic) "د" else "min")) }
                                )
                            }
                        }

                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                modifier = Modifier.size(220.dp),
                                strokeWidth = 12.dp,
                                color = if (isBreak) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    String.format(Locale.US, "%02d:%02d", (remaining / 60_000L).toInt(), ((remaining % 60_000L) / 1000L).toInt()),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    when {
                                        isBreak && running -> if (arabic) "وقت الاستراحة" else "Break time"
                                        isBreak -> if (arabic) "استراحة قصيرة" else "Short break"
                                        running -> if (arabic) "جاري التركيز..." else "Focusing..."
                                        else -> if (arabic) "جاهز تبدأ؟" else "Ready when you are"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!isBreak) {
                            DropdownSelector(
                                label = if (arabic) "ربط الجلسة بمهمة (اختياري)" else "Link session to a task (optional)",
                                selected = selectedTaskId?.toString() ?: "",
                                options = taskOptions,
                                onSelect = { selectedTaskId = it.toLongOrNull() },
                                enabled = !running,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (running) {
                                        val left = (deadlineAt - System.currentTimeMillis()).coerceAtLeast(0L)
                                        running = false
                                        remaining = left
                                        deadlineAt = 0L
                                        handled = true
                                        FocusTimerStore.pause(context, duration, left, isBreak, selectedTaskId)
                                    } else {
                                        if (remaining <= 0L) remaining = duration * 60_000L
                                        deadlineAt = FocusTimerStore.start(
                                            context = context,
                                            duration = duration,
                                            remainingMillis = remaining,
                                            arabic = arabic,
                                            isBreak = isBreak,
                                            taskId = selectedTaskId
                                        )
                                        running = true
                                        handled = false
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (running) (if (arabic) "إيقاف مؤقت" else "Pause")
                                    else (if (arabic) "ابدأ" else "Start")
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    remaining = duration * 60_000L
                                    deadlineAt = 0L
                                    handled = true
                                    FocusTimerStore.reset(context, duration, isBreak, selectedTaskId)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (arabic) "إعادة ضبط" else "Reset")
                            }
                        }
                        Text(
                            if (arabic) "العدّاد يكمل في الخلفية، وهيوصلك إشعار لما الجلسة تخلص حتى لو التطبيق مقفول."
                            else "The timer keeps running in the background and notifies you when it ends, even if the app is closed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        Icons.Outlined.Timer,
                        if (arabic) "تركيز النهارده" else "Focused today",
                        if (arabic) "$todayMinutes دقيقة" else "$todayMinutes min",
                        MaterialTheme.colorScheme.primary,
                        Modifier.weight(1f),
                        caption = if (arabic) "$todaySessions جلسة" else "$todaySessions sessions"
                    )
                    StatTile(
                        Icons.Outlined.CenterFocusStrong,
                        if (arabic) "إجمالي الجلسات" else "All sessions",
                        "$sessionCount",
                        MaterialTheme.colorScheme.secondary,
                        Modifier.weight(1f),
                        caption = if (arabic) "$sessionMinutes دقيقة" else "$sessionMinutes min"
                    )
                }
            }

            item {
                SectionTitle(if (arabic) "آخر الجلسات" else "Recent sessions")
            }
            if (sessions.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.Timer,
                            if (arabic) "لسه مفيش جلسات" else "No sessions yet",
                            if (arabic) "اختار 25 دقيقة وابدأ أول جلسة." else "Pick 25 minutes and start your first session."
                        )
                    }
                }
            } else {
                items(sessions.take(8), key = { it.id }) { session ->
                    val taskTitle = session.taskId?.let { id -> tasks.firstOrNull { it.id == id }?.title }
                    SurfaceCard {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                                Icon(
                                    Icons.Outlined.CenterFocusStrong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp).size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (arabic) "${session.durationMinutes} دقيقة تركيز" else "${session.durationMinutes} min focus",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    (taskTitle?.let { "$it · " } ?: "") + formatDateTime(session.completedAt, arabic),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                GradientHero {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Coffee, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (arabic) "نصيحة: بعد كل 4 جلسات خد استراحة 15 دقيقة بعيد عن الشاشة."
                            else "Tip: after every 4 sessions, take a 15-minute break away from screens.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
