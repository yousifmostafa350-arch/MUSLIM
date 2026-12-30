package com.muslim.app.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END, dueAt ASC, createdAt DESC") fun observeTasks():Flow<List<TaskEntity>>
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertTask(task:TaskEntity):Long
    @Query("SELECT * FROM tasks WHERE id=:id LIMIT 1") suspend fun getTask(id:Long):TaskEntity?
    @Query("UPDATE tasks SET projectId=NULL WHERE projectId=:projectId") suspend fun clearProjectFromTasks(projectId:Long)
    @Update suspend fun updateTask(task:TaskEntity)
    @Query("DELETE FROM tasks WHERE id=:id") suspend fun deleteTask(id:Long)

    @Query("SELECT * FROM projects ORDER BY createdAt DESC") fun observeProjects():Flow<List<ProjectEntity>>
    @Insert suspend fun insertProject(project:ProjectEntity):Long
    @Update suspend fun updateProject(project:ProjectEntity)
    @Query("DELETE FROM projects WHERE id=:id") suspend fun deleteProject(id:Long)

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC") fun observeNotes():Flow<List<NoteEntity>>
    @Insert suspend fun insertNote(note:NoteEntity):Long
    @Update suspend fun updateNote(note:NoteEntity)
    @Query("DELETE FROM notes WHERE id=:id") suspend fun deleteNote(id:Long)

    @Query("SELECT * FROM planner_events ORDER BY startsAt ASC") fun observeEvents():Flow<List<PlannerEventEntity>>
    @Insert suspend fun insertEvent(event:PlannerEventEntity):Long
    @Update suspend fun updateEvent(event:PlannerEventEntity)
    @Query("DELETE FROM planner_events WHERE id=:id") suspend fun deleteEvent(id:Long)

    @Query("SELECT * FROM habits WHERE isArchived=0 ORDER BY createdAt DESC") fun observeHabits():Flow<List<HabitEntity>>
    @Insert suspend fun insertHabit(habit:HabitEntity):Long
    @Query("DELETE FROM habits WHERE id=:id") suspend fun deleteHabit(id:Long)

    @Query("SELECT * FROM habit_checkins ORDER BY dateKey DESC") fun observeAllCheckIns():Flow<List<HabitCheckInEntity>>
    @Query("SELECT * FROM habit_checkins WHERE dateKey=:dateKey") fun observeCheckIns(dateKey:String):Flow<List<HabitCheckInEntity>>
    @Query("SELECT * FROM habit_checkins WHERE dateKey>=:startDateKey AND dateKey<=:endDateKey") fun observeCheckInsBetween(startDateKey:String,endDateKey:String):Flow<List<HabitCheckInEntity>>
    @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insertCheckIn(checkIn:HabitCheckInEntity):Long
    @Query("DELETE FROM habit_checkins WHERE habitId=:habitId AND dateKey=:dateKey") suspend fun deleteCheckIn(habitId:Long,dateKey:String)

    @Query("SELECT * FROM islamic_daily_logs WHERE dateKey=:dateKey LIMIT 1") fun observeIslamicDay(dateKey:String):Flow<IslamicDailyLogEntity?>
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun saveIslamicDay(log:IslamicDailyLogEntity)
    @Query("SELECT COUNT(*) FROM focus_sessions") fun observeFocusSessionCount():Flow<Int>
    @Query("SELECT COALESCE(SUM(durationMinutes),0) FROM focus_sessions") fun observeFocusSessionMinutes():Flow<Int>
    @Query("SELECT * FROM islamic_daily_logs WHERE dateKey>=:startDateKey AND dateKey<=:endDateKey ORDER BY dateKey ASC") fun observeIslamicDaysBetween(startDateKey:String,endDateKey:String):Flow<List<IslamicDailyLogEntity>>
    @Insert suspend fun insertFocusSession(session:FocusSessionEntity):Long
}
