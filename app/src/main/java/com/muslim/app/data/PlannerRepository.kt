package com.muslim.app.data
import kotlinx.coroutines.flow.Flow

class PlannerRepository(private val dao:PlannerDao) {
    val tasks:Flow<List<TaskEntity>> = dao.observeTasks()
    val projects:Flow<List<ProjectEntity>> = dao.observeProjects()
    val notes:Flow<List<NoteEntity>> = dao.observeNotes()
    val events:Flow<List<PlannerEventEntity>> = dao.observeEvents()
    val habits:Flow<List<HabitEntity>> = dao.observeHabits()
    val allCheckIns:Flow<List<HabitCheckInEntity>> = dao.observeAllCheckIns()
    fun checkIns(dateKey:String):Flow<List<HabitCheckInEntity>> = dao.observeCheckIns(dateKey)
    fun islamicDay(dateKey:String):Flow<IslamicDailyLogEntity?> = dao.observeIslamicDay(dateKey)
    val focusSessionCount:Flow<Int> = dao.observeFocusSessionCount()
    val focusSessionMinutes:Flow<Int> = dao.observeFocusSessionMinutes()
    fun islamicDaysBetween(startDateKey:String,endDateKey:String):Flow<List<IslamicDailyLogEntity>> = dao.observeIslamicDaysBetween(startDateKey,endDateKey)
    suspend fun saveIslamicDay(log:IslamicDailyLogEntity) = dao.saveIslamicDay(log.copy(updatedAt=System.currentTimeMillis()))
    suspend fun recordFocusSession(minutes:Int) { if(minutes>0) dao.insertFocusSession(FocusSessionEntity(durationMinutes=minutes)) }
    fun checkInsBetween(startDateKey:String,endDateKey:String):Flow<List<HabitCheckInEntity>> = dao.observeCheckInsBetween(startDateKey,endDateKey)

    suspend fun saveTask(id:Long=0,title:String,description:String="",priority:Int=1,dueDateTime:String="",projectId:Long?=null) {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val due=if(dueDateTime.isBlank()) null else PlannerValidation.parseDateTime(dueDateTime) ?: return
        val old=if(id==0L) null else dao.getTask(id)
        dao.upsertTask(TaskEntity(id=id,title=clean,description=PlannerValidation.cleanDescription(description),priority=priority.coerceIn(0,2),dueAt=due,projectId=projectId,isCompleted=old?.isCompleted?:false,createdAt=old?.createdAt?:System.currentTimeMillis()))
    }
    suspend fun toggleTask(task:TaskEntity) = dao.updateTask(task.copy(isCompleted=!task.isCompleted))
    suspend fun deleteTask(id:Long) = dao.deleteTask(id)
    suspend fun saveProject(id:Long=0,title:String,description:String="") {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val project=ProjectEntity(id=id,title=clean,description=PlannerValidation.cleanDescription(description))
        if(id==0L) dao.insertProject(project) else dao.updateProject(project)
    }
    suspend fun deleteProject(id:Long) { dao.clearProjectFromTasks(id); dao.deleteProject(id) }
    suspend fun saveNote(id:Long=0,title:String,content:String="") {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val note=NoteEntity(id=id,title=clean,content=content.trim(),updatedAt=System.currentTimeMillis())
        if(id==0L) dao.insertNote(note) else dao.updateNote(note)
    }
    suspend fun deleteNote(id:Long) = dao.deleteNote(id)
    suspend fun saveEvent(id:Long=0,title:String,description:String="",dateTime:String) {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val starts=PlannerValidation.parseDateTime(dateTime) ?: return
        val event=PlannerEventEntity(id=id,title=clean,description=description.trim(),startsAt=starts)
        if(id==0L) dao.insertEvent(event) else dao.updateEvent(event)
    }
    suspend fun deleteEvent(id:Long) = dao.deleteEvent(id)
    suspend fun addHabit(title:String,weeklyTarget:Int=7) {
        PlannerValidation.cleanTitle(title)?.let { dao.insertHabit(HabitEntity(title=it,weeklyTarget=PlannerValidation.validWeeklyTarget(weeklyTarget))) }
    }
    suspend fun deleteHabit(id:Long) = dao.deleteHabit(id)
    suspend fun setHabitDone(habitId:Long,dateKey:String,done:Boolean) {
        if(done) dao.insertCheckIn(HabitCheckInEntity(habitId=habitId,dateKey=dateKey)) else dao.deleteCheckIn(habitId,dateKey)
    }
}
