package com.muslim.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueAt: Long? = null,
    val priority: Int = 1,
    val isCompleted: Boolean = false,
    val projectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val category: String = "",
    @ColumnInfo(defaultValue = "''") val tags: String = "",
    @ColumnInfo(defaultValue = "0") val isArchived: Boolean = false,
    @ColumnInfo(defaultValue = "'NONE'") val recurrence: String = "NONE"
)

@Entity(tableName = "subtasks")
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val title: String,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    @ColumnInfo(defaultValue = "'ACTIVE'") val status: String = "ACTIVE"
)

@Entity(tableName = "project_milestones")
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val dueAt: Long? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "'GENERAL'") val category: String = "GENERAL",
    @ColumnInfo(defaultValue = "0") val isPinned: Boolean = false,
    val linkedProjectId: Long? = null,
    val linkedTaskId: Long? = null
)

@Entity(tableName = "planner_events")
data class PlannerEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val startsAt: Long,
    val endsAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "'NONE'") val recurrence: String = "NONE",
    val reminderMinutes: Int? = null
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val weeklyTarget: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val reminderMinute: Int? = null
)

@Entity(tableName = "habit_checkins", indices = [Index(value = ["habitId", "dateKey"], unique = true)])
data class HabitCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateKey: String,
    val completedAt: Long = System.currentTimeMillis()
)

data class TaskDraft(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: Int = 1,
    val dueDateTime: String = "",
    val projectId: Long? = null,
    val category: String = "",
    val tags: String = "",
    val recurrence: String = "NONE"
)

data class ProjectDraft(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateTime: String = "",
    val status: String = "ACTIVE"
)

data class NoteDraft(
    val id: Long = 0,
    val title: String,
    val content: String = "",
    val category: String = "GENERAL",
    val linkedProjectId: Long? = null
)

data class EventDraft(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dateTime: String,
    val recurrence: String = "NONE",
    val reminderMinutes: Int? = null
)

object PlannerValidation {
    val recurrences = listOf("NONE", "DAILY", "WEEKLY", "MONTHLY")
    val projectStatuses = listOf("ACTIVE", "PAUSED", "COMPLETED", "ARCHIVED")
    val noteCategories = listOf("GENERAL", "WORK", "STUDY", "PERSONAL", "ISLAMIC")

    fun cleanTitle(value: String): String? = value.trim().takeIf { it.isNotEmpty() }

    fun cleanDescription(value: String): String = value.trim()

    fun validWeeklyTarget(value: Int): Int = value.coerceIn(1, 7)

    fun cleanRecurrence(value: String): String = if (value in recurrences) value else "NONE"

    fun cleanProjectStatus(value: String): String = if (value in projectStatuses) value else "ACTIVE"

    fun cleanCategory(value: String): String {
        val trimmed = value.trim().take(24)
        return trimmed.ifEmpty { "GENERAL" }
    }

    fun cleanTags(value: String): String = value.split(',', '،')
        .map { it.trim().trimStart('#') }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(12)
        .joinToString(", ")

    fun parseDateTime(value: String): Long? {
        val input = value.trim()
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { isLenient = false }
        val position = ParsePosition(0)
        val parsed = format.parse(input, position)
        return if (parsed != null && position.index == input.length) parsed.time else null
    }

    fun formatDateTime(value: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(java.util.Date(value))

    fun nextRecurrence(fromMillis: Long, recurrence: String): Long? {
        val calendar = Calendar.getInstance().apply { timeInMillis = fromMillis }
        return when (cleanRecurrence(recurrence)) {
            "DAILY" -> calendar.apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
            "WEEKLY" -> calendar.apply { add(Calendar.WEEK_OF_YEAR, 1) }.timeInMillis
            "MONTHLY" -> calendar.apply { add(Calendar.MONTH, 1) }.timeInMillis
            else -> null
        }
    }

    /** Expands a recurring event into occurrences that overlap [rangeStart, rangeEnd]. */
    fun occurrencesBetween(event: PlannerEventEntity, rangeStart: Long, rangeEnd: Long): List<Long> {
        if (event.recurrence == "NONE") {
            return if (event.startsAt in rangeStart until rangeEnd) listOf(event.startsAt) else emptyList()
        }
        val result = mutableListOf<Long>()
        var cursor = event.startsAt
        if (cursor < rangeStart) {
            var guard = 0
            while (cursor < rangeStart && guard++ < 2000) {
                cursor = nextRecurrence(cursor, event.recurrence) ?: return emptyList()
            }
        }
        var guard = 0
        while (cursor < rangeEnd && guard++ < 400) {
            if (cursor >= rangeStart) result.add(cursor)
            cursor = nextRecurrence(cursor, event.recurrence) ?: break
        }
        return result
    }

    fun overlaps(
        startA: Long,
        endA: Long,
        startB: Long,
        endB: Long
    ): Boolean = startA < endB && startB < endA

    fun conflictCount(events: List<PlannerEventEntity>, startsAt: Long, endsAt: Long, ignoreId: Long? = null): Int {
        val rangeStart = startsAt
        val rangeEnd = endsAt
        return events.filter { it.id != ignoreId }.sumOf { event ->
            val eventEnd = event.endsAt ?: (event.startsAt + 60 * 60_000L)
            val duration = (eventEnd - event.startsAt).coerceAtLeast(0L)
            // Include occurrences that started before rangeStart but still overlap it.
            occurrencesBetween(event, rangeStart - duration, rangeEnd).count { occurrence ->
                val occurrenceEnd = occurrence + duration
                overlaps(startsAt, endsAt, occurrence, occurrenceEnd)
            }
        }
    }
}

fun habitStreak(checkIns: List<HabitCheckInEntity>, habitId: Long, now: Calendar = Calendar.getInstance()): Int {
    val dates = checkIns.asSequence().filter { it.habitId == habitId }.map { it.dateKey }.toSet()
    val cursor = (now.clone() as Calendar)
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val today = format.format(cursor.time)
    if (today !in dates) cursor.add(Calendar.DAY_OF_YEAR, -1)
    var streak = 0
    while (format.format(cursor.time) in dates && streak < 3660) {
        streak++
        cursor.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}
