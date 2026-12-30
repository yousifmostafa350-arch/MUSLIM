package com.muslim.app.data
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Locale

class PlannerRepository(private val dao:PlannerDao) {
    val tasks:Flow<List<TaskEntity>> = dao.observeTasks()
    val projects:Flow<List<ProjectEntity>> = dao.observeProjects()
    val notes:Flow<List<NoteEntity>> = dao.observeNotes()
    val events:Flow<List<PlannerEventEntity>> = dao.observeEvents()
    val habits:Flow<List<HabitEntity>> = dao.observeHabits()
    fun checkIns(dateKey:String):Flow<List<HabitCheckInEntity>> = dao.observeCheckIns(dateKey)

    private fun parseDateTime(value:String):Long? = try {
        SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).apply { isLenient=false }.parse(value.trim())?.time
    } catch (_:Exception) { null }

    suspend fun saveTask(id:Long=0,title:String,description:String="",priority:Int=1,dueDateTime:String="") {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val due=if(dueDateTime.isBlank()) null else parseDateTime(dueDateTime) ?: return
        dao.updateOrInsertTask(TaskEntity(id=id,title=clean,description=PlannerValidation.cleanDescription(description),priority=priority.coerceIn(0,2),dueAt=due))
    }
    suspend fun toggleTask(task:TaskEntity) = dao.updateTask(task.copy(isCompleted=!task.isCompleted))
    suspend fun deleteTask(id:Long) = dao.deleteTask(id)
    suspend fun addProject(title:String,description:String="") {
        PlannerValidation.cleanTitle(title)?.let { dao.insertProject(ProjectEntity(title=it,description=PlannerValidation.cleanDescription(description))) }
    }
    suspend fun deleteProject(id:Long) = dao.deleteProject(id)
    suspend fun saveNote(id:Long=0,title:String,content:String="") {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val note=NoteEntity(id=id,title=clean,content=content.trim(),updatedAt=System.currentTimeMillis())
        if(id==0L) dao.insertNote(note) else dao.updateNote(note)
    }
    suspend fun deleteNote(id:Long) = dao.deleteNote(id)
    suspend fun saveEvent(id:Long=0,title:String,description:String="",dateTime:String) {
        val clean=PlannerValidation.cleanTitle(title) ?: return
        val starts=parseDateTime(dateTime) ?: return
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
