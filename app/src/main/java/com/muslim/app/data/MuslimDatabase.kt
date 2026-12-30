package com.muslim.app.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities=[DashboardEntity::class, DashboardWidgetEntity::class], version=1, exportSchema=false)
abstract class MuslimDatabase : RoomDatabase() {
    abstract fun dashboardDao(): DashboardDao
    companion object {
        @Volatile private var instance: MuslimDatabase? = null
        fun getInstance(context: Context): MuslimDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MuslimDatabase::class.java, "muslim.db").build().also { instance = it }
        }
    }
}
