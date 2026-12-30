package com.muslim.app.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "user_settings")

data class AppSettings(
    val language: String = "ar",
    val compactDashboard: Boolean = false,
    val themeMode: String = "dark",
    val prayerCity: String = "suez",
    val prayerMethod: String = "EGYPTIAN",
    val prayerNotificationsEnabled: Boolean = false,
    val taskNotificationsEnabled: Boolean = true,
    val focusNotificationsEnabled: Boolean = true,
    val automationNotificationsEnabled: Boolean = true,
    val habitNotificationsEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStart: String = "22:00",
    val quietEnd: String = "07:00",
    val quranDailyTarget: Int = 1,
    val morningAdhkarTarget: Int = 1,
    val eveningAdhkarTarget: Int = 1,
    val aiEnabled: Boolean = false,
    val aiBaseUrl: String = "https://api.openai.com/v1",
    val aiModel: String = "gpt-4o-mini",
    val onboardingDone: Boolean = false
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val language = stringPreferencesKey("language")
        val compact = booleanPreferencesKey("compact_dashboard")
        val themeMode = stringPreferencesKey("theme_mode")
        val prayerCity = stringPreferencesKey("prayer_city")
        val prayerMethod = stringPreferencesKey("prayer_method")
        val prayerNotifications = booleanPreferencesKey("prayer_notifications")
        val taskNotifications = booleanPreferencesKey("task_notifications")
        val focusNotifications = booleanPreferencesKey("focus_notifications")
        val automationNotifications = booleanPreferencesKey("automation_notifications")
        val habitNotifications = booleanPreferencesKey("habit_notifications")
        val quietHours = booleanPreferencesKey("quiet_hours_enabled")
        val quietStart = stringPreferencesKey("quiet_start")
        val quietEnd = stringPreferencesKey("quiet_end")
        val quranTarget = intPreferencesKey("quran_daily_target")
        val morningTarget = intPreferencesKey("morning_adhkar_target")
        val eveningTarget = intPreferencesKey("evening_adhkar_target")
        val aiEnabled = booleanPreferencesKey("ai_enabled")
        val aiBaseUrl = stringPreferencesKey("ai_base_url")
        val aiModel = stringPreferencesKey("ai_model")
        val onboardingDone = booleanPreferencesKey("onboarding_done")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { p ->
        AppSettings(
            language = p[Keys.language] ?: "ar",
            compactDashboard = p[Keys.compact] ?: false,
            themeMode = p[Keys.themeMode] ?: "dark",
            prayerCity = p[Keys.prayerCity] ?: "suez",
            prayerMethod = p[Keys.prayerMethod] ?: "EGYPTIAN",
            prayerNotificationsEnabled = p[Keys.prayerNotifications] ?: false,
            taskNotificationsEnabled = p[Keys.taskNotifications] ?: true,
            focusNotificationsEnabled = p[Keys.focusNotifications] ?: true,
            automationNotificationsEnabled = p[Keys.automationNotifications] ?: true,
            habitNotificationsEnabled = p[Keys.habitNotifications] ?: true,
            quietHoursEnabled = p[Keys.quietHours] ?: false,
            quietStart = p[Keys.quietStart] ?: "22:00",
            quietEnd = p[Keys.quietEnd] ?: "07:00",
            quranDailyTarget = (p[Keys.quranTarget] ?: 1).coerceIn(1, 100),
            morningAdhkarTarget = (p[Keys.morningTarget] ?: 1).coerceIn(1, 10),
            eveningAdhkarTarget = (p[Keys.eveningTarget] ?: 1).coerceIn(1, 10),
            aiEnabled = p[Keys.aiEnabled] ?: false,
            aiBaseUrl = p[Keys.aiBaseUrl] ?: "https://api.openai.com/v1",
            aiModel = p[Keys.aiModel] ?: "gpt-4o-mini",
            onboardingDone = p[Keys.onboardingDone] ?: false
        )
    }

    private suspend fun edit(block: (MutablePreferences) -> Unit) = context.settingsStore.edit(block)

    suspend fun setLanguage(language: String) = edit { it[Keys.language] = if (language == "en") "en" else "ar" }
    suspend fun setCompactDashboard(value: Boolean) = edit { it[Keys.compact] = value }
    suspend fun setThemeMode(value: String) = edit { it[Keys.themeMode] = if (value in listOf("dark", "light", "system")) value else "dark" }
    suspend fun setPrayerCity(value: String) = edit { it[Keys.prayerCity] = value }
    suspend fun setPrayerMethod(value: String) = edit { it[Keys.prayerMethod] = value }
    suspend fun setPrayerNotifications(value: Boolean) = edit { it[Keys.prayerNotifications] = value }
    suspend fun setTaskNotifications(value: Boolean) = edit { it[Keys.taskNotifications] = value }
    suspend fun setFocusNotifications(value: Boolean) = edit { it[Keys.focusNotifications] = value }
    suspend fun setAutomationNotifications(value: Boolean) = edit { it[Keys.automationNotifications] = value }
    suspend fun setHabitNotifications(value: Boolean) = edit { it[Keys.habitNotifications] = value }
    suspend fun setQuietHoursEnabled(value: Boolean) = edit { it[Keys.quietHours] = value }
    suspend fun setQuietStart(value: String) = edit { it[Keys.quietStart] = value }
    suspend fun setQuietEnd(value: String) = edit { it[Keys.quietEnd] = value }
    suspend fun setQuranDailyTarget(value: Int) = edit { it[Keys.quranTarget] = value.coerceIn(1, 100) }
    suspend fun setMorningAdhkarTarget(value: Int) = edit { it[Keys.morningTarget] = value.coerceIn(1, 10) }
    suspend fun setEveningAdhkarTarget(value: Int) = edit { it[Keys.eveningTarget] = value.coerceIn(1, 10) }
    suspend fun setAiEnabled(value: Boolean) = edit { it[Keys.aiEnabled] = value }
    suspend fun setAiBaseUrl(value: String) = edit { it[Keys.aiBaseUrl] = value.trim().take(300) }
    suspend fun setAiModel(value: String) = edit { it[Keys.aiModel] = value.trim().take(100) }
    suspend fun setOnboardingDone(value: Boolean) = edit { it[Keys.onboardingDone] = value }
}
