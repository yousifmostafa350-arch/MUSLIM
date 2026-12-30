package com.muslim.app.data
import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities=[DashboardEntity::class,DashboardWidgetEntity::class,TaskEntity::class,ProjectEntity::class,NoteEntity::class,PlannerEventEntity::class,HabitEntity::class,HabitCheckInEntity::class,IslamicDailyLogEntity::class,FocusSessionEntity::class],version=3,exportSchema=false)
abstract class MuslimDatabase:RoomDatabase() {
    abstract fun dashboardDao():DashboardDao
    abstract fun plannerDao():PlannerDao
    companion object {
        private val MIGRATION_1_2=object:Migration(1,2) {
            override fun migrate(db:SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS tasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, dueAt INTEGER, priority INTEGER NOT NULL, isCompleted INTEGER NOT NULL, projectId INTEGER, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS projects (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, startsAt INTEGER NOT NULL, endsAt INTEGER, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, weeklyTarget INTEGER NOT NULL, createdAt INTEGER NOT NULL, isArchived INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habit_checkins (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, habitId INTEGER NOT NULL, dateKey TEXT NOT NULL, completedAt INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_checkins_habitId_dateKey ON habit_checkins (habitId,dateKey)")
            }
        }
        private val MIGRATION_2_3=object:Migration(2,3) {
            override fun migrate(db:SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS islamic_daily_logs (dateKey TEXT NOT NULL PRIMARY KEY, fajr INTEGER NOT NULL, dhuhr INTEGER NOT NULL, asr INTEGER NOT NULL, maghrib INTEGER NOT NULL, isha INTEGER NOT NULL, quranPages INTEGER NOT NULL, morningAdhkar INTEGER NOT NULL, eveningAdhkar INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, durationMinutes INTEGER NOT NULL, completedAt INTEGER NOT NULL)")
            }
        }
        @Volatile private var instance:MuslimDatabase?=null
        fun getInstance(context:Context):MuslimDatabase=instance?: synchronized(this) {
            instance?:Room.databaseBuilder(context.applicationContext,MuslimDatabase::class.java,"muslim.db").addMigrations(MIGRATION_1_2,MIGRATION_2_3).build().also { instance=it }
        }
    }
}
