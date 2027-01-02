package com.muslim.app.focus

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.notifications.NotificationCenter
import com.muslim.app.notifications.NotificationPolicy
import com.muslim.app.notifications.NotificationSettingsStore
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lightweight periodic check that sends at most one gentle focus reminder (if nothing was focused
 * today during the late-morning window) and one daily summary (evening, only when the user focused).
 * Respects notification toggles and quiet hours through NotificationCenter.
 */
class FocusReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val context = applicationContext
            val settings = NotificationPolicyPrefs.read(context)
            val now = Calendar.getInstance()
            val hour = now.get(Calendar.HOUR_OF_DAY)
            val todayKey = FocusTime.dayKey(System.currentTimeMillis())
            val db = MuslimDatabase.getInstance(context)
            val repository = FocusRepository(context, db)
            val arabic = settings.arabic
            val dayStart = FocusTime.startOfDay(System.currentTimeMillis())
            val dayEnd = dayStart + FocusTime.DAY_MILLIS

            val reminderWindow = hour in 10..15
            val summaryWindow = hour in 18..22
            if (!reminderWindow && !summaryWindow) return@withContext Result.success()

            val secondsToday = repository.focusedSecondsOn(todayKey)
            val sessionsToday = repository.sessionCountOn(todayKey)
            val coinsToday = repository.coinsEarnedOn(todayKey)

            if (reminderWindow && secondsToday == 0 && FocusPrefs.lastReminderDay(context) != todayKey) {
                val send = FocusPrefs.readSettings(context).remindersEnabled
                if (send) {
                    val delivered = NotificationCenter.send(
                        context = context,
                        dao = db.inboxDao(),
                        type = NotificationPolicy.TYPE_FOCUS,
                        notificationId = 7201,
                        title = if (arabic) "مدينتك تنتظرك" else "Your city is waiting",
                        body = if (arabic) {
                            "جلسة تركيز واحدة اليوم تكفي لتبدأ البناء. ابدأ جلسة 25 دقيقة الآن."
                        } else {
                            "One focus session today is enough to start building. Start a 25-minute session now."
                        },
                        arabic = arabic
                    )
                    if (delivered) FocusPrefs.setLastReminderDay(context, todayKey)
                }
            } else if (summaryWindow && secondsToday > 0 && FocusPrefs.lastSummaryDay(context) != todayKey) {
                val send = FocusPrefs.readSettings(context).dailySummaryEnabled
                if (send) {
                    val minutes = secondsToday / 60
                    val delivered = NotificationCenter.send(
                        context = context,
                        dao = db.inboxDao(),
                        type = NotificationPolicy.TYPE_FOCUS,
                        notificationId = 7202,
                        title = if (arabic) "ملخص تركيزك اليوم" else "Your focus summary today",
                        body = if (arabic) {
                            "ركّزت $minutes دقيقة في $sessionsToday جلسة وحصلت على $coinsToday عملة. أحسنت!"
                        } else {
                            "You focused $minutes minutes across $sessionsToday session(s) and earned $coinsToday coins. Well done!"
                        },
                        arabic = arabic
                    )
                    if (delivered) FocusPrefs.setLastSummaryDay(context, todayKey)
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private object NotificationPolicyPrefs {
        fun read(context: Context) = NotificationSettingsStore.read(context)
    }
}
