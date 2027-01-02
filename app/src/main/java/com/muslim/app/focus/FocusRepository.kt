package com.muslim.app.focus

import android.content.Context
import androidx.room.withTransaction
import com.muslim.app.data.CityItemEntity
import com.muslim.app.data.FocusAchievementEntity
import com.muslim.app.data.FocusLifetimeTotals
import com.muslim.app.data.FocusProfileEntity
import com.muslim.app.data.FocusSessionEntity
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.data.RewardEventEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class SessionFinalizeInput(
    val sessionKey: String,
    val plannedMinutes: Int,
    val focusedSeconds: Int,
    val completed: Boolean,
    val deepFocus: Boolean,
    val taskId: Long?,
    val startedAt: Long,
    val endedAt: Long,
    val blockedCount: Int,
    val arabic: Boolean
)

data class SessionAward(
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
    val unlockedAchievements: List<AchievementDef>,
    val dailyCapApplied: Boolean,
    val deepFocus: Boolean,
    val blockedCount: Int,
    val cityLevel: Int,
    val cityXp: Int
)

/**
 * Single gateway for every focus / reward / city mutation. All economy writes happen inside Room
 * transactions and focus sessions carry a unique sessionKey so rewards can never be duplicated.
 */
class FocusRepository(context: Context, private val db: MuslimDatabase) {
    private val appContext = context.applicationContext
    private val dao = db.focusDao()

    fun observeOverview(): Flow<FocusOverview> {
        val dailyAndTotals = combine(
            dao.observeDailyFocus(),
            dao.observeLifetimeTotals()
        ) { daily, totals -> daily to totals }
        return combine(
            dao.observeProfile(),
            dao.observeSessions(),
            dao.observeCityItems(),
            dao.observeAchievements(),
            dailyAndTotals
        ) { profile, sessions, items, achievements, (daily, totals) ->
            FocusOverviewBuilder.build(profile, sessions, items, achievements, daily, lifetime = totals)
        }
    }

    /** Reward ledger (sessions, achievements) shown in the reward history UI. */
    fun observeRewardEvents(limit: Int = 40): Flow<List<RewardEventEntity>> =
        dao.observeRewardEvents(limit)

    /** City XP always combines placed items with real focused time (past sessions). */
    private suspend fun cityBreakdown(items: List<CityItemEntity>): FocusRewards.CityXpBreakdown =
        FocusRewards.cityXpBreakdown(items, dao.totalFocusedSeconds())

    private suspend fun ensureProfile(now: Long): FocusProfileEntity {
        dao.getProfile()?.let { return it }
        val fresh = FocusProfileEntity(createdAt = now, updatedAt = now)
        dao.insertProfile(fresh)
        return dao.getProfile() ?: fresh
    }

    // ------------------------------------------------------------------
    // Session completion & rewards
    // ------------------------------------------------------------------

