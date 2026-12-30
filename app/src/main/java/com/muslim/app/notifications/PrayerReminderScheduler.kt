package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.data.PrayerMethods
import com.muslim.app.data.PrayerTimesCalculator
import com.muslim.app.data.cityTimeZoneOffsetHours
import com.muslim.app.data.findPrayerCity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

object PrayerReminderScheduler {
    private const val ACTION = "com.muslim.app.PRAYER_REMINDER"
    private const val PREFS = "prayer_reminder_state"

    fun schedule(context: Context, cityId: String, methodId: String, arabic: Boolean) {
        val city = findPrayerCity(cityId)
        val method = PrayerMethods.byId(methodId)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        val zone = TimeZone.getTimeZone(city.timeZoneId)
        val now = System.currentTimeMillis()
        val today = Calendar.getInstance(zone)
        repeat(2) { dayOffset ->
            val date = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            val times = PrayerTimesCalculator.calculate(
                date, city.latitude, city.longitude, cityTimeZoneOffsetHours(city, date), method
            )
            val prayerMinutes = listOf(times.fajr, times.dhuhr, times.asr, times.maghrib, times.isha)
            prayerMinutes.forEachIndexed { index, minute ->
                val trigger = Calendar.getInstance(zone).apply {
                    timeInMillis = date.timeInMillis
                    set(Calendar.HOUR_OF_DAY, minute / 60)
                    set(Calendar.MINUTE, minute % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (trigger > now + 30_000L) {
                    val intent = Intent(context, PrayerReminderReceiver::class.java).setAction(ACTION)
                        .putExtra("prayer_index", index)
                        .putExtra("city_id", city.id)
                        .putExtra("arabic", arabic)
                    val pending = PendingIntent.getBroadcast(
                        context, 200 + dayOffset * 10 + index, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
                }
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", true)
            .putString("city_id", city.id)
            .putString("method_id", method.id)
            .putBoolean("arabic", arabic)
            .apply()
    }

    fun cancel(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
    }

    private fun cancelPending(context: Context, alarm: AlarmManager) {
        repeat(20) { index ->
            val intent = Intent(context, PrayerReminderReceiver::class.java).setAction(ACTION)
            val pending = PendingIntent.getBroadcast(
                context, 200 + index, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
        }
    }

    internal fun rescheduleFromSavedState(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean("enabled", false)) {
            schedule(
                context,
                prefs.getString("city_id", "suez") ?: "suez",
                prefs.getString("method_id", "EGYPTIAN") ?: "EGYPTIAN",
                prefs.getBoolean("arabic", true)
            )
        }
    }

    internal suspend fun showNotification(context: Context, index: Int, arabic: Boolean) {
        val labelsAr = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
        val labelsEn = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        val prayer = if (arabic) labelsAr.getOrElse(index) { labelsAr[0] } else labelsEn.getOrElse(index) { labelsEn[0] }
        NotificationCenter.send(
            context = context,
            dao = MuslimDatabase.getInstance(context).inboxDao(),
            type = NotificationPolicy.TYPE_PRAYER,
            notificationId = 300 + index,
            title = if (arabic) "حان وقت صلاة $prayer" else "It's time for $prayer",
            body = if (arabic) "حيّ على الصلاة" else "Time to pray",
            arabic = arabic
        )
    }
}

class PrayerReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerReminderScheduler.showNotification(
                    context, intent.getIntExtra("prayer_index", 0), intent.getBooleanExtra("arabic", true)
                )
                PrayerReminderScheduler.rescheduleFromSavedState(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class PrayerReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_MY_PACKAGE_REPLACED
            )
        ) {
            PrayerReminderScheduler.rescheduleFromSavedState(context)
            TaskReminderScheduler.rescheduleFromSavedState(context)
            FocusTimerStore.rescheduleFromSavedState(context)
            CalendarEventReminderScheduler.rescheduleFromSavedState(context)
            HabitReminderScheduler.rescheduleFromSavedState(context)
            AutomationScheduler.rescheduleFromSavedState(context)
        }
    }
}
