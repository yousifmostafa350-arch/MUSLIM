package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.data.TaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

object TaskReminderScheduler {
    private const val ACTION = "com.muslim.app.TASK_DEADLINE"
    private const val PREFS = "task_reminder_state"
    private const val TASKS_KEY = "scheduled_tasks"

    fun schedule(context: Context, tasks: List<TaskEntity>, arabic: Boolean) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        val now = System.currentTimeMillis()
        val active = tasks.filter { !it.isCompleted && !it.isArchived && it.dueAt != null && it.dueAt > now }
        val stored = JSONArray()
        active.forEach { task ->
            val due = task.dueAt ?: return@forEach
            stored.put(JSONObject().put("id", task.id).put("title", task.title)
                .put("description", task.description).put("dueAt", due))
            val intent = Intent(context, TaskReminderReceiver::class.java).setAction(ACTION)
                .putExtra("task_id", task.id).putExtra("title", task.title)
                .putExtra("description", task.description).putExtra("arabic", arabic)
            val pending = PendingIntent.getBroadcast(context, requestCode(task.id), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pending)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(TASKS_KEY, stored.toString()).putBoolean("arabic", arabic).apply()
    }

    private fun cancelPending(context: Context, alarm: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(TASKS_KEY, "[]")) }.getOrDefault(JSONArray())
        for (index in 0 until stored.length()) {
            val id = stored.optJSONObject(index)?.optLong("id") ?: continue
            val intent = Intent(context, TaskReminderReceiver::class.java).setAction(ACTION)
            val pending = PendingIntent.getBroadcast(context, requestCode(id), intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun requestCode(id: Long): Int = (id xor (id ushr 32)).toInt()

    internal fun rescheduleFromSavedState(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(TASKS_KEY, "[]")) }.getOrDefault(JSONArray())
        val tasks = buildList {
            for (index in 0 until stored.length()) {
                val item = stored.optJSONObject(index) ?: continue
                add(TaskEntity(id = item.optLong("id"), title = item.optString("title"),
                    description = item.optString("description"), dueAt = item.optLong("dueAt")))
            }
        }
        schedule(context, tasks, prefs.getBoolean("arabic", true))
    }

    internal suspend fun showNotification(context: Context, intent: Intent) {
        val arabic = intent.getBooleanExtra("arabic", true)
        val title = intent.getStringExtra("title").orEmpty().ifBlank { if (arabic) "مهمة مستحقة" else "Task due" }
        val description = intent.getStringExtra("description").orEmpty()
        NotificationCenter.send(
            context = context,
            dao = MuslimDatabase.getInstance(context).inboxDao(),
            type = NotificationPolicy.TYPE_TASK,
            notificationId = requestCode(intent.getLongExtra("task_id", 0L)) + 10_000,
            title = if (arabic) "موعد المهمة: $title" else "Task due: $title",
            body = description.ifBlank { if (arabic) "حان وقت تنفيذ المهمة." else "It's time to work on this task." },
            arabic = arabic
        )
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                TaskReminderScheduler.showNotification(context, intent)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
