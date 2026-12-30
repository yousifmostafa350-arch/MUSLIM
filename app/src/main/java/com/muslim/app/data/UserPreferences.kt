package com.muslim.app.data
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name="user_settings")
data class AppSettings(val language: String="ar", val compactDashboard: Boolean=false, val prayerCity:String="suez", val prayerNotificationsEnabled:Boolean=false)

class UserPreferences(private val context: Context) {
    private object Keys {
        val language = stringPreferencesKey("language")
        val compact = booleanPreferencesKey("compact_dashboard")
        val prayerCity = stringPreferencesKey("prayer_city")
        val prayerNotifications = booleanPreferencesKey("prayer_notifications")
    }
    val settings: Flow<AppSettings> = context.settingsStore.data.map { p ->
        AppSettings(p[Keys.language] ?: "ar", p[Keys.compact] ?: false, p[Keys.prayerCity] ?: "suez", p[Keys.prayerNotifications] ?: false)
    }
    suspend fun setLanguage(language: String) { context.settingsStore.edit { it[Keys.language] = language } }
    suspend fun setCompactDashboard(value: Boolean) { context.settingsStore.edit { it[Keys.compact] = value } }
    suspend fun setPrayerCity(value:String) { context.settingsStore.edit { it[Keys.prayerCity] = value } }
    suspend fun setPrayerNotifications(value:Boolean) { context.settingsStore.edit { it[Keys.prayerNotifications] = value } }
}
