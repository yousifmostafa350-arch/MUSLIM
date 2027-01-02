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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Note
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.ai.LocalAssistant
import com.muslim.app.data.EventDraft
import com.muslim.app.data.HabitCheckInEntity
import com.muslim.app.data.HabitEntity
import com.muslim.app.data.MilestoneEntity
import com.muslim.app.data.NoteDraft
import com.muslim.app.data.NoteEntity
import com.muslim.app.data.PlannerEventEntity
import com.muslim.app.data.PlannerValidation
import com.muslim.app.data.ProjectDraft
import com.muslim.app.data.ProjectEntity
import com.muslim.app.data.SubtaskEntity
import com.muslim.app.data.TaskDraft
import com.muslim.app.data.TaskEntity
import com.muslim.app.data.dayKey
import com.muslim.app.data.habitStreak
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ChipRow
import com.muslim.app.ui.components.ConfirmDialog
import com.muslim.app.ui.components.DateTimeField
import com.muslim.app.ui.components.DropdownSelector
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.TimeField
import com.muslim.app.ui.components.formatDate
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.components.formatDateTimeInput
import com.muslim.app.ui.components.formatTime
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

private enum class PlannerTab { TASKS, PROJECTS, NOTES, CALENDAR, HABITS }

private data class DeleteRequest(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit
)

private fun recurrenceLabel(value: String, arabic: Boolean): String = when (value) {
    "DAILY" -> if (arabic) "يوميًا" else "Daily"
    "WEEKLY" -> if (arabic) "أسبوعيًا" else "Weekly"
    "MONTHLY" -> if (arabic) "شهريًا" else "Monthly"
    else -> if (arabic) "بدون تكرار" else "No repeat"
}

private fun statusLabel(value: String, arabic: Boolean): String = when (value) {
    "PAUSED" -> if (arabic) "متوقف مؤقتًا" else "Paused"
    "COMPLETED" -> if (arabic) "مكتمل" else "Completed"
    "ARCHIVED" -> if (arabic) "مؤرشف" else "Archived"
    else -> if (arabic) "نشط" else "Active"
}

private fun statusColor(value: String): Color = when (value) {
    "PAUSED" -> Color(0xFFF5B86B)
    "COMPLETED" -> Color(0xFF5FD4A0)
    "ARCHIVED" -> Color(0xFF9AA6BF)
    else -> Color(0xFF8EA8FF)
}

private fun priorityLabel(value: Int, arabic: Boolean): String = when (value) {
    2 -> if (arabic) "عالية" else "High"
    0 -> if (arabic) "منخفضة" else "Low"
    else -> if (arabic) "متوسطة" else "Medium"
}

private fun noteCategoryLabel(value: String, arabic: Boolean): String = when (value) {
    "WORK" -> if (arabic) "عمل" else "Work"
    "STUDY" -> if (arabic) "دراسة" else "Study"
    "PERSONAL" -> if (arabic) "شخصي" else "Personal"
    "ISLAMIC" -> if (arabic) "إسلامي" else "Islamic"
    else -> if (arabic) "عام" else "General"
}

private fun reminderLabel(minutes: Int?, arabic: Boolean): String = when (minutes) {
    null -> if (arabic) "بدون تذكير" else "No reminder"
    0 -> if (arabic) "عند الموعد" else "At start"
    10 -> if (arabic) "قبل 10 دقائق" else "10 min before"
    30 -> if (arabic) "قبل 30 دقيقة" else "30 min before"
    60 -> if (arabic) "قبل ساعة" else "1 hour before"
    1440 -> if (arabic) "قبل يوم" else "1 day before"
    else -> if (arabic) "قبل $minutes دقيقة" else "$minutes min before"
}

