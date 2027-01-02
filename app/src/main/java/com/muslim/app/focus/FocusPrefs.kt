package com.muslim.app.focus

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

data class FocusSettings(
    val durationMinutes: Int = 25,
    val breakEnabled: Boolean = true,
    val breakMinutes: Int = 5,
    val deepFocus: Boolean = false,
    val exitProtectionMode: String = ExitProtection.CONFIRM,
    val allowedPackages: Set<String> = emptySet(),
    val remindersEnabled: Boolean = true,
    val dailySummaryEnabled: Boolean = true,
    val onboardingSeen: Boolean = false,
    val hasPassword: Boolean = false
)

object ExitProtection {
    const val CONFIRM = "confirm"
    const val PASSWORD = "password"
}

/** Achievement summary stored with a pending celebration. */
data class CelebrationAchievement(
    val id: String,
    val title: String,
    val titleAr: String,
    val coins: Int,
    val points: Int
)

data class PendingCelebration(
    val sessionKey: String,
    val completed: Boolean,
    val plannedMinutes: Int,
    val focusedSeconds: Int,
    val coins: Int,
    val baseCoins: Int,
    val completionBonus: Int,
    val deepBonus: Int,
    val streakBonus: Int,
    val points: Int,
    val newStreak: Int,
    val streakIncreased: Boolean,
    val leveledUp: Boolean,
    val oldLevel: Int,
    val newLevel: Int,
    val totalCoins: Int,
    val achievementCoins: Int,
    val achievementPoints: Int,
    val achievements: List<CelebrationAchievement>,
    val dailyCapApplied: Boolean,
    val deepFocus: Boolean,
    val blockedCount: Int,
    val cityLevel: Int = 1,
    val cityXp: Int = 0
)

data class CityActionResult(
    val ok: Boolean,
    val errorAr: String? = null,
    val errorEn: String? = null,
    val newItemId: Long? = null,
    val unlockedAchievements: List<CelebrationAchievement> = emptyList(),
    val cityLeveledUp: Boolean = false,
    val newCityLevel: Int = 0,
    val newStageUnlocked: Boolean = false,
    val cost: Int = 0
)

/**
 * Focus preferences (session setup, exit protection, reminder flags and the pending reward
 * celebration). Uses SharedPreferences so background receivers and the accessibility service can
 * read the same state without touching DataStore.
 */
object FocusPrefs {
    private const val PREFS = "focus_prefs"
    const val GUARD_PREFS = "focus_guard_state"

    fun readSettings(context: Context): FocusSettings {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return FocusSettings(
            durationMinutes = p.getInt("duration_minutes", 25).coerceIn(1, 100),
            breakEnabled = p.getBoolean("break_enabled", true),
            breakMinutes = p.getInt("break_minutes", 5).coerceIn(1, 30),
            deepFocus = p.getBoolean("deep_focus", false),
            exitProtectionMode = p.getString("exit_mode", ExitProtection.CONFIRM) ?: ExitProtection.CONFIRM,
            allowedPackages = p.getStringSet("allowed_packages", emptySet())?.toSet() ?: emptySet(),
            remindersEnabled = p.getBoolean("reminders_enabled", true),
            dailySummaryEnabled = p.getBoolean("daily_summary_enabled", true),
            onboardingSeen = p.getBoolean("onboarding_seen", false),
            hasPassword = !p.getString("pass_hash", null).isNullOrBlank()
        )
    }

