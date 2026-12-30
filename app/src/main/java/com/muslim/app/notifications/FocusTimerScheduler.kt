package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.AutomationEngine
import com.muslim.app.data.FocusSessionEntity
import com.muslim.app.data.MuslimDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

object FocusTimerStore {
    private const val PREFS = "focus_timer_state"
    private const val ACTION = "com.muslim.app.FOCUS_FINISHED"
    private const val REQUEST_CODE = 7101

    data class State(
        val durationMinutes: Int,
        val remainingMillis: Long,
        val deadlineAt: Long,
        val running: Boolean,
        val handled: Boolean,
        val isBreak: Boolean = false,
        val taskId: Long? = null
    )

    data class Completion(
        val durationMinutes: Int,
        val isBreak: Boolean,
        val taskId: Long?,
        val arabic: Boolean
    )

    fun read(context: Context): State {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val duration = prefs.getInt("duration", 25).coerceIn(1, 180)
        val deadline = prefs.getLong("deadline_at", 0L)
        val wasRunning = prefs.getBoolean("running", false)
        val isBreak = prefs.getBoolean("is_break", false)
        val taskId = prefs.getLong("task_id", 0L).takeIf { it > 0L }
        val now = System.currentTimeMillis()
        val running = wasRunning && deadline > now
        val expired = wasRunning && deadline > 0L && deadline <= now
        val saved = prefs.getLong("remaining_ms", duration * 60_000L)
        val remaining = when {
            running -> deadline - now
            expired -> 0L
            else -> saved.coerceIn(0L, duration * 60_000L)
        }
        val handled = if (expired) prefs.getBoolean("handled", false) else true
        return State(duration, remaining, if (running) deadline else 0L, running, handled, isBreak, taskId)
    }

    fun start(
        context: Context,
        duration: Int,
        remainingMillis: Long,
        arabic: Boolean,
        isBreak: Boolean = false,
        taskId: Long? = null
    ): Long {
        val deadline = System.currentTimeMillis() + remainingMillis.coerceAtLeast(1_000L)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("duration", duration)
            .putLong("remaining_ms", remainingMillis)
            .putLong("deadline_at", deadline)
            .putLong("task_id", taskId ?: 0L)
            .putBoolean("running", true)
            .putBoolean("handled", false)
            .putBoolean("is_break", isBreak)
            .putBoolean("arabic", arabic)
            .apply()
        schedule(context, deadline, duration, arabic)
        return deadline
    }

    fun pause(context: Context, duration: Int, remainingMillis: Long, isBreak: Boolean, taskId: Long?) {
        cancel(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("duration", duration)
            .putLong("remaining_ms", remainingMillis.coerceIn(0L, duration * 60_000L))
            .putLong("deadline_at", 0L)
            .putLong("task_id", taskId ?: 0L)
            .putBoolean("is_break", isBreak)
            .putBoolean("running", false)
            .putBoolean("handled", true)
            .apply()
    }

    fun reset(context: Context, duration: Int, isBreak: Boolean = false, taskId: Long? = null) {
        cancel(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("duration", duration)
            .putLong("remaining_ms", duration * 60_000L)
            .putLong("deadline_at", 0L)
            .putLong("task_id", taskId ?: 0L)
            .putBoolean("running", false)
            .putBoolean("handled", true)
            .putBoolean("is_break", isBreak)
            .apply()
    }

    /**
     * Atomically claims an expired session. Only one caller (UI or alarm receiver) receives the
     * completion, which prevents duplicate focus records and notifications.
     */
    @Synchronized
    fun claimCompletion(context: Context): Completion? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val wasRunning = prefs.getBoolean("running", false)
        val deadline = prefs.getLong("deadline_at", 0L)
        val handled = prefs.getBoolean("handled", true)
        val expired = wasRunning && deadline > 0L && deadline <= now
        if (!expired) {
            if (wasRunning && deadline in 1..now) prefs.edit().putBoolean("running", false).apply()
            return null
        }
        if (handled) {
            prefs.edit().putBoolean("running", false).apply()
            return null
        }
        val completion = Completion(
            durationMinutes = prefs.getInt("duration", 25).coerceIn(1, 180),
            isBreak = prefs.getBoolean("is_break", false),
            taskId = prefs.getLong("task_id", 0L).takeIf { it > 0L },
            arabic = prefs.getBoolean("arabic", true)
        )
        prefs.edit()
            .putBoolean("handled", true)
            .putBoolean("running", false)
            .putLong("remaining_ms", 0L)
            .apply()
        return completion
    }

    private fun schedule(context: Context, deadline: Long, duration: Int, arabic: Boolean) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, FocusTimerReceiver::class.java).setAction(ACTION)
            .putExtra("duration", duration).putExtra("arabic", arabic)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, deadline, pending)
    }

    internal fun rescheduleFromSavedState(context: Context) {
        val state = read(context)
        if (state.running) {
            val arabic = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("arabic", true)
            schedule(context, state.deadlineAt, state.durationMinutes, arabic)
        }
    }

    fun cancel(context: Context) {
        val intent = Intent(context, FocusTimerReceiver::class.java).setAction(ACTION)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
            pending.cancel()
        }
    }
}

object FocusCompletion {
    suspend fun completeIfNeeded(context: Context): Boolean {
        val appContext = context.applicationContext
        val completion = FocusTimerStore.claimCompletion(appContext) ?: return false
        val db = MuslimDatabase.getInstance(appContext)
        if (!completion.isBreak) {
            db.lifeDao().insertFocusSession(FocusSessionEntity(
                durationMinutes = completion.durationMinutes,
                taskId = completion.taskId
            ))
            val taskTitle = completion.taskId?.let { db.plannerDao().getTask(it)?.title }
            AutomationEngine(appContext).fire(
                "FOCUS_COMPLETED",
                mapOf("minutes" to completion.durationMinutes.toString(), "task" to taskTitle.orEmpty())
            )
            val arabic = completion.arabic
            val timeLabel = String.format(Locale.US, "%d", completion.durationMinutes)
            val title = if (arabic) "أحسنت! انتهت جلسة التركيز" else "Well done! Focus session completed"
            val body = if (arabic) {
                "أكملت $timeLabel دقيقة من التركيز" + (taskTitle?.let { " على: $it" } ?: "")
            } else {
                "You focused for $timeLabel minutes" + (taskTitle?.let { " on: $it" } ?: "")
            }
            NotificationCenter.send(
                appContext, db.inboxDao(), NotificationPolicy.TYPE_FOCUS, 7101, title, body, arabic
            )
        } else {
            val arabic = completion.arabic
            NotificationCenter.send(
                appContext, db.inboxDao(), NotificationPolicy.TYPE_FOCUS, 7101,
                if (arabic) "انتهت الاستراحة" else "Break finished",
                if (arabic) "خد نفس عميق وابدأ جلسة تركيز جديدة." else "Take a breath and start your next focus session.",
                arabic
            )
        }
        return true
    }
}

class FocusTimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FocusCompletion.completeIfNeeded(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
