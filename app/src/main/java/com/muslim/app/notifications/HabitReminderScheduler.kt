package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.HabitEntity
import com.muslim.app.data.MuslimDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object HabitReminderScheduler {
    private const val ACTION = "com.muslim.app.HABIT_REMINDER"
    private const val PREFS = "habit_reminder_state"
    private const val HABITS_KEY = "scheduled_habits"

    private fun requestCode(habitId: Long, dayOffset: Int): Int =
        ((habitId xor (habitId ushr 32)).toInt() and 0x07FFFFFF) * 10 + dayOffset + 150_000

    fun schedule(context: Context, habits: List<HabitEntity>, arabic: Boolean) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        val now = System.currentTimeMillis()
        val scheduled = habits.filter { !it.isArchived && it.reminderMinute != null }
        val stored = JSONArray()
        scheduled.forEach { habit ->
            val minute = habit.reminderMinute ?: return@forEach
            stored.put(JSONObject().put("id", habit.id).put("title", habit.title)
                .put("weeklyTarget", habit.weeklyTarget).put("reminderMinute", minute))
            val today = Calendar.getInstance()
            for (dayOffset in 0 until 7) {
                val trigger = (today.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, dayOffset)
                    set(Calendar.HOUR_OF_DAY, minute / 60)
                    set(Calendar.MINUTE, minute % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (trigger <= now + 30_000L) continue
                val intent = Intent(context, HabitReminderReceiver::class.java).setAction(ACTION)
                    .putExtra("habit_id", habit.id).putExtra("title", habit.title)
                    .putExtra("arabic", arabic)
                val pending = PendingIntent.getBroadcast(
                    context, requestCode(habit.id, dayOffset), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(HABITS_KEY, stored.toString()).putBoolean("arabic", arabic).apply()
    }

    private fun cancelPending(context: Context, alarm: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(HABITS_KEY, "[]")) }.getOrDefault(JSONArray())
        for (index in 0 until stored.length()) {
            val id = stored.optJSONObject(index)?.optLong("id") ?: continue
            for (dayOffset in 0 until 7) {
                val intent = Intent(context, HabitReminderReceiver::class.java).setAction(ACTION)
                val pending = PendingIntent.getBroadcast(
                    context, requestCode(id, dayOffset), intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pending != null) {
                    alarm.cancel(pending)
                    pending.cancel()
                }
            }
        }
    }

    internal fun rescheduleFromSavedState(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(HABITS_KEY, "[]")) }.getOrDefault(JSONArray())
        val habits = buildList {
            for (index in 0 until stored.length()) {
                val item = stored.optJSONObject(index) ?: continue
                add(HabitEntity(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    weeklyTarget = item.optInt("weeklyTarget", 7),
                    reminderMinute = item.optInt("reminderMinute").takeIf { item.has("reminderMinute") && !item.isNull("reminderMinute") }
                ))
            }
        }
        schedule(context, habits, prefs.getBoolean("arabic", true))
    }

    internal suspend fun showNotification(context: Context, intent: Intent) {
        val arabic = intent.getBooleanExtra("arabic", true)
        val title = intent.getStringExtra("title").orEmpty().ifBlank { if (arabic) "عادة يومية" else "Daily habit" }
        NotificationCenter.send(
            context = context,
            dao = MuslimDatabase.getInstance(context).inboxDao(),
            type = NotificationPolicy.TYPE_HABIT,
            notificationId = requestCode(intent.getLongExtra("habit_id", 0L), 0),
            title = if (arabic) "تذكير بعادة: $title" else "Habit reminder: $title",
            body = if (arabic) "خطوة صغيرة النهارده أحسن من ولا حاجة. علّم عليها لما تخلصها." else "A small step today counts. Check it off when done.",
            arabic = arabic
        )
    }
}

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                HabitReminderScheduler.showNotification(context, intent)
                HabitReminderScheduler.rescheduleFromSavedState(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