    private fun edit(context: Context, block: (android.content.SharedPreferences.Editor) -> Unit) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        block(editor)
        editor.apply()
    }

    fun setDuration(context: Context, minutes: Int) = edit(context) { it.putInt("duration_minutes", minutes.coerceIn(1, 100)) }
    fun setBreakEnabled(context: Context, enabled: Boolean) = edit(context) { it.putBoolean("break_enabled", enabled) }
    fun setBreakMinutes(context: Context, minutes: Int) = edit(context) { it.putInt("break_minutes", minutes.coerceIn(1, 30)) }
    fun setDeepFocus(context: Context, enabled: Boolean) = edit(context) { it.putBoolean("deep_focus", enabled) }
    fun setExitProtectionMode(context: Context, mode: String) = edit(context) {
        it.putString("exit_mode", if (mode == ExitProtection.PASSWORD) ExitProtection.PASSWORD else ExitProtection.CONFIRM)
    }
    fun setAllowedPackages(context: Context, packages: Set<String>) = edit(context) {
        it.putStringSet("allowed_packages", packages.toSet())
    }
    fun setRemindersEnabled(context: Context, enabled: Boolean) = edit(context) { it.putBoolean("reminders_enabled", enabled) }
    fun setDailySummaryEnabled(context: Context, enabled: Boolean) = edit(context) { it.putBoolean("daily_summary_enabled", enabled) }
    fun setOnboardingSeen(context: Context) = edit(context) { it.putBoolean("onboarding_seen", true) }

    // ----- Exit password (salted SHA-256, verified locally only) -----
    fun setExitPassword(context: Context, password: String): Boolean {
        val clean = password.trim()
        if (clean.length < 4) return false
        val salt = UUID.randomUUID().toString()
        edit(context) {
            it.putString("pass_salt", salt)
            it.putString("pass_hash", sha256(salt + ":" + clean))
            it.putString("exit_mode", ExitProtection.PASSWORD)
        }
        return true
    }

    fun clearExitPassword(context: Context) = edit(context) {
        it.remove("pass_salt")
        it.remove("pass_hash")
        it.putString("exit_mode", ExitProtection.CONFIRM)
    }

    fun verifyExitPassword(context: Context, password: String): Boolean {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val salt = p.getString("pass_salt", null) ?: return false
        val hash = p.getString("pass_hash", null) ?: return false
        return sha256(salt + ":" + password.trim()) == hash
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // ----- Reminder bookkeeping -----
    fun lastReminderDay(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last_reminder_day", "") ?: ""
    fun setLastReminderDay(context: Context, dayKey: String) = edit(context) { it.putString("last_reminder_day", dayKey) }
    fun lastSummaryDay(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last_summary_day", "") ?: ""
    fun setLastSummaryDay(context: Context, dayKey: String) = edit(context) { it.putString("last_summary_day", dayKey) }

    // ----- Pending celebration (persisted so background completions are celebrated on next open) -----
    fun writePendingCelebration(context: Context, data: PendingCelebration) {
        val json = JSONObject()
            .put("sessionKey", data.sessionKey)
            .put("completed", data.completed)
            .put("plannedMinutes", data.plannedMinutes)
            .put("focusedSeconds", data.focusedSeconds)
            .put("coins", data.coins)
            .put("baseCoins", data.baseCoins)
            .put("completionBonus", data.completionBonus)
            .put("deepBonus", data.deepBonus)
            .put("streakBonus", data.streakBonus)
            .put("points", data.points)
            .put("newStreak", data.newStreak)
            .put("streakIncreased", data.streakIncreased)
            .put("leveledUp", data.leveledUp)
            .put("oldLevel", data.oldLevel)
            .put("newLevel", data.newLevel)
            .put("totalCoins", data.totalCoins)
            .put("achievementCoins", data.achievementCoins)
            .put("achievementPoints", data.achievementPoints)
            .put("dailyCapApplied", data.dailyCapApplied)
            .put("deepFocus", data.deepFocus)
            .put("blockedCount", data.blockedCount)
            .put("cityLevel", data.cityLevel)
            .put("cityXp", data.cityXp)
            .put("achievements", JSONArray().apply {
                data.achievements.forEach { a ->
                    put(JSONObject().put("id", a.id).put("title", a.title).put("titleAr", a.titleAr).put("coins", a.coins).put("points", a.points))
                }
            })
        edit(context) { it.putString("pending_celebration", json.toString()) }
    }

    fun readPendingCelebration(context: Context): PendingCelebration? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("pending_celebration", null) ?: return null
        return try {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("achievements") ?: JSONArray()
            val list = (0 until arr.length()).map { i ->
                val a = arr.getJSONObject(i)
                CelebrationAchievement(
                    id = a.getString("id"), title = a.optString("title"), titleAr = a.optString("titleAr"),
                    coins = a.optInt("coins"), points = a.optInt("points")
                )
            }
            PendingCelebration(
                sessionKey = o.getString("sessionKey"),
                completed = o.optBoolean("completed"),
                plannedMinutes = o.optInt("plannedMinutes"),
                focusedSeconds = o.optInt("focusedSeconds"),
                coins = o.optInt("coins"),
                baseCoins = o.optInt("baseCoins"),
                completionBonus = o.optInt("completionBonus"),
                deepBonus = o.optInt("deepBonus"),
                streakBonus = o.optInt("streakBonus"),
                points = o.optInt("points"),
                newStreak = o.optInt("newStreak"),
                streakIncreased = o.optBoolean("streakIncreased"),
                leveledUp = o.optBoolean("leveledUp"),
                oldLevel = o.optInt("oldLevel"),
                newLevel = o.optInt("newLevel"),
                totalCoins = o.optInt("totalCoins"),
                achievementCoins = o.optInt("achievementCoins"),
                achievementPoints = o.optInt("achievementPoints"),
                achievements = list,
                dailyCapApplied = o.optBoolean("dailyCapApplied"),
                deepFocus = o.optBoolean("deepFocus"),
                blockedCount = o.optInt("blockedCount"),
                cityLevel = o.optInt("cityLevel", 1),
                cityXp = o.optInt("cityXp")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun clearPendingCelebration(context: Context) = edit(context) { it.remove("pending_celebration") }

    // ----- Deep focus guard state (read by FocusGuardService) -----
    private fun guard(context: Context) = context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)

    fun updateGuardState(context: Context, active: Boolean, deadlineAt: Long, allowedPackages: Set<String>, arabic: Boolean = true) {
        guard(context).edit()
            .putBoolean("active", active)
            .putLong("deadline_at", deadlineAt)
            .putStringSet("allowed", allowedPackages.toSet())
            .putBoolean("arabic", arabic)
            .apply()
    }

    fun guardArabic(context: Context): Boolean = guard(context).getBoolean("arabic", true)

    fun isGuardActive(context: Context, now: Long = System.currentTimeMillis()): Boolean {
        val p = guard(context)
        return p.getBoolean("active", false) && p.getLong("deadline_at", 0L) > now
    }

    fun guardDeadline(context: Context): Long = guard(context).getLong("deadline_at", 0L)

    fun guardAllowedPackages(context: Context): Set<String> =
        guard(context).getStringSet("allowed", emptySet())?.toSet() ?: emptySet()

    fun blockedCount(context: Context): Int = guard(context).getInt("blocked_count", 0)

    fun resetBlockedCount(context: Context) {
        guard(context).edit().putInt("blocked_count", 0).commit()
    }

    fun incrementBlockedCount(context: Context): Int {
        val p = guard(context)
        val next = p.getInt("blocked_count", 0) + 1
        p.edit().putInt("blocked_count", next).commit()
        return next
    }
}
