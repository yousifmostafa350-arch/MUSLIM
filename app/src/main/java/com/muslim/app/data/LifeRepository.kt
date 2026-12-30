package com.muslim.app.data

import kotlinx.coroutines.flow.Flow

class LifeRepository(private val dao: LifeDao) {
    fun islamicDay(dateKey: String): Flow<IslamicDailyLogEntity?> = dao.observeIslamicDay(dateKey)
    fun islamicDaysBetween(startDateKey: String, endDateKey: String): Flow<List<IslamicDailyLogEntity>> =
        dao.observeIslamicDaysBetween(startDateKey, endDateKey)

    fun recentFocusSessions(limit: Int = 50): Flow<List<FocusSessionEntity>> = dao.observeRecentFocusSessions(limit)
    val focusSessionCount: Flow<Int> = dao.observeFocusSessionCount()
    val focusSessionMinutes: Flow<Int> = dao.observeFocusSessionMinutes()

    suspend fun saveIslamicDay(log: IslamicDailyLogEntity) =
        dao.saveIslamicDay(log.copy(updatedAt = System.currentTimeMillis()))

    suspend fun recordFocusSession(minutes: Int, taskId: Long? = null): Boolean {
        if (minutes <= 0) return false
        dao.insertFocusSession(FocusSessionEntity(durationMinutes = minutes.coerceIn(1, 300), taskId = taskId))
        return true
    }

    val quranBookmarks: Flow<List<QuranBookmarkEntity>> = dao.observeQuranBookmarks()

    suspend fun addQuranBookmark(surahName: String, ayahNumber: Int, note: String): Boolean {
        val cleanSurah = surahName.trim()
        if (cleanSurah.isEmpty() || ayahNumber <= 0) return false
        dao.insertQuranBookmark(QuranBookmarkEntity(
            surahName = cleanSurah.take(60),
            ayahNumber = ayahNumber,
            note = note.trim().take(300)
        ))
        return true
    }

    suspend fun deleteQuranBookmark(id: Long) = dao.deleteQuranBookmark(id)

    fun dhikrCounts(dateKey: String): Flow<List<DhikrCountEntity>> = dao.observeDhikrCounts(dateKey)

    suspend fun incrementDhikr(dateKey: String, dhikrId: String, delta: Int): Int {
        val current = dao.getDhikrCount(dateKey, dhikrId)?.count ?: 0
        val next = (current + delta).coerceIn(0, 9999)
        dao.saveDhikrCount(DhikrCountEntity(dateKey = dateKey, dhikrId = dhikrId, count = next))
        return next
    }

    suspend fun resetDhikr(dateKey: String, dhikrId: String) {
        dao.saveDhikrCount(DhikrCountEntity(dateKey = dateKey, dhikrId = dhikrId, count = 0))
    }
}
