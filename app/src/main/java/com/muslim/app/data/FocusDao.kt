package com.muslim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    // ----- Profile -----
    @Query("SELECT * FROM focus_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<FocusProfileEntity?>

    @Query("SELECT * FROM focus_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): FocusProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfile(profile: FocusProfileEntity)

    @Update
    suspend fun updateProfile(profile: FocusProfileEntity)

    // ----- Focus sessions -----
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC LIMIT :limit")
    fun observeSessions(limit: Int = 120): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC LIMIT :limit")
    suspend fun recentSessions(limit: Int): List<FocusSessionEntity>

    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    suspend fun allSessions(): List<FocusSessionEntity>

    @Query("SELECT * FROM focus_sessions WHERE sessionKey = :key LIMIT 1")
    suspend fun sessionByKey(key: String): FocusSessionEntity?

    @Insert
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Query("SELECT COALESCE(SUM(coinsAwarded), 0) FROM focus_sessions WHERE dayKey = :dayKey")
    suspend fun coinsFromSessionsOn(dayKey: String): Int

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'COMPLETED'")
    suspend fun completedSessionCount(): Int

    @Query("SELECT COALESCE(SUM(focusedSeconds), 0) FROM focus_sessions")
    suspend fun totalFocusedSeconds(): Int

    @Query("SELECT COALESCE(MAX(plannedMinutes), 0) FROM focus_sessions WHERE status = 'COMPLETED'")
    suspend fun longestCompletedMinutes(): Int

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'COMPLETED' AND deepFocus = 1")
    suspend fun deepCompletedCount(): Int

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE isEarly = 1")
    suspend fun earlySessionCount(): Int

    @Query("SELECT COALESCE(SUM(focusedSeconds), 0) FROM focus_sessions WHERE dayKey = :dayKey")
    suspend fun focusedSecondsOn(dayKey: String): Int

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE dayKey = :dayKey")
    suspend fun sessionCountOn(dayKey: String): Int

    @Query("SELECT COALESCE(SUM(coinsAwarded), 0) FROM focus_sessions WHERE dayKey = :dayKey")
    suspend fun coinsEarnedOn(dayKey: String): Int

    @Query("SELECT dayKey AS dayKey, COALESCE(SUM(focusedSeconds), 0) AS seconds, COUNT(*) AS sessions FROM focus_sessions GROUP BY dayKey ORDER BY dayKey ASC")
    fun observeDailyFocus(): Flow<List<DailyFocusRow>>

    @Query(
        "SELECT COUNT(*) AS totalSessions, " +
            "COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completedSessions, " +
            "COALESCE(SUM(focusedSeconds), 0) AS totalFocusedSeconds, " +
            "COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN plannedMinutes ELSE 0 END), 0) AS completedPlannedMinutes, " +
            "COALESCE(MAX(CASE WHEN status = 'COMPLETED' THEN plannedMinutes ELSE 0 END), 0) AS longestCompletedMinutes, " +
            "COALESCE(SUM(CASE WHEN status = 'COMPLETED' AND deepFocus = 1 THEN 1 ELSE 0 END), 0) AS deepCompletedSessions, " +
            "COALESCE(SUM(CASE WHEN isEarly = 1 THEN 1 ELSE 0 END), 0) AS earlySessions " +
            "FROM focus_sessions"
    )
    fun observeLifetimeTotals(): Flow<FocusLifetimeTotals>

    // ----- City items -----
    @Query("SELECT * FROM city_items ORDER BY purchasedAt ASC, id ASC")
    fun observeCityItems(): Flow<List<CityItemEntity>>

    @Query("SELECT * FROM city_items ORDER BY purchasedAt ASC, id ASC")
    suspend fun cityItems(): List<CityItemEntity>

    @Query("SELECT * FROM city_items WHERE id = :id LIMIT 1")
    suspend fun cityItem(id: Long): CityItemEntity?

    @Insert
    suspend fun insertCityItem(item: CityItemEntity): Long

    @Update
    suspend fun updateCityItem(item: CityItemEntity)

    @Query("DELETE FROM city_items WHERE id = :id")
    suspend fun deleteCityItem(id: Long)

    @Query("SELECT COUNT(DISTINCT itemId) FROM city_items")
    suspend fun distinctPurchasedTypes(): Int

    // ----- Achievements -----
    @Query("SELECT * FROM focus_achievements ORDER BY unlockedAt DESC")
    fun observeAchievements(): Flow<List<FocusAchievementEntity>>

    @Query("SELECT * FROM focus_achievements")
    suspend fun achievements(): List<FocusAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: FocusAchievementEntity): Long

    // ----- Reward ledger -----
    @Query("SELECT * FROM focus_reward_events ORDER BY createdAt DESC LIMIT :limit")
    fun observeRewardEvents(limit: Int = 40): Flow<List<RewardEventEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRewardEvent(event: RewardEventEntity): Long
}
