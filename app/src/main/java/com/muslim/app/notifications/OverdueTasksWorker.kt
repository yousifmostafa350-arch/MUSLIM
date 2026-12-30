package com.muslim.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.muslim.app.data.AutomationEngine
import com.muslim.app.data.MuslimDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Periodically checks for overdue tasks and fires TASK_OVERDUE rules at most once per task/rule/day. */
class OverdueTasksWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val db = MuslimDatabase.getInstance(applicationContext)
        val rules = db.automationDao().enabledRulesForTrigger("TASK_OVERDUE")
        if (rules.isEmpty()) return Result.success()
        val now = System.currentTimeMillis()
        val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val overdue = db.plannerDao().getActiveTasksSnapshot().filter { !it.isCompleted && it.dueAt != null && it.dueAt < now }
        if (overdue.isEmpty()) return Result.success()
        val prefs = applicationContext.getSharedPreferences("overdue_automation_state", Context.MODE_PRIVATE)
        val fired = prefs.getStringSet("fired_keys", emptySet()).orEmpty().toMutableSet()
        val engine = AutomationEngine(applicationContext)
        for (task in overdue) {
            for (rule in rules) {
                val key = "${rule.id}:${task.id}:$dayKey"
                if (key !in fired) {
                    engine.executeRule(rule, mapOf(
                        "task" to task.title,
                        "task_id" to task.id.toString(),
                        "due" to (task.dueAt?.let { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(it)) } ?: "")
                    ))
                    fired.add(key)
                }
            }
        }
        // Keep only today's dedupe keys so the set does not grow forever.
        val pruned = fired.filter { it.endsWith(":$dayKey") }.toSet()
        prefs.edit().putStringSet("fired_keys", pruned).apply()
        return Result.success()
    }
}
