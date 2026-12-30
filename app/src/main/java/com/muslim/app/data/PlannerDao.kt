package com.muslim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {
    @Query("SELECT * FROM tasks WHERE isArchived = 0 ORDER BY isCompleted ASC, CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END, dueAt ASC, CASE priority WHEN 2 THEN 0 WHEN 1 THEN 1 ELSE 2 END, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity): Long

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTask(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE isArchived = 0")
    suspend fun getActiveTasksSnapshot(): List<TaskEntity>

    @Query("UPDATE tasks SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearProjectFromTasks(projectId: Long)

    @Query("UPDATE notes SET linkedProjectId = NULL WHERE linkedProjectId = :projectId")
    suspend fun clearProjectFromNotes(projectId: Long)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("UPDATE tasks SET isArchived = 1 WHERE isCompleted = 1")
    suspend fun archiveCompletedTasks()

    @Query("SELECT * FROM subtasks ORDER BY createdAt ASC")
    fun observeSubtasks(): Flow<List<SubtaskEntity>>

    @Insert
    suspend fun insertSubtask(subtask: SubtaskEntity): Long

    @Update
    suspend fun updateSubtask(subtask: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE id = :id")
    suspend fun deleteSubtask(id: Long)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksForTask(taskId: Long)

    @Query("SELECT * FROM projects ORDER BY CASE status WHEN 'ACTIVE' THEN 0 WHEN 'PAUSED' THEN 1 ELSE 2 END, createdAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProject(id: Long): ProjectEntity?

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    @Query("SELECT * FROM project_milestones ORDER BY dueAt IS NULL, dueAt ASC, createdAt ASC")
    fun observeMilestones(): Flow<List<MilestoneEntity>>

    @Insert
    suspend fun insertMilestone(milestone: MilestoneEntity): Long

    @Update
    suspend fun updateMilestone(milestone: MilestoneEntity)

    @Query("DELETE FROM project_milestones WHERE id = :id")
    suspend fun deleteMilestone(id: Long)

    @Query("DELETE FROM project_milestones WHERE projectId = :projectId")
    suspend fun deleteMilestonesForProject(projectId: Long)

    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNote(id: Long): NoteEntity?

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("UPDATE notes SET isPinned = :pinned WHERE id = :id")
    suspend fun setNotePinned(id: Long, pinned: Boolean)

    @Query("SELECT * FROM planner_events ORDER BY startsAt ASC")
    fun observeEvents(): Flow<List<PlannerEventEntity>>

    @Insert
    suspend fun insertEvent(event: PlannerEventEntity): Long

    @Update
    suspend fun updateEvent(event: PlannerEventEntity)

    @Query("SELECT * FROM planner_events WHERE id = :id LIMIT 1")
    suspend fun getEvent(id: Long): PlannerEventEntity?

    @Query("DELETE FROM planner_events WHERE id = :id")
    suspend fun deleteEvent(id: Long)

    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId")
    suspend fun deleteHabitCheckIns(habitId: Long)

    @Query("SELECT * FROM habit_checkins ORDER BY dateKey DESC")
    fun observeAllCheckIns(): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_checkins WHERE dateKey = :dateKey")
    fun observeCheckIns(dateKey: String): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_checkins WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey")
    fun observeCheckInsBetween(startDateKey: String, endDateKey: String): Flow<List<HabitCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(checkIn: HabitCheckInEntity): Long

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND dateKey = :dateKey")
    suspend fun deleteCheckIn(habitId: Long, dateKey: String)
}
