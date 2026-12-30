package com.muslim.app.data
import kotlinx.coroutines.flow.Flow

class PlannerRepository(private val dao:PlannerDao) {
    val tasks:Flow<List<TaskEntity>> = dao.observeTasks()
    val projects:Flow<List<ProjectEntity>> = dao.observeProjects()
    val notes:Flow<List<NoteEntity>> = dao.observeNotes()
    val events:Flow<List<PlannerEventEntity>> = dao.observeEvents()
    val habits:Flow<List<HabitEntity>> = dao.observeHabits()
    fun checkIns(dateKey:String):Flow<List<HabitCheckInEntity>> = dao.observeCheckIns(dateKey)

    suspend fun addTask(title:String,description:String="") {
        PlannerValidation.cleanTitle(title)?.let { dao.insertTask(TaskEntity(title=it,description=PlannerValidation.cleanDescription(description))) }
    }
    suspend fun toggleTask(task:TaskEntity) = dao.updateTask(task.copy(isCompleted=!task.isCompleted))
    suspend fun deleteTask(id:Long) = dao.deleteTask(id)
    suspend fun addProject(title:String,description:String="") {
        PlannerValidation.cleanTitle(title)?.let { dao.insertProject(ProjectEntity(title=it,description=PlannerValidation.cleanDescription(description))) }
    }
    suspend fun deleteProject(id:Long) = dao.deleteProject(id)
    suspend fun addNote(title:String,content:String="") {
        PlannerValidation.cleanTitle(title)?.let { dao.insertNote(NoteEntity(title=it,content=content.trim())) }
    }
    suspend fun deleteNote(id:Long) = dao.deleteNote(id)
    suspend fun addEvent(title:String,description:String="") {
        PlannerValidation.cleanTitle(title)?.let { dao.insertEvent(PlannerEventEntity(title=it,description=description.trim(),startsAt=System.currentTimeMillis())) }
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