@Composable
fun PlannerScreen(viewModel: MuslimViewModel, arabic: Boolean) {
    val tasks by viewModel.tasks.collectAsState()
    val subtasks by viewModel.subtasks.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val milestones by viewModel.milestones.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val events by viewModel.events.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val allCheckIns by viewModel.allCheckIns.collectAsState()
    val todayCheckIns by viewModel.todayCheckIns.collectAsState()

    var tab by remember { mutableStateOf(PlannerTab.TASKS) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<PlannerEventEntity?>(null) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<DeleteRequest?>(null) }

    val p = LocalMuslimPalette.current
    val openTaskCount = tasks.count { !it.isCompleted }
    val doneHabitsToday = habits.count { habit -> todayCheckIns.any { it.habitId == habit.id } }
    val tabs = listOf(
        PlannerTab.TASKS to if (arabic) "المهام" else "Tasks",
        PlannerTab.PROJECTS to if (arabic) "المشاريع" else "Projects",
        PlannerTab.NOTES to if (arabic) "الملاحظات" else "Notes",
        PlannerTab.CALENDAR to if (arabic) "التقويم" else "Calendar",
        PlannerTab.HABITS to if (arabic) "العادات" else "Habits"
    )

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = if (arabic) "المخطط" else "Planner",
                subtitle = if (arabic) "مهامك ومشاريعك وملاحظاتك في مكان واحد" else "Tasks, projects, notes and routines in one place"
            )
            GradientHero(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.CalendarMonth,
                            tint = Color(0xFFFFD37A),
                            size = 44.dp,
                            iconSize = 22.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (arabic) "نظرة عامة" else "PLANNER OVERVIEW",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (arabic) 0.sp else 1.8.sp),
                                color = Color.White.copy(alpha = 0.68f)
                            )
                            Text(
                                if (arabic) "خطتك اليومية في لمحة" else "Your day at a glance",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlannerHeroStat(openTaskCount.toString(), if (arabic) "مهمة مفتوحة" else "open tasks", Modifier.weight(1f))
                        PlannerHeroStat(projects.size.toString(), if (arabic) "مشروع" else "projects", Modifier.weight(1f))
                        PlannerHeroStat("$doneHabitsToday/${habits.size}", if (arabic) "عادة اليوم" else "habits today", Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ChipRow(
                items = tabs,
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            Box(Modifier.weight(1f)) {
                when (tab) {
                    PlannerTab.TASKS -> TasksTab(
                        tasks = tasks, subtasks = subtasks, projects = projects, arabic = arabic,
                        onToggle = { viewModel.toggleTask(it) },
                        onEdit = { editingTask = it; showTaskDialog = true },
                        onDelete = { task ->
                            confirmDelete = DeleteRequest(
                                title = if (arabic) "حذف المهمة" else "Delete task",
                                message = if (arabic) "هتحذف «${task.title}» نهائيًا مع المهام الفرعية بتاعتها." else "Delete \"${task.title}\" and its subtasks permanently?",
                                onConfirm = { viewModel.deleteTask(task.id) }
                            )
                        },
                        onArchive = { viewModel.archiveCompletedTasks() }
                    )
                    PlannerTab.PROJECTS -> ProjectsTab(
                        projects = projects, tasks = tasks, milestones = milestones, arabic = arabic,
                        onEdit = { editingProject = it; showProjectDialog = true },
                        onDelete = { project ->
                            confirmDelete = DeleteRequest(
                                title = if (arabic) "حذف المشروع" else "Delete project",
                                message = if (arabic) "هتحذف مشروع «${project.title}» ومراحله. المهام المرتبطة هتفضل موجودة بدون مشروع." else "Delete \"${project.title}\" and its milestones? Linked tasks will remain without a project.",
                                onConfirm = { viewModel.deleteProject(project.id) }
                            )
                        },
                        onToggleMilestone = { viewModel.toggleMilestone(it) },
                        onDeleteMilestone = { viewModel.deleteMilestone(it.id) },
                        onAddMilestone = { projectId, title -> viewModel.addMilestone(projectId, title, "") }
                    )
                    PlannerTab.NOTES -> NotesTab(
                        notes = notes, arabic = arabic,
                        onEdit = { editingNote = it; showNoteDialog = true },
                        onPin = { note -> viewModel.setNotePinned(note.id, !note.isPinned) },
                        onDelete = { note ->
                            confirmDelete = DeleteRequest(
                                title = if (arabic) "حذف الملاحظة" else "Delete note",
                                message = if (arabic) "هتحذف ملاحظة «${note.title}» نهائيًا." else "Delete note \"${note.title}\" permanently?",
                                onConfirm = { viewModel.deleteNote(note.id) }
                            )
                        }
                    )
                    PlannerTab.CALENDAR -> CalendarTab(
                        events = events, arabic = arabic,
                        onEdit = { editingEvent = it; showEventDialog = true },
                        onDelete = { event ->
                            confirmDelete = DeleteRequest(
                                title = if (arabic) "حذف الموعد" else "Delete event",
                                message = if (arabic) "هتحذف موعد «${event.title}»." else "Delete event \"${event.title}\"?",
                                onConfirm = { viewModel.deleteEvent(event.id) }
                            )
                        }
                    )
                    PlannerTab.HABITS -> HabitsTab(
                        habits = habits, allCheckIns = allCheckIns, todayCheckIns = todayCheckIns, arabic = arabic,
                        onSetDone = { id, done -> viewModel.setHabitDone(id, done) },
                        onDelete = { habit ->
                            confirmDelete = DeleteRequest(
                                title = if (arabic) "حذف العادة" else "Delete habit",
                                message = if (arabic) "هتحذف عادة «${habit.title}» وسجلها اليومي." else "Delete habit \"${habit.title}\" and its history?",
                                onConfirm = { viewModel.deleteHabit(habit.id) }
                            )
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(58.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = p.violet.copy(alpha = 0.7f),
                    spotColor = p.blue.copy(alpha = 0.5f)
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(p.violet, p.blue)))
                .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                .clickable {
                    when (tab) {
                        PlannerTab.TASKS -> { editingTask = null; showTaskDialog = true }
                        PlannerTab.PROJECTS -> { editingProject = null; showProjectDialog = true }
                        PlannerTab.NOTES -> { editingNote = null; showNoteDialog = true }
                        PlannerTab.CALENDAR -> { editingEvent = null; showEventDialog = true }
                        PlannerTab.HABITS -> showHabitDialog = true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = if (arabic) "إضافة" else "Add", tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }

    if (showTaskDialog) {
        TaskEditorDialog(
            task = editingTask, projects = projects, subtasks = subtasks,
            arabic = arabic, viewModel = viewModel,
            onDismiss = { showTaskDialog = false; editingTask = null },
            onSave = { draft -> viewModel.saveTask(draft); showTaskDialog = false; editingTask = null }
        )
    }
    if (showProjectDialog) {
        ProjectEditorDialog(
            project = editingProject, arabic = arabic,
            onDismiss = { showProjectDialog = false; editingProject = null },
            onSave = { draft -> viewModel.saveProject(draft); showProjectDialog = false; editingProject = null }
        )
    }
    if (showNoteDialog) {
        NoteEditorDialog(
            note = editingNote, projects = projects, arabic = arabic,
            onDismiss = { showNoteDialog = false; editingNote = null },
            onSave = { draft -> viewModel.saveNote(draft); showNoteDialog = false; editingNote = null }
        )
    }
    if (showEventDialog) {
        EventEditorDialog(
            event = editingEvent, allEvents = events, arabic = arabic,
            onDismiss = { showEventDialog = false; editingEvent = null },
            onSave = { draft -> viewModel.saveEvent(draft); showEventDialog = false; editingEvent = null }
        )
    }
    if (showHabitDialog) {
        HabitEditorDialog(
            arabic = arabic,
            onDismiss = { showHabitDialog = false },
            onSave = { title, target, reminder ->
                viewModel.addHabit(title, target, reminder)
                showHabitDialog = false
            }
        )
    }
    confirmDelete?.let { request ->
        ConfirmDialog(
            title = request.title,
            message = request.message,
            confirmLabel = if (arabic) "حذف" else "Delete",
            dismissLabel = if (arabic) "إلغاء" else "Cancel",
            onConfirm = request.onConfirm,
            onDismiss = { confirmDelete = null }
        )
    }
}

@Composable
private fun PlannerHeroStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.76f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TasksTab(
    tasks: List<TaskEntity>,
    subtasks: List<SubtaskEntity>,
    projects: List<ProjectEntity>,
    arabic: Boolean,
    onToggle: (TaskEntity) -> Unit,
    onEdit: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit,
    onArchive: () -> Unit
) {
    var filter by remember { mutableStateOf("OPEN") }
    val now = System.currentTimeMillis()
    val filtered = when (filter) {
        "DONE" -> tasks.filter { it.isCompleted }
        "ALL" -> tasks
        "OVERDUE" -> tasks.filter { !it.isCompleted && it.dueAt != null && it.dueAt < now }
        else -> tasks.filter { !it.isCompleted }
    }
    val filters = listOf(
        "OPEN" to if (arabic) "مفتوحة" else "Open",
        "OVERDUE" to if (arabic) "متأخرة" else "Overdue",
        "DONE" to if (arabic) "مكتملة" else "Done",
        "ALL" to if (arabic) "الكل" else "All"
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ChipRow(items = filters, selected = filter, onSelect = { filter = it })
        }
        if (tasks.any { it.isCompleted }) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onArchive) {
                        Text(if (arabic) "أرشفة المكتملة" else "Archive completed")
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.CheckCircle,
                        when (filter) {
                            "DONE" -> if (arabic) "مفيش مهام مكتملة لسه" else "Nothing completed yet"
                            "OVERDUE" -> if (arabic) "مفيش مهام متأخرة 👌" else "No overdue tasks 👌"
                            else -> if (arabic) "مفيش مهام هنا" else "No tasks here"
                        },
                        if (arabic) "اضغط + لإضافة مهمة جديدة أو استخدم المساعد." else "Tap + to add a task or ask the assistant."
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { task ->
            TaskCard(
                task = task, subtasks = subtasks, projects = projects, arabic = arabic,
                onToggle = { onToggle(task) }, onEdit = { onEdit(task) }, onDelete = { onDelete(task) }
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    subtasks: List<SubtaskEntity>,
    projects: List<ProjectEntity>,
    arabic: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val now = System.currentTimeMillis()
    val project = projects.firstOrNull { it.id == task.projectId }
    val taskSubtasks = subtasks.filter { it.taskId == task.id }
    val doneSubtasks = taskSubtasks.count { it.isDone }
    val overdue = !task.isCompleted && task.dueAt != null && task.dueAt < now
    SurfaceCard {
        Row(Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.Top) {
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f).padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (task.dueAt != null) {
                        Text(
                            formatDateTime(task.dueAt, arabic),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (overdue) Pill(if (arabic) "متأخرة" else "Overdue", MaterialTheme.colorScheme.error)
                    if (task.priority == 2) Pill(priorityLabel(2, arabic), MaterialTheme.colorScheme.error)
                    if (task.recurrence != "NONE") {
                        Icon(Icons.Outlined.Repeat, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (project != null) Pill(project.title.take(22), MaterialTheme.colorScheme.secondary)
                    if (task.category.isNotBlank() && task.category != "GENERAL") Pill(task.category, MaterialTheme.colorScheme.primary)
                    if (task.tags.isNotBlank()) Text("#${task.tags.replace(", ", " #")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (taskSubtasks.isNotEmpty()) {
                    Text(
                        if (arabic) "المهام الفرعية: $doneSubtasks/${taskSubtasks.size}" else "Subtasks: $doneSubtasks/${taskSubtasks.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = if (arabic) "تعديل" else "Edit", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    task: TaskEntity?,
    projects: List<ProjectEntity>,
    subtasks: List<SubtaskEntity>,
    arabic: Boolean,
    viewModel: MuslimViewModel,
    onDismiss: () -> Unit,
    onSave: (TaskDraft) -> Unit
) {
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task?.id) { mutableStateOf(task?.description.orEmpty()) }
    var due by remember(task?.id) { mutableStateOf(task?.dueAt?.let { formatDateTimeInput(it) }.orEmpty()) }
    var priority by remember(task?.id) { mutableIntStateOf(task?.priority ?: 1) }
    var category by remember(task?.id) { mutableStateOf(task?.category.orEmpty()) }
    var tags by remember(task?.id) { mutableStateOf(task?.tags.orEmpty()) }
    var projectId by remember(task?.id) { mutableStateOf(task?.projectId?.toString() ?: "") }
    var recurrence by remember(task?.id) { mutableStateOf(task?.recurrence ?: "NONE") }
    var newSubtask by remember(task?.id) { mutableStateOf("") }

    val validDue = due.isBlank() || PlannerValidation.parseDateTime(due) != null
    val priorities = listOf(
        0 to if (arabic) "منخفضة" else "Low",
        1 to if (arabic) "متوسطة" else "Medium",
        2 to if (arabic) "عالية" else "High"
    )
    val projectOptions = listOf("" to (if (arabic) "بدون مشروع" else "No project")) +
        projects.map { it.id.toString() to it.title }
    val recurrenceOptions = PlannerValidation.recurrences.map { it to recurrenceLabel(it, arabic) }

    FormDialog(
        title = if (task == null) (if (arabic) "مهمة جديدة" else "New task") else (if (arabic) "تعديل المهمة" else "Edit task"),
        onDismiss = onDismiss,
        onConfirm = {
            onSave(TaskDraft(
                id = task?.id ?: 0L,
                title = title,
                description = description,
                priority = priority,
                dueDateTime = due,
                projectId = projectId.toLongOrNull(),
                category = category.ifBlank { "GENERAL" },
                tags = tags,
                recurrence = recurrence
            ))
        },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = title.isNotBlank() && validDue
    ) {
        FormTextField(title, { title = it }, if (arabic) "عنوان المهمة" else "Task title")
        FormTextField(description, { description = it }, if (arabic) "تفاصيل (اختياري)" else "Details (optional)", singleLine = false, minLines = 2)
        DateTimeField(if (arabic) "تاريخ ووقت الاستحقاق (اختياري)" else "Due date & time (optional)", due, { due = it }, arabic)
        if (!validDue) {
            Text(if (arabic) "صيغة التاريخ غير صحيحة." else "Invalid date format.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Text(if (arabic) "الأولوية" else "Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ChipRow(items = priorities, selected = priority, onSelect = { priority = it })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FormTextField(category, { category = it }, if (arabic) "التصنيف" else "Category", modifier = Modifier.weight(1f))
            FormTextField(tags, { tags = it }, if (arabic) "وسوم (فاصلة)" else "Tags (comma)", modifier = Modifier.weight(1f))
        }
        DropdownSelector(
            label = if (arabic) "المشروع" else "Project",
            selected = projectId,
            options = projectOptions,
            onSelect = { projectId = it }
        )
        DropdownSelector(
            label = if (arabic) "التكرار" else "Repeat",
            selected = recurrence,
            options = recurrenceOptions,
            onSelect = { recurrence = it }
        )
        if (task != null) {
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Text(if (arabic) "المهام الفرعية" else "Subtasks", style = MaterialTheme.typography.titleSmall)
            val taskSubtasks = subtasks.filter { it.taskId == task.id }
            if (taskSubtasks.isEmpty()) {
                Text(if (arabic) "قسّم المهمة لخطوات صغيرة." else "Break this task into smaller steps.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            taskSubtasks.forEach { subtask ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = subtask.isDone, onCheckedChange = { viewModel.toggleSubtask(subtask) })
                    Text(
                        subtask.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (subtask.isDone) TextDecoration.LineThrough else null
                    )
                    IconButton(onClick = { viewModel.deleteSubtask(subtask.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newSubtask,
                    onValueChange = { newSubtask = it },
                    placeholder = { Text(if (arabic) "إضافة خطوة فرعية" else "Add subtask") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium
                )
                IconButton(onClick = {
                    if (newSubtask.isNotBlank()) {
                        viewModel.addSubtask(task.id, newSubtask)
                        newSubtask = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = if (arabic) "إضافة" else "Add")
                }
            }
        }
    }
}

@Composable
private fun ProjectsTab(
    projects: List<ProjectEntity>,
    tasks: List<TaskEntity>,
    milestones: List<MilestoneEntity>,
    arabic: Boolean,
    onEdit: (ProjectEntity) -> Unit,
    onDelete: (ProjectEntity) -> Unit,
    onToggleMilestone: (MilestoneEntity) -> Unit,
    onDeleteMilestone: (MilestoneEntity) -> Unit,
    onAddMilestone: (Long, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (projects.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.Flag,
                        if (arabic) "ابدأ مشروعك الأول" else "Start your first project",
                        if (arabic) "اجمع المهام المرتبطة بهدف واحد وتابع التقدم." else "Group tasks around one goal and track progress."
                    )
                }
            }
        }
        items(projects, key = { it.id }) { project ->
            ProjectCard(
                project = project, tasks = tasks, milestones = milestones.filter { it.projectId == project.id },
                arabic = arabic, onEdit = { onEdit(project) }, onDelete = { onDelete(project) },
                onToggleMilestone = onToggleMilestone, onDeleteMilestone = onDeleteMilestone,
                onAddMilestone = { title -> onAddMilestone(project.id, title) }
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: ProjectEntity,
    tasks: List<TaskEntity>,
    milestones: List<MilestoneEntity>,
    arabic: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleMilestone: (MilestoneEntity) -> Unit,
    onDeleteMilestone: (MilestoneEntity) -> Unit,
    onAddMilestone: (String) -> Unit
) {
    var expanded by remember(project.id) { mutableStateOf(false) }
    var milestoneTitle by remember(project.id) { mutableStateOf("") }
    val related = tasks.filter { it.projectId == project.id }
    val doneTasks = related.count { it.isCompleted }
    val doneMilestones = milestones.count { it.isDone }
    val accent = statusColor(project.status)
    val now = System.currentTimeMillis()
    SurfaceCard(onClick = { expanded = !expanded }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(project.title, style = MaterialTheme.typography.titleMedium)
                    if (!expanded && project.description.isNotBlank()) {
                        Text(
                            project.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Pill(statusLabel(project.status, arabic), accent)
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = if (arabic) "تعديل" else "Edit", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (arabic) "المهام: $doneTasks/${related.size}" else "Tasks: $doneTasks/${related.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (milestones.isNotEmpty()) {
                    Text(
                        if (arabic) "المراحل: $doneMilestones/${milestones.size}" else "Milestones: $doneMilestones/${milestones.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ProgressBar(if (related.isEmpty()) 0f else doneTasks.toFloat() / related.size)
            if (project.dueAt != null) {
                Text(
                    (if (arabic) "الاستحقاق: " else "Due: ") + formatDate(project.dueAt, arabic),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (project.dueAt < now && project.status == "ACTIVE") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (expanded) {
                if (project.description.isNotBlank()) {
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(project.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text(if (arabic) "المراحل الرئيسية" else "Milestones", style = MaterialTheme.typography.titleSmall)
                if (milestones.isEmpty()) {
                    Text(if (arabic) "ضيف مرحلة عشان تقيس التقدم." else "Add a milestone to measure progress.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                milestones.forEach { milestone ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = milestone.isDone, onCheckedChange = { onToggleMilestone(milestone) })
                        Column(Modifier.weight(1f)) {
                            Text(
                                milestone.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (milestone.isDone) TextDecoration.LineThrough else null
                            )
                            if (milestone.dueAt != null) {
                                Text(formatDate(milestone.dueAt, arabic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onDeleteMilestone(milestone) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = milestoneTitle,
                        onValueChange = { milestoneTitle = it },
                        placeholder = { Text(if (arabic) "مرحلة جديدة" else "New milestone") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium
                    )
                    IconButton(onClick = {
                        if (milestoneTitle.isNotBlank()) {
                            onAddMilestone(milestoneTitle)
                            milestoneTitle = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = if (arabic) "إضافة مرحلة" else "Add milestone")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    project: ProjectEntity?,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProjectDraft) -> Unit
) {
    var title by remember(project?.id) { mutableStateOf(project?.title.orEmpty()) }
    var description by remember(project?.id) { mutableStateOf(project?.description.orEmpty()) }
    var due by remember(project?.id) { mutableStateOf(project?.dueAt?.let { formatDateTimeInput(it) }.orEmpty()) }
    var status by remember(project?.id) { mutableStateOf(project?.status ?: "ACTIVE") }
    val validDue = due.isBlank() || PlannerValidation.parseDateTime(due) != null
    val statusOptions = PlannerValidation.projectStatuses.map { it to statusLabel(it, arabic) }
    FormDialog(
        title = if (project == null) (if (arabic) "مشروع جديد" else "New project") else (if (arabic) "تعديل المشروع" else "Edit project"),
        onDismiss = onDismiss,
        onConfirm = {
            onSave(ProjectDraft(
                id = project?.id ?: 0L, title = title, description = description,
                dueDateTime = due, status = status
            ))
        },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = title.isNotBlank() && validDue
    ) {
        FormTextField(title, { title = it }, if (arabic) "اسم المشروع" else "Project name")
        FormTextField(description, { description = it }, if (arabic) "الوصف (اختياري)" else "Description (optional)", singleLine = false, minLines = 3)
        DateTimeField(if (arabic) "تاريخ الاستحقاق (اختياري)" else "Due date (optional)", due, { due = it }, arabic)
        DropdownSelector(if (arabic) "الحالة" else "Status", status, statusOptions, { status = it })
    }
}

@Composable
private fun NotesTab(
    notes: List<NoteEntity>,
    arabic: Boolean,
    onEdit: (NoteEntity) -> Unit,
    onPin: (NoteEntity) -> Unit,
    onDelete: (NoteEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ALL") }
    val needle = LocalAssistant.normalize(query).lowercase(Locale.ROOT)
    val categories = listOf("ALL") + PlannerValidation.noteCategories
    val filtered = notes.filter { note ->
        (category == "ALL" || note.category == category) &&
            (needle.isEmpty() ||
                LocalAssistant.normalize(note.title).lowercase(Locale.ROOT).contains(needle) ||
                LocalAssistant.normalize(note.content).lowercase(Locale.ROOT).contains(needle))
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (arabic) "ابحث في الملاحظات" else "Search notes") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
        }
        item {
            ChipRow(
                items = categories.map { it to if (it == "ALL") (if (arabic) "الكل" else "All") else noteCategoryLabel(it, arabic) },
                selected = category,
                onSelect = { category = it }
            )
        }
        if (filtered.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.Note,
                        if (arabic) "مفيش ملاحظات" else "No notes",
                        if (arabic) "سجّل أفكارك واستخدم البحث للوصول السريع." else "Capture ideas and use search to find them fast."
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { note ->
            SurfaceCard(onClick = { onEdit(note) }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        IconButton(onClick = { onPin(note) }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                if (note.isPinned) Icons.Filled.Star else Icons.Outlined.PushPin,
                                contentDescription = if (note.isPinned) (if (arabic) "إلغاء التثبيت" else "Unpin") else (if (arabic) "تثبيت" else "Pin"),
                                tint = if (note.isPinned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onDelete(note) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (note.content.isNotBlank()) {
                        Text(
                            note.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(noteCategoryLabel(note.category, arabic), MaterialTheme.colorScheme.primary)
                        Text(formatDateTime(note.updatedAt, arabic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteEditorDialog(
    note: NoteEntity?,
    projects: List<ProjectEntity>,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (NoteDraft) -> Unit
) {
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var content by remember(note?.id) { mutableStateOf(note?.content.orEmpty()) }
    var category by remember(note?.id) { mutableStateOf(note?.category ?: "GENERAL") }
    var projectId by remember(note?.id) { mutableStateOf(note?.linkedProjectId?.toString() ?: "") }
    val categoryOptions = PlannerValidation.noteCategories.map { it to noteCategoryLabel(it, arabic) }
    val projectOptions = listOf("" to (if (arabic) "بدون مشروع" else "No project")) + projects.map { it.id.toString() to it.title }
    FormDialog(
        title = if (note == null) (if (arabic) "ملاحظة جديدة" else "New note") else (if (arabic) "تعديل الملاحظة" else "Edit note"),
        onDismiss = onDismiss,
        onConfirm = {
            onSave(NoteDraft(
                id = note?.id ?: 0L, title = title, content = content,
                category = category, linkedProjectId = projectId.toLongOrNull()
            ))
        },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = title.isNotBlank()
    ) {
        FormTextField(title, { title = it }, if (arabic) "عنوان الملاحظة" else "Note title")
        FormTextField(content, { content = it }, if (arabic) "اكتب أفكارك..." else "Write your thoughts...", singleLine = false, minLines = 6)
        DropdownSelector(if (arabic) "التصنيف" else "Category", category, categoryOptions, { category = it })
        DropdownSelector(if (arabic) "ربط بمشروع (اختياري)" else "Link to project (optional)", projectId, projectOptions, { projectId = it })
    }
}

@Composable
private fun CalendarTab(
    events: List<PlannerEventEntity>,
    arabic: Boolean,
    onEdit: (PlannerEventEntity) -> Unit,
    onDelete: (PlannerEventEntity) -> Unit
) {
    val now = System.currentTimeMillis()
    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val rangeEnd = todayStart + 30 * 24 * 3_600_000L
    val occurrences = remember(events, todayStart) {
        events.flatMap { event ->
            PlannerValidation.occurrencesBetween(event, todayStart, rangeEnd).map { event to it }
        }.sortedBy { it.second }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                if (arabic) "المواعيد القادمة خلال 30 يومًا" else "Upcoming events over the next 30 days",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (occurrences.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.CalendarMonth,
                        if (arabic) "مفيش مواعيد قادمة" else "No upcoming events",
                        if (arabic) "ضيف موعدًا أو اجتماعًا مع تذكير اختياري." else "Add an event or meeting with an optional reminder."
                    )
                }
            }
        }
        items(occurrences, key = { "${it.first.id}-${it.second}" }) { (event, at) ->
            val calendar = Calendar.getInstance().apply { timeInMillis = at }
            SurfaceCard {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (at < now) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.width(54.dp).padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                SimpleDateFormat("d", Locale.US).format(Date(at)),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                SimpleDateFormat("MMM", if (arabic) Locale("ar") else Locale.US).format(Date(at)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(event.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            SimpleDateFormat("EEEE", if (arabic) Locale("ar") else Locale.US).format(Date(at)) + " · " + formatTime(at, arabic),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (event.description.isNotBlank()) {
                            Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (event.recurrence != "NONE") Pill(recurrenceLabel(event.recurrence, arabic), MaterialTheme.colorScheme.secondary)
                            if (event.reminderMinutes != null) Pill(reminderLabel(event.reminderMinutes, arabic), MaterialTheme.colorScheme.tertiary)
                            if (calendar.get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().get(Calendar.DAY_OF_YEAR)) {
                                if (event.reminderMinutes == null && event.recurrence == "NONE") {
                                    Pill(if (arabic) "النهارده" else "Today", MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    Column {
                        IconButton(onClick = { onEdit(event) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = if (arabic) "تعديل" else "Edit", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDelete(event) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventEditorDialog(
    event: PlannerEventEntity?,
    allEvents: List<PlannerEventEntity>,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (EventDraft) -> Unit
) {
    var title by remember(event?.id) { mutableStateOf(event?.title.orEmpty()) }
    var description by remember(event?.id) { mutableStateOf(event?.description.orEmpty()) }
    var dateTime by remember(event?.id) {
        mutableStateOf(event?.startsAt?.let { formatDateTimeInput(it) }.orEmpty())
    }
    var recurrence by remember(event?.id) { mutableStateOf(event?.recurrence ?: "NONE") }
    var reminder by remember(event?.id) { mutableStateOf(event?.reminderMinutes?.toString() ?: "") }
    val recurrenceOptions = PlannerValidation.recurrences.map { it to recurrenceLabel(it, arabic) }
    val reminderOptions = listOf(
        "" to reminderLabel(null, arabic),
        "0" to reminderLabel(0, arabic),
        "10" to reminderLabel(10, arabic),
        "30" to reminderLabel(30, arabic),
        "60" to reminderLabel(60, arabic),
        "1440" to reminderLabel(1440, arabic)
    )
    val startsAt = PlannerValidation.parseDateTime(dateTime)
    val conflicts = if (startsAt != null) {
        PlannerValidation.conflictCount(allEvents, startsAt, startsAt + 3_600_000L, event?.id)
    } else 0
    FormDialog(
        title = if (event == null) (if (arabic) "موعد جديد" else "New event") else (if (arabic) "تعديل الموعد" else "Edit event"),
        onDismiss = onDismiss,
        onConfirm = {
            onSave(EventDraft(
                id = event?.id ?: 0L, title = title, description = description,
                dateTime = dateTime, recurrence = recurrence,
                reminderMinutes = reminder.toIntOrNull()
            ))
        },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = title.isNotBlank() && startsAt != null
    ) {
        FormTextField(title, { title = it }, if (arabic) "عنوان الموعد" else "Event title")
        FormTextField(description, { description = it }, if (arabic) "تفاصيل (اختياري)" else "Details (optional)", singleLine = false, minLines = 2)
        DateTimeField(if (arabic) "تاريخ ووقت البدء" else "Start date & time", dateTime, { dateTime = it }, arabic, allowClear = false)
        if (conflicts > 0) {
            Surface(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f), shape = MaterialTheme.shapes.medium) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (arabic) "تحذير: في $conflicts موعد تاني متداخل مع الوقت ده." else "Heads up: $conflicts other event overlaps this time.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        DropdownSelector(if (arabic) "التكرار" else "Repeat", recurrence, recurrenceOptions, { recurrence = it })
        DropdownSelector(if (arabic) "التذكير" else "Reminder", reminder, reminderOptions, { reminder = it })
    }
}

@Composable
private fun HabitsTab(
    habits: List<HabitEntity>,
    allCheckIns: List<HabitCheckInEntity>,
    todayCheckIns: List<HabitCheckInEntity>,
    arabic: Boolean,
    onSetDone: (Long, Boolean) -> Unit,
    onDelete: (HabitEntity) -> Unit
) {
    val todayKey = remember { dayKey() }
    val weekStart = remember {
        Calendar.getInstance().apply {
            val offset = (get(Calendar.DAY_OF_WEEK) + 5) % 7
            add(Calendar.DAY_OF_YEAR, -offset)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
    }
    val weekKeys = remember {
        (0..6).map { offset ->
            dayKey((weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) })
        }
    }
    val todayDone = todayCheckIns.map { it.habitId }.toSet()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (habits.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.CheckCircle,
                        if (arabic) "مفيش عادات لسه" else "No habits yet",
                        if (arabic) "ابدأ بعادة صغيرة تقدر تلتزم بيها." else "Start with one small habit you can keep."
                    )
                }
            }
        }
        items(habits, key = { it.id }) { habit ->
            val checkInsForHabit = allCheckIns.filter { it.habitId == habit.id }
            val weekDone = checkInsForHabit.count { it.dateKey in weekKeys }
            val streak = habitStreak(allCheckIns, habit.id)
            val isDoneToday = habit.id in todayDone
            SurfaceCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDoneToday, onCheckedChange = { onSetDone(habit.id, it) })
                        Column(Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (arabic) "التتابع: $streak يوم" else "Streak: $streak days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (habit.reminderMinute != null) {
                                    Text(
                                        "· " + String.format(Locale.US, "%02d:%02d", habit.reminderMinute / 60, habit.reminderMinute % 60),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDelete(habit) }) {
                            Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        weekKeys.forEachIndexed { index, key ->
                            val done = checkInsForHabit.any { it.dateKey == key }
                            val isToday = key == todayKey
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    SimpleDateFormat("EE", if (arabic) Locale("ar") else Locale.US).format(
                                        (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, index) }.time
                                    ).take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    modifier = Modifier.size(26.dp),
                                    shape = CircleShape,
                                    color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isToday) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (done) {
                                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (arabic) "هذا الأسبوع: $weekDone من ${habit.weeklyTarget}" else "This week: $weekDone of ${habit.weeklyTarget}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            if (habit.weeklyTarget == 7) (if (arabic) "كل يوم" else "Daily") else (if (arabic) "${habit.weeklyTarget} أيام" else "${habit.weeklyTarget}×/week"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    ProgressBar(weekDone.toFloat() / habit.weeklyTarget.coerceAtLeast(1))
                }
            }
        }
    }
}

@Composable
private fun HabitEditorDialog(
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableIntStateOf(7) }
    var reminder by remember { mutableStateOf("") }
    val targets = listOf(
        3 to if (arabic) "3 أيام" else "3 days",
        5 to if (arabic) "5 أيام" else "5 days",
        7 to if (arabic) "كل يوم" else "Every day"
    )
    FormDialog(
        title = if (arabic) "عادة جديدة" else "New habit",
        onDismiss = onDismiss,
        onConfirm = {
            val minute = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$").matchEntire(reminder.trim())?.let {
                it.groupValues[1].toInt() * 60 + it.groupValues[2].toInt()
            }
            onSave(title, target, minute)
        },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = title.isNotBlank() && (reminder.isBlank() || Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$").matches(reminder.trim()))
    ) {
        FormTextField(title, { title = it }, if (arabic) "اسم العادة" else "Habit name", placeholder = if (arabic) "مثال: قراءة 10 دقائق" else "e.g. Read 10 minutes")
        Text(if (arabic) "الهدف الأسبوعي" else "Weekly target", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ChipRow(items = targets, selected = target, onSelect = { target = it })
        TimeField(if (arabic) "وقت التذكير (اختياري)" else "Reminder time (optional)", reminder, { reminder = it }, arabic)
        Text(
            if (arabic) "هيوصلك تذكير يومي في الوقت ده طالما العادة مفعّلة." else "You'll get a daily reminder at this time while the habit is active.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
