package com.muslim.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.muslim.app.MainActivity
import com.muslim.app.data.AppSettings
import com.muslim.app.data.InboxDao
import com.muslim.app.data.NotificationEntity

data class NotificationPrefs(
    val taskEnabled: Boolean = true,
    val focusEnabled: Boolean = true,
    val automationEnabled: Boolean = true,
    val habitEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartMinute: Int = 22 * 60,
    val quietEndMinute: Int = 7 * 60,
    val arabic: Boolean = true
)

data class DeliveryDecision(val deliver: Boolean, val reason: String)

object NotificationPolicy {
    const val TYPE_TASK = "task"
    const val TYPE_FOCUS = "focus"
    const val TYPE_PRAYER = "prayer"
    const val TYPE_AUTOMATION = "automation"
    const val TYPE_HABIT = "habit"
    const val TYPE_COMMUNICATION = "communication"
    const val TYPE_CALENDAR = "calendar"

    fun parseMinutes(value: String, fallback: Int): Int {
        val match = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$").matchEntire(value.trim()) ?: return fallback
        return match.groupValues[1].toInt() * 60 + match.groupValues[2].toInt()
    }

    fun inQuietHours(nowMinute: Int, startMinute: Int, endMinute: Int): Boolean {
        if (startMinute == endMinute) return false
        return if (startMinute < endMinute) nowMinute in startMinute until endMinute
        else nowMinute >= startMinute || nowMinute < endMinute
    }

    fun decide(type: String, prefs: NotificationPrefs, nowMinute: Int): DeliveryDecision {
        val enabled = when (type) {
            TYPE_TASK, TYPE_CALENDAR -> prefs.taskEnabled
            TYPE_FOCUS -> prefs.focusEnabled
            TYPE_AUTOMATION -> prefs.automationEnabled
            TYPE_HABIT -> prefs.habitEnabled
            else -> true
        }
        if (!enabled) return DeliveryDecision(false, "disabled")
        // Prayer reminders are intentionally exempt so Fajr is not silenced by default quiet hours.
        if (type != TYPE_PRAYER && prefs.quietHoursEnabled &&
            inQuietHours(nowMinute, prefs.quietStartMinute, prefs.quietEndMinute)
        ) return DeliveryDecision(false, "quiet_hours")
        return DeliveryDecision(true, "ok")
    }
}

object NotificationSettingsStore {
    private const val PREFS = "muslim_notification_settings"

    fun write(context: Context, settings: AppSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("task", settings.taskNotificationsEnabled)
            .putBoolean("focus", settings.focusNotificationsEnabled)
            .putBoolean("automation", settings.automationNotificationsEnabled)
            .putBoolean("habit", settings.habitNotificationsEnabled)
            .putBoolean("quiet_enabled", settings.quietHoursEnabled)
            .putInt("quiet_start", NotificationPolicy.parseMinutes(settings.quietStart, 22 * 60))
            .putInt("quiet_end", NotificationPolicy.parseMinutes(settings.quietEnd, 7 * 60))
            .putBoolean("arabic", settings.language == "ar")
            .apply()
    }

    fun read(context: Context): NotificationPrefs {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return NotificationPrefs(
            taskEnabled = p.getBoolean("task", true),
            focusEnabled = p.getBoolean("focus", true),
            automationEnabled = p.getBoolean("automation", true),
            habitEnabled = p.getBoolean("habit", true),
            quietHoursEnabled = p.getBoolean("quiet_enabled", false),
            quietStartMinute = p.getInt("quiet_start", 22 * 60),
            quietEndMinute = p.getInt("quiet_end", 7 * 60),
            arabic = p.getBoolean("arabic", true)
        )
    }
}

object NotificationCenter {
    fun channelFor(type: String): String = when (type) {
        NotificationPolicy.TYPE_TASK -> "task_deadlines"
        NotificationPolicy.TYPE_FOCUS -> "focus_completed"
        NotificationPolicy.TYPE_PRAYER -> "prayer_times"
        NotificationPolicy.TYPE_AUTOMATION -> "automation_updates"
        NotificationPolicy.TYPE_HABIT -> "habit_reminders"
        NotificationPolicy.TYPE_CALENDAR -> "calendar_reminders"
        else -> "general_updates"
    }

    private fun channelName(type: String, arabic: Boolean): String = when (type) {
        NotificationPolicy.TYPE_TASK -> if (arabic) "تذكيرات المهام" else "Task reminders"
        NotificationPolicy.TYPE_FOCUS -> if (arabic) "جلسات التركيز" else "Focus sessions"
        NotificationPolicy.TYPE_PRAYER -> if (arabic) "تنبيهات الصلاة" else "Prayer reminders"
        NotificationPolicy.TYPE_AUTOMATION -> if (arabic) "الأتمتة" else "Automations"
        NotificationPolicy.TYPE_HABIT -> if (arabic) "تذكيرات العادات" else "Habit reminders"
        NotificationPolicy.TYPE_CALENDAR -> if (arabic) "تذكيرات المواعيد" else "Event reminders"
        else -> if (arabic) "تنبيهات عامة" else "General updates"
    }

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /**
     * Applies notification settings, delivers the system notification when allowed and always
     * records the entry in the notification history so the Inbox reflects what happened.
     */
    suspend fun send(
        context: Context,
        dao: InboxDao,
        type: String,
        notificationId: Int,
        title: String,
        body: String,
        arabic: Boolean,
        force: Boolean = false
    ): Boolean {
        val prefs = NotificationSettingsStore.read(context)
        val now = java.util.Calendar.getInstance()
        val nowMinute = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
        val decision = NotificationPolicy.decide(type, prefs, nowMinute)
        val permission = hasPermission(context)
        val deliver = permission && (force || decision.deliver)
        if (deliver) {
            runCatching {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (Build.VERSION.SDK_INT >= 26) {
                    manager.createNotificationChannel(NotificationChannel(
                        channelFor(type), channelName(type, arabic), NotificationManager.IMPORTANCE_DEFAULT
                    ))
                }
                val launch = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val contentIntent = PendingIntent.getActivity(
                    context, 9000 + notificationId, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(context, channelFor(type))
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setContentIntent(contentIntent)
                    .setAutoCancel(true)
                    .build()
                NotificationManagerCompat.from(context).notify(notificationId, notification)
            }
        }
        runCatching {
            dao.insertNotification(NotificationEntity(
                type = type,
                title = title,
                body = body,
                delivered = deliver,
                createdAt = System.currentTimeMillis()
            ))
        }
        return deliver
    }
}