    /**
     * Records a finished or partially finished focus session exactly once and returns the awarded
     * reward, or null when the session is invalid, too short, or was already processed.
     */
    suspend fun finalizeSession(input: SessionFinalizeInput): SessionAward? {
        if (input.sessionKey.isBlank()) return null
        val award = db.withTransaction {
            if (dao.sessionByKey(input.sessionKey) != null) return@withTransaction null
            val now = input.endedAt
            val profile = ensureProfile(now)
            val todayKey = FocusTime.dayKey(now)
            val planned = input.plannedMinutes.coerceIn(1, 100)
            val storedSeconds = if (input.completed) planned * 60 else input.focusedSeconds.coerceIn(0, planned * 60)
            val reward = FocusRewards.calculate(
                SessionRewardInput(
                    plannedMinutes = planned,
                    focusedSeconds = storedSeconds,
                    completed = input.completed,
                    deepFocus = input.deepFocus,
                    currentStreak = profile.currentStreak,
                    lastFocusDay = profile.lastFocusDay,
                    todayKey = todayKey,
                    coinsEarnedToday = dao.coinsFromSessionsOn(todayKey)
                )
            )
            if (!reward.valid) return@withTransaction null

            val oldLevel = FocusRewards.levelForPoints(profile.points)
            dao.insertSession(
                FocusSessionEntity(
                    durationMinutes = planned,
                    completedAt = now,
                    taskId = input.taskId,
                    plannedMinutes = planned,
                    focusedSeconds = storedSeconds,
                    status = if (input.completed) "COMPLETED" else "PARTIAL",
                    coinsAwarded = reward.coins,
                    pointsAwarded = reward.points,
                    streakBonus = reward.streakBonus,
                    deepFocus = input.deepFocus,
                    sessionKey = input.sessionKey,
                    dayKey = todayKey,
                    startedAt = input.startedAt,
                    endedAt = now,
                    isEarly = FocusTime.isEarlyHour(input.startedAt),
                    blockedCount = input.blockedCount.coerceAtLeast(0)
                )
            )
            val sessionDescription = if (input.completed) "Focus session · $planned min" else "Partial focus · ${storedSeconds / 60} min"
            val sessionDescriptionAr = if (input.completed) "جلسة تركيز · $planned دقيقة" else "جلسة غير مكتملة · ${storedSeconds / 60} دقيقة"
            dao.insertRewardEvent(
                RewardEventEntity(
                    sessionKey = input.sessionKey, kind = "SESSION", coins = reward.coins,
                    points = reward.points, description = sessionDescription, descriptionAr = sessionDescriptionAr,
                    createdAt = now
                )
            )
            var updatedProfile = profile.copy(
                coins = profile.coins + reward.coins,
                points = profile.points + reward.points,
                totalCoinsEarned = profile.totalCoinsEarned + reward.coins,
                currentStreak = reward.newStreak,
                longestStreak = maxOf(profile.longestStreak, reward.newStreak),
                lastFocusDay = if (reward.streakIncreased) todayKey else profile.lastFocusDay,
                updatedAt = now
            )

            val outcome = grantAchievements(updatedProfile, now)
            updatedProfile = outcome.first
            dao.updateProfile(updatedProfile)

            val newLevel = FocusRewards.levelForPoints(updatedProfile.points)
            val items = dao.cityItems()
            val breakdown = cityBreakdown(items)
            val celebration = PendingCelebration(
                sessionKey = input.sessionKey,
                completed = input.completed,
                plannedMinutes = planned,
                focusedSeconds = storedSeconds,
                coins = reward.coins,
                baseCoins = reward.baseCoins,
                completionBonus = reward.completionBonus,
                deepBonus = reward.deepBonus,
                streakBonus = reward.streakBonus,
                points = reward.points,
                newStreak = reward.newStreak,
                streakIncreased = reward.streakIncreased,
                leveledUp = newLevel > oldLevel,
                oldLevel = oldLevel,
                newLevel = newLevel,
                totalCoins = updatedProfile.coins,
                achievementCoins = outcome.second.sumOf { it.coins },
                achievementPoints = outcome.second.sumOf { it.points },
                achievements = outcome.second,
                dailyCapApplied = reward.dailyCapApplied,
                deepFocus = input.deepFocus,
                blockedCount = input.blockedCount.coerceAtLeast(0),
                cityLevel = FocusRewards.cityLevelForXp(breakdown.totalXp),
                cityXp = breakdown.totalXp
            )
            FocusPrefs.writePendingCelebration(appContext, celebration)
            SessionAward(
                sessionKey = input.sessionKey, completed = input.completed, plannedMinutes = planned,
                focusedSeconds = storedSeconds, coins = reward.coins, baseCoins = reward.baseCoins,
                completionBonus = reward.completionBonus, deepBonus = reward.deepBonus,
                streakBonus = reward.streakBonus, points = reward.points, newStreak = reward.newStreak,
                streakIncreased = reward.streakIncreased, leveledUp = newLevel > oldLevel,
                oldLevel = oldLevel, newLevel = newLevel, totalCoins = updatedProfile.coins,
                unlockedAchievements = outcome.second.mapNotNull { FocusAchievements.byId(it.id) },
                dailyCapApplied = reward.dailyCapApplied, deepFocus = input.deepFocus,
                blockedCount = input.blockedCount.coerceAtLeast(0), cityLevel = celebration.cityLevel,
                cityXp = celebration.cityXp
            )
        }
        return award
    }

    private suspend fun collectStats(profile: FocusProfileEntity, items: List<CityItemEntity>): AchievementStats {
        val breakdown = cityBreakdown(items)
        return AchievementStats(
            completedSessions = dao.completedSessionCount(),
            totalFocusSeconds = dao.totalFocusedSeconds(),
            longestSessionMinutes = dao.longestCompletedMinutes(),
            currentStreak = profile.currentStreak,
            longestStreak = profile.longestStreak,
            deepCompleted = dao.deepCompletedCount(),
            earlySessions = dao.earlySessionCount(),
            cityLevel = FocusRewards.cityLevelForXp(breakdown.totalXp),
            placedItems = breakdown.placedCount,
            maxItemLevel = breakdown.maxItemLevel,
            distinctTypes = dao.distinctPurchasedTypes(),
            roadTiles = breakdown.roadTiles
        )
    }

