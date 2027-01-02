package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.data.PlannerEventEntity
import com.muslim.app.data.PlannerValidation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

object CalendarEventReminderScheduler {
    private const val ACTION = "com.muslim.app.EVENT_REMINDER"
    private const val PREFS = "event_reminder_state"
    private const val EVENTS_KEY = "scheduled_events"

    private fun requestCode(id: Long): Int = ((id xor (id ushr 32)).toInt() and 0x3FFFFFFF) + 50_000

    fun schedule(context: Context, events: List<PlannerEventEntity>, arabic: Boolean) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        val now = System.currentTimeMillis()
        val stored = JSONArray()
        events.filter { it.reminderMinutes != null }.forEach { event ->
            val reminder = event.reminderMinutes ?: return@forEach
            stored.put(JSONObject()
                .put("id", event.id).put("title", event.title).put("description", event.description)
                .put("startsAt", event.startsAt).put("recurrence", event.recurrence)
                .put("reminderMinutes", reminder))
            val trigger = nextReminderTrigger(event, reminder, now) ?: return@forEach
            val intent = Intent(context, CalendarEventReminderReceiver::class.java).setAction(ACTION)
                .putExtra("event_id", event.id)
                .putExtra("title", event.title)
                .putExtra("description", event.description)
                .putExtra("reminder_minutes", reminder)
                .putExtra("arabic", arabic)
            val pending = PendingIntent.getBroadcast(
                context, requestCode(event.id), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(EVENTS_KEY, stored.toString()).putBoolean("arabic", arabic).apply()
    }

    private fun nextReminderTrigger(event: PlannerEventEntity, reminderMinutes: Int, now: Long): Long? {
        val lead = reminderMinutes * 60_000L
        var occurrence = event.startsAt
        var guard = 0
        while (guard++ < 5000) {
            val trigger = occurrence - lead
            if (trigger > now + 30_000L) return trigger
            if (event.recurrence == "NONE") return null
            occurrence = PlannerValidation.nextRecurrence(occurrence, event.recurrence) ?: return null
        }
        return null
    }

    private fun cancelPending(context: Context, alarm: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(EVENTS_KEY, "[]")) }.getOrDefault(JSONArray())
        for (index in 0 until stored.length()) {
            val id = stored.optJSONObject(index)?.optLong("id") ?: continue
            val intent = Intent(context, CalendarEventReminderReceiver::class.java).setAction(ACTION)
            val pending = PendingIntent.getBroadcast(
                context, requestCode(id), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
        }
    }

    internal fun rescheduleFromSavedState(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(EVENTS_KEY, "[]")) }.getOrDefault(JSONArray())
        val events = buildList {
            for (index in 0 until stored.length()) {
                val item = stored.optJSONObject(index) ?: continue
                add(PlannerEventEntity(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    description = item.optString("description"),
                    startsAt = item.optLong("startsAt"),
                    recurrence = item.optString("recurrence").ifBlank { "NONE" },
                    reminderMinutes = item.optInt("reminderMinutes").takeIf { item.has("reminderMinutes") && !item.isNull("reminderMinutes") }
                ))
            }
        }
        schedule(context, events, prefs.getBoolean("arabic", true))
    }

    internal suspend fun showNotification(context: Context, intent: Intent) {
        val arabic = intent.getBooleanExtra("arabic", true)
        val title = intent.getStringExtra("title").orEmpty().ifBlank { if (arabic) "موعد" else "Event" }
        val description = intent.getStringExtra("description").orEmpty()
        val minutes = intent.getIntExtra("reminder_minutes", 0)
        val body = description.ifBlank {
            if (minutes <= 0) (if (arabic) "الموعد يبدأ الآن." else "Your event starts now.")
            else if (arabic) "الموعد يبدأ بعد $minutes دقيقة." else "Your event starts in $minutes minutes."
        }
        NotificationCenter.send(
            context = context,
            dao = MuslimDatabase.getInstance(context).inboxDao(),
            type = NotificationPolicy.TYPE_CALENDAR,
            notificationId = requestCode(intent.getLongExtra("event_id", 0L)),
            title = if (arabic) "تذكير بموعد: $title" else "Event reminder: $title",
            body = body,
            arabic = arabic
        )
    }
}

class CalendarEventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                CalendarEventReminderScheduler.showNotification(context, intent)
                CalendarEventReminderScheduler.rescheduleFromSavedState(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
