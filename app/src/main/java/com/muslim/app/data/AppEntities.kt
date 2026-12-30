package com.muslim.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val title: String,
    val body: String,
    val delivered: Boolean,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "communications")
data class CommunicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val source: String,
    val body: String,
    val summary: String,
    val priority: String,
    val draftReply: String,
    val receivedAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val linkedTaskId: Long? = null
)

@Entity(tableName = "automation_rules")
data class AutomationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val triggerType: String,
    val triggerValue: String = "",
    val actionType: String,
    val actionValue: String = "",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastRunAt: Long = 0
)

@Entity(tableName = "automation_logs")
data class AutomationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleId: Long,
    val ruleName: String,
    val triggerType: String,
    val actionType: String,
    val message: String,
    val success: Boolean = true,
    val executedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "operator_logs")
data class OperatorLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionType: String,
    val target: String,
    val description: String,
    val success: Boolean,
    val executedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "assistant_messages")
data class AssistantMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

object AutomationCatalog {
    data class Trigger(val id: String, val ar: String, val en: String, val needsValue: Boolean)
    data class Action(val id: String, val ar: String, val en: String, val needsValue: Boolean)

    val triggers = listOf(
        Trigger("TIME_OF_DAY", "في وقت محدد يوميًا", "At a set time daily", true),
        Trigger("TASK_COMPLETED", "عند إكمال مهمة", "When a task is completed", false),
        Trigger("TASK_OVERDUE", "عند تأخر مهمة", "When a task is overdue", false),
        Trigger("HABIT_COMPLETED", "عند إنجاز عادة", "When a habit is checked in", false),
        Trigger("FOCUS_COMPLETED", "عند انتهاء جلسة تركيز", "When a focus session ends", false),
        Trigger("PROJECT_CREATED", "عند إنشاء مشروع", "When a project is created", false)
    )

    val actions = listOf(
        Action("NOTIFY", "إرسال تنبيه", "Send a notification", true),
        Action("CREATE_TASK", "إنشاء مهمة", "Create a task", true),
        Action("CREATE_NOTE", "إنشاء ملاحظة", "Create a note", true)
    )

    fun trigger(id: String): Trigger? = triggers.firstOrNull { it.id == id }
    fun action(id: String): Action? = actions.firstOrNull { it.id == id }
}

object AutomationValidation {
    private val timeRegex = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$")

    fun validName(value: String): String? = value.trim().takeIf { it.isNotEmpty() }?.take(80)

    fun validTrigger(value: String): String? = value.takeIf { AutomationCatalog.trigger(it) != null }

    fun validAction(value: String): String? = value.takeIf { AutomationCatalog.action(it) != null }

    fun validTime(value: String): String? = value.trim().takeIf { timeRegex.matches(it) }

    fun minuteOfDay(value: String): Int? {
        val match = timeRegex.matchEntire(value.trim()) ?: return null
        return match.groupValues[1].toInt() * 60 + match.groupValues[2].toInt()
    }

    /** Supports {task}, {habit}, {project}, {minutes}, {time} placeholders. */
    fun applyTemplate(template: String, variables: Map<String, String>): String {
        var result = template
        variables.forEach { (key, value) -> result = result.replace("{$key}", value) }
        return result.trim()
    }

    fun validateValue(triggerType: String, triggerValue: String, actionType: String, actionValue: String, arabic: Boolean = true): String? {
        val trigger = AutomationCatalog.trigger(triggerType)
            ?: return if (arabic) "نوع المشغّل غير مدعوم" else "Unsupported trigger type"
        val action = AutomationCatalog.action(actionType)
            ?: return if (arabic) "نوع الإجراء غير مدعوم" else "Unsupported action type"
        if (trigger.id == "TIME_OF_DAY" && validTime(triggerValue) == null) {
            return if (arabic) "اكتب الوقت بصيغة HH:mm مثل 08:30" else "Enter the time as HH:mm, e.g. 08:30"
        }
        if (action.needsValue && actionValue.trim().isEmpty()) {
            return if (arabic) "اكتب قيمة الإجراء" else "Enter the action value"
        }
        return null
    }
}
