package com.muslim.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Singleton profile (id = 1) holding the focus economy wallet, level points and streak state.
 * Aggregate focus stats (sessions, focused seconds, longest session) are derived from
 * `focus_sessions` so there is a single source of truth and no drift.
 */
@Entity(tableName = "focus_profile")
data class FocusProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 0,
    val points: Int = 0,
    val totalCoinsEarned: Int = 0,
    val totalCoinsSpent: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastFocusDay: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * One purchased city object. When [isPlaced] is false the object lives in the user's storage
 * (inventory) and keeps its last coordinates only for reference.
 */
@Entity(tableName = "city_items")
data class CityItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val gridX: Int = -1,
    val gridY: Int = -1,
    val rotation: Int = 0,
    val level: Int = 1,
    val isPlaced: Boolean = false,
    val purchasedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/** Unlocked achievements. The id is the achievement key; rows are never duplicated. */
@Entity(tableName = "focus_achievements")
data class FocusAchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long,
    val rewardedCoins: Int,
    val rewardedPoints: Int,
    val isSeen: Boolean = true
)

/**
 * Append-only reward ledger. The unique (sessionKey, kind) index guarantees that a focus session
 * can never be rewarded twice, even if completion is retried after a process crash.
 */
@Entity(
    tableName = "focus_reward_events",
    indices = [Index(value = ["sessionKey", "kind"], unique = true)]
)
data class RewardEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionKey: String,
    val kind: String,
    val coins: Int,
    val points: Int,
    val description: String,
    val descriptionAr: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** Aggregated focus per local day, used by charts and the dashboard. */
data class DailyFocusRow(
    val dayKey: String,
    val seconds: Int,
    val sessions: Int
)


/**
 * Lifetime focus aggregates queried directly in SQL so totals and direct city growth do not
 * depend on how many recent sessions are loaded for display.
 */
data class FocusLifetimeTotals(
    val totalSessions: Int = 0,
    val completedSessions: Int = 0,
    val totalFocusedSeconds: Int = 0,
    val completedPlannedMinutes: Int = 0,
    val longestCompletedMinutes: Int = 0,
    val deepCompletedSessions: Int = 0,
    val earlySessions: Int = 0
)