    /** Evaluates and grants all newly met achievements. Returns (updated profile, new achievements). */
    private suspend fun grantAchievements(
        profile: FocusProfileEntity,
        now: Long
    ): Pair<FocusProfileEntity, List<CelebrationAchievement>> {
        val unlocked = dao.achievements().map { it.id }.toSet()
        val stats = collectStats(profile, dao.cityItems())
        val newly = FocusAchievements.evaluate(stats, unlocked)
        if (newly.isEmpty()) return profile to emptyList()
        var updated = profile
        val granted = mutableListOf<CelebrationAchievement>()
        for (def in newly) {
            val inserted = dao.insertAchievement(
                FocusAchievementEntity(id = def.id, unlockedAt = now, rewardedCoins = def.rewardCoins, rewardedPoints = def.rewardPoints)
            )
            if (inserted == -1L) continue
            dao.insertRewardEvent(
                RewardEventEntity(
                    sessionKey = "achv:${def.id}", kind = "ACHIEVEMENT", coins = def.rewardCoins,
                    points = def.rewardPoints, description = def.titleEn, descriptionAr = def.titleAr, createdAt = now
                )
            )
            updated = updated.copy(
                coins = updated.coins + def.rewardCoins,
                points = updated.points + def.rewardPoints,
                totalCoinsEarned = updated.totalCoinsEarned + def.rewardCoins,
                updatedAt = now
            )
            granted.add(CelebrationAchievement(def.id, def.titleEn, def.titleAr, def.rewardCoins, def.rewardPoints))
        }
        return updated to granted
    }

    // ------------------------------------------------------------------
    // City shop, placement & upgrades
    // ------------------------------------------------------------------

    suspend fun buyItem(itemId: String): CityActionResult {
        val def = CityCatalog.item(itemId) ?: return CityActionResult(false, "عنصر غير معروف", "Unknown item")
        return db.withTransaction {
            val now = System.currentTimeMillis()
            val profile = ensureProfile(now)
            val items = dao.cityItems()
            val breakdown = cityBreakdown(items)
            val cityLevel = FocusRewards.cityLevelForXp(breakdown.totalXp)
            val context = UnlockContext(
                cityLevel = cityLevel,
                userLevel = FocusRewards.levelForPoints(profile.points),
                totalFocusMinutes = dao.totalFocusedSeconds() / 60,
                ownedCount = items.count { it.itemId == itemId }
            )
            val lockAr = CityUnlocks.lockReason(def, context, true)
            if (lockAr != null) {
                return@withTransaction CityActionResult(
                    false, lockAr, CityUnlocks.lockReason(def, context, false)
                )
            }
            if (profile.coins < def.price) {
                val missing = def.price - profile.coins
                return@withTransaction CityActionResult(
                    false,
                    "تحتاج $missing عملة إضافية",
                    "You need $missing more coins"
                )
            }
            val newId = dao.insertCityItem(CityItemEntity(itemId = itemId, isPlaced = false, purchasedAt = now, updatedAt = now))
            var updated = profile.copy(
                coins = profile.coins - def.price,
                totalCoinsSpent = profile.totalCoinsSpent + def.price,
                updatedAt = now
            )
            val outcome = grantAchievements(updated, now)
            updated = outcome.first
            dao.updateProfile(updated)
            CityActionResult(
                ok = true, newItemId = newId, unlockedAchievements = outcome.second,
                cost = def.price, newCityLevel = cityLevel
            )
        }
    }

    suspend fun placeItem(id: Long, x: Int, y: Int): CityActionResult {
        return db.withTransaction {
            val now = System.currentTimeMillis()
            val item = dao.cityItem(id) ?: return@withTransaction CityActionResult(false, "العنصر غير موجود", "Item not found")
            val def = CityCatalog.item(item.itemId) ?: return@withTransaction CityActionResult(false, "عنصر غير معروف", "Unknown item")
            if (!CityCatalog.inBounds(x, y)) return@withTransaction CityActionResult(false, "مكان غير صالح", "Invalid tile")
            val items = dao.cityItems()
            if (!item.isPlaced && items.count { it.isPlaced } >= CityCatalog.MAX_PLACED_ITEMS) {
                return@withTransaction CityActionResult(
                    false,
                    "المدينة ممتلئة (${CityCatalog.MAX_PLACED_ITEMS} عنصراً). انقل عنصراً إلى المخزن أولاً",
                    "The city is full (${CityCatalog.MAX_PLACED_ITEMS} items). Move one to storage first"
                )
            }
            if (!FocusRewards.canPlaceAt(items, x, y, ignoreId = id)) {
                return@withTransaction CityActionResult(false, "هذه الأرض مشغولة", "That tile is occupied")
            }
            val focusSeconds = dao.totalFocusedSeconds()
            val beforeXp = FocusRewards.cityXp(items, focusSeconds)
            val beforeLevel = FocusRewards.cityLevelForXp(beforeXp)
            val beforeStage = CityCatalog.stageForCityLevel(beforeLevel).index
            dao.updateCityItem(item.copy(gridX = x, gridY = y, isPlaced = true, updatedAt = now))
            val afterItems = dao.cityItems()
            val afterLevel = FocusRewards.cityLevelForXp(FocusRewards.cityXp(afterItems, focusSeconds))
            val afterStage = CityCatalog.stageForCityLevel(afterLevel).index
            val profile = ensureProfile(now)
            val outcome = grantAchievements(profile, now)
            dao.updateProfile(outcome.first)
            CityActionResult(
                ok = true, unlockedAchievements = outcome.second,
                cityLeveledUp = afterLevel > beforeLevel, newCityLevel = afterLevel,
                newStageUnlocked = afterStage > beforeStage
            )
        }
    }

