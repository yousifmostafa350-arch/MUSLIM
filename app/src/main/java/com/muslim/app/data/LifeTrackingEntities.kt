package com.muslim.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "islamic_daily_logs")
data class IslamicDailyLogEntity(
    @PrimaryKey val dateKey: String,
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val quranPages: Int = 0,
    val morningAdhkar: Int = 0,
    val eveningAdhkar: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationMinutes: Int,
    val completedAt: Long = System.currentTimeMillis()
)
