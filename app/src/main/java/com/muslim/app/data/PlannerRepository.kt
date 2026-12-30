package com.muslim.app.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class PlannerRepository(private val dao: PlannerDao) {
    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val subtasks: Flow<List<SubtaskEntity>> = dao.observeSubtasks()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val milestones: Flow<List<MilestoneEntity>> = dao.observeMilestones()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val events: Flow<List<PlannerEventEntity>> = dao.observeEvents()
    val habits: Flow<List<HabitEntity>> = dao.observeHabits()
    val allCheckIns: Flow<List<HabitCheckInEntity>> = dao.observeAllCheckIns()

    fun checkIns(dateKey: String): Flow<List<HabitCheckInEntity>> = dao.observeCheckIns(dateKey)
    fun checkInsBetween(startDateKey: String, endDateKey: String): Flow<List<HabitCheckInEntity>> =
        dao.observeCheckInsBetween(startDateKey, endDateKey)

    suspend fun task(id: Long): TaskEntity? = dao.getTask(id)
    suspend fun project(id: Long): ProjectEntity? = dao.getProject(id)
    suspend fun note(id: Long): NoteEntity? = dao.getNote(id)
    suspend fun event(id: Long): PlannerEventEntity? = dao.getEvent(id)

    suspend fun saveTask(draft: TaskDraft): Long? {
        val clean = PlannerValidation.cleanTitle(draft.title) ?: return null
        val due = if (draft.dueDateTime.isBlank()) null else PlannerValidation.parseDateTime(draft.dueDateTime) ?: return null
        val old = if (draft.id == 0L) null else dao.getTask(draft.id)
        val task = TaskEntity(
            id = draft.id,
            title = clean,
            description = PlannerValidation.cleanDescription(draft.description),
            dueAt = due,
            priority = draft.priority.coerceIn(0, 2),
            projectId = draft.projectId,
            isCompleted = old?.isCompleted ?: false,
            createdAt = old?.createdAt ?: System.currentTimeMillis(),
            category = PlannerValidation.cleanCategory(draft.category),
            tags = PlannerValidation.cleanTags(draft.tags),
            isArchived = old?.isArchived ?: false,
            recurrence = PlannerValidation.cleanRecurrence(draft.recurrence)
        )
        return dao.upsertTask(task)
    }

    /** Returns true when the task became completed. Recurring tasks spawn their next occurrence. */
    suspend fun toggleTask(task: TaskEntity): Boolean {
        val updated = task.copy(isCompleted = !task.isCompleted)
        dao.updateTask(updated)
        if (updated.isCompleted) {
            val next = PlannerValidation.nextRecurrence(task.dueAt ?: System.currentTimeMillis(), task.recurrence)
            if (next != null && task.recurrence != "NONE") {
                dao.upsertTask(task.copy(
                    id = 0,
                    isCompleted = false,
                    dueAt = next,
                    createdAt = System.currentTimeMillis()
                ))
            }
        }
        return updated.isCompleted
    }

    suspend fun deleteTask(id: Long) {
        dao.deleteSubtasksForTask(id)
        dao.deleteTask(id)
    }

    suspend fun archiveCompletedTasks() = dao.archiveCompletedTasks()

    suspend fun addSubtask(taskId: Long, title: String): Long? {
        val clean = PlannerValidation.cleanTitle(title) ?: return null
        return dao.insertSubtask(SubtaskEntity(taskId = taskId, title = clean))
    }

    suspend fun toggleSubtask(subtask: SubtaskEntity) {
        dao.updateSubtask(subtask.copy(isDone = !subtask.isDone))
    }

    suspend fun deleteSubtask(id: Long) = dao.deleteSubtask(id)

    suspend fun saveProject(draft: ProjectDraft): Long? {
        val clean = PlannerValidation.cleanTitle(draft.title) ?: return null
        val due = if (draft.dueDateTime.isBlank()) null else PlannerValidation.parseDateTime(draft.dueDateTime) ?: return null
        val old = if (draft.id == 0L) null else dao.getProject(draft.id)
        val project = ProjectEntity(
            id = draft.id,
            title = clean,
            description = PlannerValidation.cleanDescription(draft.description),
            createdAt = old?.createdAt ?: System.currentTimeMillis(),
            dueAt = due,
            status = PlannerValidation.cleanProjectStatus(draft.status)
        )
        return if (draft.id == 0L) dao.insertProject(project) else {
            dao.updateProject(project)
            draft.id
        }
    }

    suspend fun deleteProject(id: Long) {
        dao.clearProjectFromTasks(id)
        dao.clearProjectFromNotes(id)
        dao.deleteMilestonesForProject(id)
        dao.deleteProject(id)
    }

    suspend fun addMilestone(projectId: Long, title: String, dueDateTime: String = ""): Long? {
        val clean = PlannerValidation.cleanTitle(title) ?: return null
        val due = if (dueDateTime.isBlank()) null else PlannerValidation.parseDateTime(dueDateTime) ?: return null
        return dao.insertMilestone(MilestoneEntity(projectId = projectId, title = clean, dueAt = due))
    }

    suspend fun toggleMilestone(milestone: MilestoneEntity) {
        dao.updateMilestone(milestone.copy(isDone = !milestone.isDone))
    }

    suspend fun deleteMilestone(id: Long) = dao.deleteMilestone(id)

    suspend fun saveNote(draft: NoteDraft): Long? {
        val clean = PlannerValidation.cleanTitle(draft.title) ?: return null
        val old = if (draft.id == 0L) null else dao.getNote(draft.id)
        val note = NoteEntity(
            id = draft.id,
            title = clean,
            content = draft.content.trim(),
            updatedAt = System.currentTimeMillis(),
            category = PlannerValidation.cleanCategory(draft.category),
            isPinned = old?.isPinned ?: false,
            linkedProjectId = draft.linkedProjectId,
            linkedTaskId = old?.linkedTaskId
        )
        return if (draft.id == 0L) dao.insertNote(note) else {
            dao.updateNote(note)
            draft.id
        }
    }

    suspend fun setNotePinned(id: Long, pinned: Boolean) = dao.setNotePinned(id, pinned)

    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    suspend fun saveEvent(draft: EventDraft): Long? {
        val clean = PlannerValidation.cleanTitle(draft.title) ?: return null
        val starts = PlannerValidation.parseDateTime(draft.dateTime) ?: return null
        val old = if (draft.id == 0L) null else dao.getEvent(draft.id)
        val event = PlannerEventEntity(
            id = draft.id,
            title = clean,
            description = draft.description.trim(),
            startsAt = starts,
            endsAt = starts + 60 * 60_000L,
            createdAt = old?.createdAt ?: System.currentTimeMillis(),
            recurrence = PlannerValidation.cleanRecurrence(draft.recurrence),
            reminderMinutes = draft.reminderMinutes?.coerceIn(0, 10_080)
        )
        return if (draft.id == 0L) dao.insertEvent(event) else {
            dao.updateEvent(event)
            draft.id
        }
    }

    suspend fun deleteEvent(id: Long) = dao.deleteEvent(id)

    suspend fun addHabit(title: String, weeklyTarget: Int = 7, reminderMinute: Int? = null): Long? {
        val clean = PlannerValidation.cleanTitle(title) ?: return null
        val reminder = reminderMinute?.takeIf { it in 0..1439 }
        return dao.insertHabit(HabitEntity(
            title = clean,
            weeklyTarget = PlannerValidation.validWeeklyTarget(weeklyTarget),
            reminderMinute = reminder
        ))
    }

    suspend fun deleteHabit(id: Long) {
        dao.deleteHabitCheckIns(id)
        dao.deleteHabit(id)
    }

    /** Returns true when this call created a new check-in. */
    suspend fun setHabitDone(habitId: Long, dateKey: String, done: Boolean): Boolean {
        return if (done) dao.insertCheckIn(HabitCheckInEntity(habitId = habitId, dateKey = dateKey)) != -1L
        else {
            dao.deleteCheckIn(habitId, dateKey)
            false
        }
    }

    /** Tasks that are incomplete and past their due time. */
    suspend fun overdueTasks(now: Long = System.currentTimeMillis()): List<TaskEntity> {
        val all = dao.observeTasks()
        // A one-shot snapshot is easier through a dedicated query; keep DAO flow as source of truth for UI.
        return dao.getActiveTasksSnapshot().filter { !it.isCompleted && it.dueAt != null && it.dueAt < now }
    }
}

fun dayKey(calendar: Calendar = Calendar.getInstance()): String =
    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(calendar.time)
