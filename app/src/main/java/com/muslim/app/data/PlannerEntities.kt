package com.muslim.app.data
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.text.ParsePosition
import java.util.Locale

@Entity(tableName="tasks")
data class TaskEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val description:String="",val dueAt:Long?=null,val priority:Int=1,val isCompleted:Boolean=false,val projectId:Long?=null,val createdAt:Long=System.currentTimeMillis())

@Entity(tableName="projects")
data class ProjectEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val description:String="",val createdAt:Long=System.currentTimeMillis())

@Entity(tableName="notes")
data class NoteEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val content:String="",val updatedAt:Long=System.currentTimeMillis())

@Entity(tableName="planner_events")
data class PlannerEventEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val description:String="",val startsAt:Long,val endsAt:Long?=null,val createdAt:Long=System.currentTimeMillis())

@Entity(tableName="habits")
data class HabitEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val weeklyTarget:Int=7,val createdAt:Long=System.currentTimeMillis(),val isArchived:Boolean=false)

@Entity(tableName="habit_checkins",indices=[Index(value=["habitId","dateKey"],unique=true)])
data class HabitCheckInEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val habitId:Long,val dateKey:String,val completedAt:Long=System.currentTimeMillis())

object PlannerValidation {
    fun cleanTitle(value:String):String? = value.trim().takeIf { it.isNotEmpty() }
    fun cleanDescription(value:String):String = value.trim()
    fun validWeeklyTarget(value:Int):Int = value.coerceIn(1,7)
    fun parseDateTime(value:String):Long? {
        val input=value.trim()
        val format=SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).apply { isLenient=false }
        val position=ParsePosition(0)
        val parsed=format.parse(input,position)
        return if(parsed!=null && position.index==input.length) parsed.time else null
    }
}
