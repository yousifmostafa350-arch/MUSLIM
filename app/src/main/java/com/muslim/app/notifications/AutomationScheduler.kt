package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.data.AutomationEngine
import com.muslim.app.data.AutomationRuleEntity
import com.muslim.app.data.AutomationValidation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object AutomationScheduler {
    private const val ACTION = "com.muslim.app.AUTOMATION_TIME"
    private const val PREFS = "automation_schedule_state"
    private const val RULES_KEY = "scheduled_rules"

    private fun requestCode(id: Long): Int = ((id xor (id ushr 32)).toInt() and 0x03FFFFFF) + 2_000_000
    private fun intent(context: Context, ruleId: Long): Intent =
        Intent(context, AutomationAlarmReceiver::class.java).setAction(ACTION).putExtra("rule_id", ruleId)

    fun nextOccurrence(hour: Int, minute: Int, now: Calendar = Calendar.getInstance()): Long {
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) target.add(Calendar.DAY_OF_YEAR, 1)
        return target.timeInMillis
    }

    fun scheduleRule(context: Context, rule: AutomationRuleEntity, nowMillis: Long = System.currentTimeMillis()) {
        if (!rule.enabled || rule.triggerType != "TIME_OF_DAY") return
        val minuteOfDay = AutomationValidation.minuteOfDay(rule.triggerValue) ?: return
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val target = nextOccurrence(minuteOfDay / 60, minuteOfDay % 60, Calendar.getInstance().apply { timeInMillis = nowMillis })
        val pending = PendingIntent.getBroadcast(
            context, requestCode(rule.id), intent(context, rule.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pending)
    }

    fun sync(context: Context, rules: List<AutomationRuleEntity>) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarm)
        val timeRules = rules.filter { it.enabled && it.triggerType == "TIME_OF_DAY" && AutomationValidation.minuteOfDay(it.triggerValue) != null }
        val stored = JSONArray()
        timeRules.forEach { rule ->
            stored.put(JSONObject()
                .put("id", rule.id).put("name", rule.name).put("triggerType", rule.triggerType)
                .put("triggerValue", rule.triggerValue).put("actionType", rule.actionType)
                .put("actionValue", rule.actionValue).put("enabled", true)
                .put("createdAt", rule.createdAt).put("lastRunAt", rule.lastRunAt))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(RULES_KEY, stored.toString()).apply()
        timeRules.forEach { scheduleRule(context, it) }
    }

    private fun cancelPending(context: Context, alarm: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(RULES_KEY, "[]")) }.getOrDefault(JSONArray())
        for (index in 0 until stored.length()) {
            val id = stored.optJSONObject(index)?.optLong("id") ?: continue
            val pending = PendingIntent.getBroadcast(
                context, requestCode(id), intent(context, id),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) {
                alarm.cancel(pending)
                pending.cancel()
            }
        }
    }

    internal fun rescheduleFromSavedState(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching { JSONArray(prefs.getString(RULES_KEY, "[]")) }.getOrDefault(JSONArray())
        val rules = buildList {
            for (index in 0 until stored.length()) {
                val item = stored.optJSONObject(index) ?: continue
                add(AutomationRuleEntity(
                    id = item.optLong("id"),
                    name = item.optString("name"),
                    triggerType = item.optString("triggerType", "TIME_OF_DAY"),
                    triggerValue = item.optString("triggerValue"),
                    actionType = item.optString("actionType"),
                    actionValue = item.optString("actionValue"),
                    enabled = true,
                    createdAt = item.optLong("createdAt"),
                    lastRunAt = item.optLong("lastRunAt")
                ))
            }
        }
        sync(context, rules)
    }
}

class AutomationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val ruleId = intent.getLongExtra("rule_id", 0L)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AutomationEngine(context).runTimeRule(ruleId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
