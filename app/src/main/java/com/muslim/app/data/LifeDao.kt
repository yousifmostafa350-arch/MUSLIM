package com.muslim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeDao {
    @Query("SELECT * FROM islamic_daily_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observeIslamicDay(dateKey: String): Flow<IslamicDailyLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveIslamicDay(log: IslamicDailyLogEntity)

    @Query("SELECT * FROM islamic_daily_logs WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey ORDER BY dateKey ASC")
    fun observeIslamicDaysBetween(startDateKey: String, endDateKey: String): Flow<List<IslamicDailyLogEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC LIMIT :limit")
    fun observeRecentFocusSessions(limit: Int = 50): Flow<List<FocusSessionEntity>>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'COMPLETED'")
    fun observeFocusSessionCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(focusedSeconds), 0) / 60 FROM focus_sessions")
    fun observeFocusSessionMinutes(): Flow<Int>

    @Query("SELECT COALESCE(SUM(focusedSeconds), 0) / 60 FROM focus_sessions WHERE completedAt >= :startAt AND completedAt < :endAt")
    fun observeFocusMinutesBetween(startAt: Long, endAt: Long): Flow<Int>

    @Insert
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeQuranBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert
    suspend fun insertQuranBookmark(bookmark: QuranBookmarkEntity): Long

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteQuranBookmark(id: Long)

    @Query("SELECT * FROM dhikr_counts WHERE dateKey = :dateKey")
    fun observeDhikrCounts(dateKey: String): Flow<List<DhikrCountEntity>>

    @Query("SELECT * FROM dhikr_counts WHERE dateKey = :dateKey AND dhikrId = :dhikrId LIMIT 1")
    suspend fun getDhikrCount(dateKey: String, dhikrId: String): DhikrCountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDhikrCount(count: DhikrCountEntity)

    @Query("SELECT * FROM dhikr_counts WHERE dateKey >= :startDateKey AND dateKey <= :endDateKey")
    fun observeDhikrCountsBetween(startDateKey: String, endDateKey: String): Flow<List<DhikrCountEntity>>
}