    suspend fun storeItem(id: Long): CityActionResult {
        return db.withTransaction {
            val item = dao.cityItem(id) ?: return@withTransaction CityActionResult(false, "العنصر غير موجود", "Item not found")
            if (!item.isPlaced) return@withTransaction CityActionResult(true)
            dao.updateCityItem(item.copy(isPlaced = false, updatedAt = System.currentTimeMillis()))
            CityActionResult(true)
        }
    }

    suspend fun rotateItem(id: Long): CityActionResult {
        return db.withTransaction {
            val item = dao.cityItem(id) ?: return@withTransaction CityActionResult(false, "العنصر غير موجود", "Item not found")
            val def = CityCatalog.item(item.itemId) ?: return@withTransaction CityActionResult(false, "عنصر غير معروف", "Unknown item")
            if (!def.supportsRotation) return@withTransaction CityActionResult(false, "هذا العنصر لا يدعم التدوير", "This item cannot be rotated")
            dao.updateCityItem(item.copy(rotation = (item.rotation + 1) % 4, updatedAt = System.currentTimeMillis()))
            CityActionResult(true)
        }
    }

    suspend fun upgradeItem(id: Long): CityActionResult {
        return db.withTransaction {
            val now = System.currentTimeMillis()
            val item = dao.cityItem(id) ?: return@withTransaction CityActionResult(false, "العنصر غير موجود", "Item not found")
            val def = CityCatalog.item(item.itemId) ?: return@withTransaction CityActionResult(false, "عنصر غير معروف", "Unknown item")
            if (!def.upgradeable || item.level >= def.maxLevel) {
                return@withTransaction CityActionResult(false, "وصل هذا المبنى لأعلى مستوى", "This building is already at max level")
            }
            val cost = FocusRewards.upgradeCost(def, item.level)
            val profile = ensureProfile(now)
            if (profile.coins < cost) {
                val missing = cost - profile.coins
                return@withTransaction CityActionResult(
                    false, "تحتاج $missing عملة إضافية للتطوير", "You need $missing more coins to upgrade"
                )
            }
            val itemsBefore = dao.cityItems()
            val focusSeconds = dao.totalFocusedSeconds()
            val beforeLevel = FocusRewards.cityLevelForXp(FocusRewards.cityXp(itemsBefore, focusSeconds))
            val beforeStage = CityCatalog.stageForCityLevel(beforeLevel).index
            dao.updateCityItem(item.copy(level = item.level + 1, updatedAt = now))
            val updatedProfile = profile.copy(
                coins = profile.coins - cost,
                totalCoinsSpent = profile.totalCoinsSpent + cost,
                updatedAt = now
            )
            val outcome = grantAchievements(updatedProfile, now)
            dao.updateProfile(outcome.first)
            val afterItems = dao.cityItems()
            val afterLevel = FocusRewards.cityLevelForXp(FocusRewards.cityXp(afterItems, focusSeconds))
            val afterStage = CityCatalog.stageForCityLevel(afterLevel).index
            CityActionResult(
                ok = true, unlockedAchievements = outcome.second, cost = cost,
                cityLeveledUp = afterLevel > beforeLevel, newCityLevel = afterLevel,
                newStageUnlocked = afterStage > beforeStage
            )
        }
    }

    // ------------------------------------------------------------------
    // Worker helpers
    // ------------------------------------------------------------------

    suspend fun focusedSecondsOn(dayKey: String): Int = dao.focusedSecondsOn(dayKey)
    suspend fun sessionCountOn(dayKey: String): Int = dao.sessionCountOn(dayKey)
    suspend fun coinsEarnedOn(dayKey: String): Int = dao.coinsEarnedOn(dayKey)
}
