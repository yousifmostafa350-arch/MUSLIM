package com.muslim.app.data

import android.content.Context
import com.muslim.app.notifications.AutomationScheduler
import com.muslim.app.notifications.NotificationCenter
import com.muslim.app.notifications.NotificationPolicy
import com.muslim.app.notifications.NotificationSettingsStore

/**
 * Executes enabled automation rules for event triggers and time-based alarms.
 * Every execution is written to automation_logs; failures are logged, never silently ignored.
 */
class AutomationEngine(context: Context) {
    private val appContext = context.applicationContext
    private val db = MuslimDatabase.getInstance(appContext)
    private val automationDao = db.automationDao()
    private val plannerDao = db.plannerDao()

    suspend fun fire(triggerType: String, variables: Map<String, String> = emptyMap()) {
        val rules = automationDao.enabledRulesForTrigger(triggerType)
        rules.forEach { rule -> executeRule(rule, variables) }
    }

    suspend fun executeRule(rule: AutomationRuleEntity, variables: Map<String, String>): Boolean {
        val arabic = NotificationSettingsStore.read(appContext).arabic
        val now = System.currentTimeMillis()
        var success = true
        val message: String
        try {
            when (rule.actionType) {
                "NOTIFY" -> {
                    val title = AutomationValidation.applyTemplate(rule.name, variables).ifBlank { "MUSLIM" }
                    val body = AutomationValidation.applyTemplate(rule.actionValue, variables).ifBlank { title }
                    NotificationCenter.send(
                        context = appContext,
                        dao = db.inboxDao(),
                        type = NotificationPolicy.TYPE_AUTOMATION,
                        notificationId = 900_000 + (rule.id % 90_000).toInt(),
                        title = title,
                        body = body,
                        arabic = arabic
                    )
                    message = if (arabic) "تم إرسال تنبيه: $title" else "Notification sent: $title"
                }
                "CREATE_TASK" -> {
                    val title = AutomationValidation.applyTemplate(rule.actionValue, variables).ifBlank { rule.name }
                    val id = plannerDao.upsertTask(TaskEntity(
                        title = title.take(140),
                        description = if (arabic) "أُنشئت تلقائيًا بواسطة: ${rule.name}" else "Created automatically by: ${rule.name}",
                        priority = 1
                    ))
                    message = if (arabic) "تم إنشاء مهمة: $title (#$id)" else "Task created: $title (#$id)"
                }
                "CREATE_NOTE" -> {
                    val content = AutomationValidation.applyTemplate(rule.actionValue, variables)
                    val title = AutomationValidation.applyTemplate(rule.name, variables).ifBlank { if (arabic) "ملاحظة تلقائية" else "Automatic note" }
                    val id = plannerDao.insertNote(NoteEntity(
                        title = title.take(120),
                        content = content,
                        category = "GENERAL"
                    ))
                    message = if (arabic) "تم إنشاء ملاحظة: $title (#$id)" else "Note created: $title (#$id)"
                }
                else -> {
                    success = false
                    message = "Unsupported action: ${rule.actionType}"
                }
            }
        } catch (error: Exception) {
            success = false
            val reason = error.message ?: error.javaClass.simpleName
            val failure = if (arabic) "فشل تنفيذ القاعدة: $reason" else "Rule failed: $reason"
            automationDao.insertLog(AutomationLogEntity(
                ruleId = rule.id, ruleName = rule.name, triggerType = rule.triggerType,
                actionType = rule.actionType, message = failure, success = false, executedAt = now
            ))
            return false
        }
        automationDao.insertLog(AutomationLogEntity(
            ruleId = rule.id, ruleName = rule.name, triggerType = rule.triggerType,
            actionType = rule.actionType, message = message, success = success, executedAt = now
        ))
        automationDao.setLastRun(rule.id, now)
        return success
    }

    suspend fun runTimeRule(ruleId: Long) {
        val rule = automationDao.getRule(ruleId) ?: return
        if (!rule.enabled || rule.triggerType != "TIME_OF_DAY") return
        executeRule(rule, mapOf("time" to rule.triggerValue))
        AutomationScheduler.scheduleRule(appContext, rule)
    }
}
