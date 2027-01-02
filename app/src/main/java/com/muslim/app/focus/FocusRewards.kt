package com.muslim.app.focus

import com.muslim.app.data.CityItemEntity
import com.muslim.app.data.DailyFocusRow
import com.muslim.app.data.FocusAchievementEntity
import com.muslim.app.data.FocusLifetimeTotals
import com.muslim.app.data.FocusProfileEntity
import com.muslim.app.data.FocusSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/** Pure calendar helpers shared by rewards, streaks, charts and tests. */
object FocusTime {
    const val DAY_MILLIS = 24 * 60 * 60 * 1000L

    fun dayKey(millis: Long, tz: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(tz)
        cal.timeInMillis = millis
        return String.format(
            Locale.US, "%04d-%02d-%02d",
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Days since 1970-01-01 for a yyyy-MM-dd key (parsed in UTC so DST never shifts the day). */
    fun epochDay(key: String): Int? {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
            val date: Date = format.parse(key) ?: return null
            Math.floorDiv(date.time, DAY_MILLIS).toInt()
        } catch (_: Exception) {
            null
        }
    }

    fun addDays(key: String, days: Int): String {
        val day = epochDay(key) ?: return key
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return format.format(Date((day + days).toLong() * DAY_MILLIS))
    }

    fun isNextDay(previous: String, next: String): Boolean {
        val a = epochDay(previous) ?: return false
        val b = epochDay(next) ?: return false
        return b - a == 1
    }

    /** Returns [count] day keys ending with [endKey], oldest first. */
    fun lastDayKeys(endKey: String, count: Int): List<String> =
        (count - 1 downTo 0).map { addDays(endKey, -it) }

    fun startOfDay(millis: Long, tz: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(tz)
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Sessions started in the early morning (04:00–07:59) count as early-bird sessions. */
    fun isEarlyHour(millis: Long, tz: TimeZone = TimeZone.getDefault()): Boolean {
        val cal = Calendar.getInstance(tz)
        cal.timeInMillis = millis
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour in 4..7
    }
}

data class SessionRewardInput(
    val plannedMinutes: Int,
    val focusedSeconds: Int,
    val completed: Boolean,
    val deepFocus: Boolean,
    val currentStreak: Int,
    val lastFocusDay: String,
    val todayKey: String,
    val coinsEarnedToday: Int,
    /** Best streak before this session; used only to report the updated longest streak. */
    val longestStreakBefore: Int = 0
)

data class SessionReward(
    val valid: Boolean,
    val coins: Int = 0,
    val baseCoins: Int = 0,
    val completionBonus: Int = 0,
    val deepBonus: Int = 0,
    val streakBonus: Int = 0,
    val points: Int = 0,
    val newStreak: Int = 0,
    val streakIncreased: Boolean = false,
    val newLongestStreak: Int = 0,
    val dailyCapApplied: Boolean = false
)

data class LevelProgress(
    val level: Int,
    val intoLevel: Int,
    val span: Int,
    val fraction: Float,
    val totalPoints: Int
) {
    val pointsToNext: Int get() = (span - intoLevel).coerceAtLeast(0)
}

data class CityLevelProgress(
    val xp: Int,
    val level: Int,
    val intoLevel: Int,
    val span: Int,
    val fraction: Float,
    val stage: CityStage,
    val nextStage: CityStage?
)

/**
 * Pure reward economy. All values are derived from real focused time so fake or duplicated
 * sessions cannot inflate the wallet.
 */
object FocusRewards {
    /** Sessions shorter than this (actually focused) earn nothing and are not recorded. */
    const val MIN_VALID_FOCUS_SECONDS = 300
    /** Maximum session coins (all bonuses included) that can be earned per local day. */
    const val DAILY_COIN_CAP = 400

    fun calculate(input: SessionRewardInput): SessionReward {
        val planned = input.plannedMinutes.coerceIn(1, 100)
        val deep = input.deepFocus
        // Streak is evaluated for completed sessions only.
        var newStreak = input.currentStreak
        var streakIncreased = false
        var streakBonus = 0
        if (input.completed && input.todayKey.isNotEmpty()) {
            if (input.lastFocusDay == input.todayKey) {
                newStreak = input.currentStreak.coerceAtLeast(1)
            } else {
                newStreak = if (input.currentStreak > 0 && FocusTime.isNextDay(input.lastFocusDay, input.todayKey)) {
                    input.currentStreak + 1
                } else {
                    1
                }
                streakIncreased = true
                streakBonus = 2 + (newStreak - 1).coerceIn(0, 8)
            }
        }
        val priorLongest = maxOf(input.longestStreakBefore, input.currentStreak)
        val longest = maxOf(priorLongest, newStreak)

        if (input.completed) {
            // A completed session always counts the full planned time (the timer cannot finish early).
            val focusedSeconds = maxOf(input.focusedSeconds, planned * 60)
            if (focusedSeconds < MIN_VALID_FOCUS_SECONDS) {
                return SessionReward(
                    valid = false, newStreak = newStreak, streakIncreased = streakIncreased,
                    newLongestStreak = longest
                )
            }
            val base = focusedSeconds / 120 // 1 coin per 2 focused minutes
            val completion = 2 + ((planned * 3 + 5) / 10) // flat bonus + 30% of planned minutes
            val deepBonus = if (deep) (base + completion) / 10 else 0
            val raw = base + completion + deepBonus + streakBonus
            val remaining = (DAILY_COIN_CAP - input.coinsEarnedToday).coerceAtLeast(0)
            val capped = minOf(raw, remaining)
            val points = planned + (if (planned >= 25) 5 else 0) + (if (deep) 3 else 0)
            return SessionReward(
                valid = true,
                coins = capped,
                baseCoins = base,
                completionBonus = completion,
                deepBonus = deepBonus,
                streakBonus = if (capped > 0) minOf(streakBonus, capped) else 0,
                points = points,
                newStreak = newStreak,
                streakIncreased = streakIncreased,
                newLongestStreak = longest,
                dailyCapApplied = capped < raw
            )
        }

        // Ended early: only actual focused time counts, at a lower rate and with no bonuses.
        if (input.focusedSeconds < MIN_VALID_FOCUS_SECONDS) {
            return SessionReward(
                valid = false, newStreak = input.currentStreak,
                newLongestStreak = priorLongest
            )
        }
        val base = input.focusedSeconds / 240 // 1 coin per 4 focused minutes
        val remaining = (DAILY_COIN_CAP - input.coinsEarnedToday).coerceAtLeast(0)
        val capped = minOf(base, remaining)
        return SessionReward(
            valid = capped > 0 || input.coinsEarnedToday >= DAILY_COIN_CAP,
            coins = capped,
            baseCoins = base,
            completionBonus = 0,
            deepBonus = 0,
            streakBonus = 0,
            points = 0,
            newStreak = input.currentStreak,
            streakIncreased = false,
            newLongestStreak = priorLongest,
            dailyCapApplied = capped < base
        )
    }

    // ----- User level (from points) -----
    fun pointsForLevel(level: Int): Int {
        val l = level.coerceAtLeast(1) - 1
        return 50 * l * (l + 1)
    }

    fun levelForPoints(points: Int): Int {
        val safe = points.coerceAtLeast(0)
        var level = 1
        while (level < 100 && pointsForLevel(level + 1) <= safe) level++
        return level
    }

    fun levelProgress(points: Int): LevelProgress {
        val safe = points.coerceAtLeast(0)
        val level = levelForPoints(safe)
        val from = pointsForLevel(level)
        val next = pointsForLevel(level + 1)
        val span = (next - from).coerceAtLeast(1)
        val into = (safe - from).coerceIn(0, span)
        return LevelProgress(level, into, span, (into.toFloat() / span).coerceIn(0f, 1f), safe)
    }

    // ----- City progression -----
    fun cityXpForLevel(level: Int): Int {
        val l = level.coerceAtLeast(1) - 1
        return 60 * l * (l + 1)
    }

    fun cityLevelForXp(xp: Int): Int {
        val safe = xp.coerceAtLeast(0)
        var level = 1
        while (level < 60 && cityXpForLevel(level + 1) <= safe) level++
        return level
    }

    fun cityLevelProgress(xp: Int): CityLevelProgress {
        val safe = xp.coerceAtLeast(0)
        val level = cityLevelForXp(safe)
        val from = cityXpForLevel(level)
        val nextLevelXp = cityXpForLevel(level + 1)
        val span = (nextLevelXp - from).coerceAtLeast(1)
        val into = (safe - from).coerceIn(0, span)
        val stage = CityCatalog.stageForCityLevel(level)
        return CityLevelProgress(
            xp = safe, level = level, intoLevel = into, span = span,
            fraction = (into.toFloat() / span).coerceIn(0f, 1f),
            stage = stage, nextStage = CityCatalog.nextStage(stage.index)
        )
    }

    fun hasAdjacentRoad(x: Int, y: Int, items: List<CityItemEntity>): Boolean {
        val neighbours = listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1)
        return items.any { item ->
            item.isPlaced && neighbours.any { (nx, ny) -> item.gridX == nx && item.gridY == ny } &&
                CityCatalog.item(item.itemId)?.visual == VisualKind.ROAD
        }
    }

    data class CityXpBreakdown(
        val baseXp: Int,
        val connectionBonus: Int,
        val totalXp: Int,
        val placedCount: Int,
        val connectedBuildings: Int,
        val roadTiles: Int,
        val distinctTypes: Int,
        val maxItemLevel: Int,
        /** City XP earned directly from real focused time, independent of purchases. */
        val focusXp: Int = 0
    )

    /** 1 city XP for every 3 minutes of real focus, so focusing alone grows the city. */
    const val FOCUS_SECONDS_PER_CITY_XP = 180

    fun focusCityXp(focusedSeconds: Int): Int = focusedSeconds.coerceAtLeast(0) / FOCUS_SECONDS_PER_CITY_XP

    fun cityXpBreakdown(items: List<CityItemEntity>, focusSeconds: Int = 0): CityXpBreakdown {
        var base = 0
        var bonus = 0
        var placed = 0
        var connected = 0
        var roads = 0
        var maxLevel = 0
        val types = mutableSetOf<String>()
        items.filter { it.isPlaced }.forEach { entity ->
            val def = CityCatalog.item(entity.itemId) ?: return@forEach
            placed++
            types.add(def.id)
            val level = entity.level.coerceIn(1, def.maxLevel)
            maxLevel = maxOf(maxLevel, level)
            base += def.xp * level
            if (def.visual == VisualKind.ROAD) roads++
            if (def.roadBonus && hasAdjacentRoad(entity.gridX, entity.gridY, items)) {
                connected++
                bonus += def.xp / 2
            }
        }
        val growth = focusCityXp(focusSeconds)
        return CityXpBreakdown(
            baseXp = base,
            connectionBonus = bonus,
            totalXp = base + bonus + growth,
            placedCount = placed,
            connectedBuildings = connected,
            roadTiles = roads,
            distinctTypes = types.size,
            maxItemLevel = maxLevel,
            focusXp = growth
        )
    }

    fun cityXp(items: List<CityItemEntity>, focusSeconds: Int = 0): Int =
        cityXpBreakdown(items, focusSeconds).totalXp

    /** Cost to upgrade a placed item from [currentLevel] to [currentLevel] + 1. */
    fun upgradeCost(def: CityItemDef, currentLevel: Int): Int {
        if (currentLevel >= def.maxLevel) return 0
        val raw = def.price * (0.7f + 0.3f * currentLevel)
        return ((raw / 5f).roundToInt() * 5).coerceAtLeast(15)
    }

    // ----- Placement rules -----
    fun canPlaceAt(items: List<CityItemEntity>, x: Int, y: Int, ignoreId: Long? = null): Boolean {
        if (!CityCatalog.inBounds(x, y)) return false
        return items.none { it.isPlaced && it.id != ignoreId && it.gridX == x && it.gridY == y }
    }

    /** First free tile spiralling out from the centre of the grid, or null when the city is full. */
    fun nextFreeTile(items: List<CityItemEntity>): Pair<Int, Int>? {
        val centre = CityCatalog.GRID_SIZE / 2
        val maxDist = CityCatalog.GRID_SIZE
        for (dist in 0..maxDist) {
            for (x in 0 until CityCatalog.GRID_SIZE) {
                for (y in 0 until CityCatalog.GRID_SIZE) {
                    if (Math.abs(x - centre) + Math.abs(y - centre) == dist && canPlaceAt(items, x, y)) return x to y
                }
            }
        }
        return null
    }

    fun placedCount(items: List<CityItemEntity>): Int = items.count { it.isPlaced }
    fun storedCount(items: List<CityItemEntity>): Int = items.count { !it.isPlaced }
}

data class UnlockContext(
    val cityLevel: Int,
    val userLevel: Int,
    val totalFocusMinutes: Int,
    val ownedCount: Int
)

object CityUnlocks {
    /** Returns null when the item may be bought now, otherwise a localized reason. */
    fun lockReason(def: CityItemDef, ctx: UnlockContext, arabic: Boolean): String? {
        // Compare the *current stage index* with the stage the item belongs to. City levels and
        // stage indices are different scales (stage 3 starts at city level 4, stage 5 at level 8),
        // so comparing raw cityLevel against requiredStage unlocked items early.
        val currentStage = CityCatalog.stageForCityLevel(ctx.cityLevel).index
        if (currentStage < def.requiredStage) {
            val stage = CityCatalog.stage(def.requiredStage)
            return if (arabic) {
                "يفتح في مرحلة «${stage.nameAr}» (مستوى المدينة ${stage.requiredLevel})"
            } else {
                "Unlocks at ${stage.nameEn} (city level ${stage.requiredLevel})"
            }
        }
        if (def.requiredLevel > 0 && ctx.userLevel < def.requiredLevel) {
            return if (arabic) "يتطلب المستوى ${def.requiredLevel}" else "Requires level ${def.requiredLevel}"
        }
        if (def.requiredFocusMinutes > 0 && ctx.totalFocusMinutes < def.requiredFocusMinutes) {
            return if (arabic) "يتطلب ${def.requiredFocusMinutes} دقيقة تركيز" else "Requires ${def.requiredFocusMinutes} focus minutes"
        }
        if (def.maxOwned > 0 && ctx.ownedCount >= def.maxOwned) {
            return if (arabic) "الحد الأقصى: ${def.maxOwned}" else "Limit reached: ${def.maxOwned}"
        }
        return null
    }

    fun isUnlocked(def: CityItemDef, ctx: UnlockContext): Boolean = lockReason(def, ctx, true) == null
}

data class AchievementDef(
    val id: String,
    val iconKey: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val rewardCoins: Int,
    val rewardPoints: Int
) {
    fun title(arabic: Boolean) = if (arabic) titleAr else titleEn
    fun desc(arabic: Boolean) = if (arabic) descAr else descEn
}

data class AchievementStats(
    val completedSessions: Int = 0,
    val totalFocusSeconds: Int = 0,
    val longestSessionMinutes: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val deepCompleted: Int = 0,
    val earlySessions: Int = 0,
    val cityLevel: Int = 1,
    val placedItems: Int = 0,
    val maxItemLevel: Int = 0,
    val distinctTypes: Int = 0,
    val roadTiles: Int = 0
)

object FocusAchievements {
    val all: List<AchievementDef> = listOf(
        AchievementDef("FIRST_STEP", "flag", "الخطوة الأولى", "First Step", "أكمل أول جلسة تركيز", "Complete your first focus session", 15, 10),
        AchievementDef("FOCUS_60", "hourglass", "ساعة تركيز", "One Hour Strong", "ركّز 60 دقيقة إجمالًا", "Focus for 60 minutes in total", 20, 15),
        AchievementDef("FOCUS_300", "auto_awesome", "خمس ساعات", "Five Hours Deep", "ركّز 300 دقيقة إجمالًا", "Focus for 300 minutes in total", 40, 30),
        AchievementDef("FOCUS_1000", "workspace_premium", "ألف دقيقة", "Thousand Minutes", "ركّز 1000 دقيقة إجمالًا", "Focus for 1000 minutes in total", 80, 60),
        AchievementDef("MARATHON", "timer", "جلسة ملحمية", "Marathon Session", "أكمل جلسة واحدة 60 دقيقة أو أكثر", "Complete a single session of 60+ minutes", 30, 25),
        AchievementDef("DEEP_5", "center_focus_strong", "تركيز عميق", "Laser Mind", "أكمل 5 جلسات في وضع التركيز العميق", "Complete 5 Deep Focus sessions", 40, 30),
        AchievementDef("STREAK_3", "local_fire_department", "ثلاثة أيام", "Three-Day Streak", "حافظ على تركيزك 3 أيام متتالية", "Focus 3 days in a row", 30, 20),
        AchievementDef("STREAK_7", "whatshot", "أسبوع بلا انقطاع", "Week of Discipline", "حافظ على تركيزك 7 أيام متتالية", "Focus 7 days in a row", 70, 50),
        AchievementDef("STREAK_30", "military_tech", "شهر من الالتزام", "Month of Commitment", "حافظ على تركيزك 30 يومًا متتاليًا", "Focus 30 days in a row", 200, 150),
        AchievementDef("EARLY_BIRD", "wb_twilight", "طائر الصباح", "Early Bird", "ابدأ جلسة تركيز قبل الساعة 8 صباحًا", "Start a focus session before 8 AM", 25, 15),
        AchievementDef("HOME", "cottage", "أول بناء", "Home Sweet Home", "ضع أول عنصر في مدينتك", "Place your first city item", 15, 10),
        AchievementDef("STREETS", "route", "شبكة الطرق", "Connected Streets", "ابنِ 4 طرق في مدينتك", "Build 4 road tiles in your city", 25, 20),
        AchievementDef("CITY_10", "location_city", "حيّ نابض", "Living Neighborhood", "ضع 10 عناصر في مدينتك", "Place 10 items in your city", 40, 30),
        AchievementDef("STAGE_3", "account_balance", "بلدة نامية", "Growing Town", "اوصل بمدينتك إلى المرحلة الثالثة", "Grow your city to stage 3", 60, 40),
        AchievementDef("STAGE_5", "emoji_events", "مدينة مزدهرة", "Thriving City", "اوصل بمدينتك إلى المرحلة الخامسة", "Grow your city to stage 5", 150, 100),
        AchievementDef("ARCHITECT", "architecture", "معماري", "Master Architect", "ارفع مبنى إلى أعلى مستوى تطوير", "Upgrade a building to its maximum level", 60, 40),
        AchievementDef("COLLECTOR", "diamond", "مجمّع التحف", "Collector", "اقتنِ 8 أنواع مختلفة من العناصر", "Own 8 different item types", 50, 35)
    )

    private val byId = all.associateBy { it.id }
    fun byId(id: String): AchievementDef? = byId[id]

    fun isMet(def: AchievementDef, stats: AchievementStats): Boolean = when (def.id) {
        "FIRST_STEP" -> stats.completedSessions >= 1
        "FOCUS_60" -> stats.totalFocusSeconds >= 60 * 60
        "FOCUS_300" -> stats.totalFocusSeconds >= 300 * 60
        "FOCUS_1000" -> stats.totalFocusSeconds >= 1000 * 60
        "MARATHON" -> stats.longestSessionMinutes >= 60
        "DEEP_5" -> stats.deepCompleted >= 5
        "STREAK_3" -> stats.longestStreak >= 3
        "STREAK_7" -> stats.longestStreak >= 7
        "STREAK_30" -> stats.longestStreak >= 30
        "EARLY_BIRD" -> stats.earlySessions >= 1
        "HOME" -> stats.placedItems >= 1
        "STREETS" -> stats.roadTiles >= 4
        "CITY_10" -> stats.placedItems >= 10
        "STAGE_3" -> stats.cityLevel >= 4
        "STAGE_5" -> stats.cityLevel >= 8
        "ARCHITECT" -> stats.maxItemLevel >= 5
        "COLLECTOR" -> stats.distinctTypes >= 8
        else -> false
    }

    fun evaluate(stats: AchievementStats, alreadyUnlocked: Set<String>): List<AchievementDef> =
        all.filter { it.id !in alreadyUnlocked && isMet(it, stats) }

    /** Progress toward an achievement as (current, target). */
    fun progress(def: AchievementDef, stats: AchievementStats): Pair<Int, Int> = when (def.id) {
        "FIRST_STEP" -> stats.completedSessions to 1
        "FOCUS_60" -> stats.totalFocusSeconds / 60 to 60
        "FOCUS_300" -> stats.totalFocusSeconds / 60 to 300
        "FOCUS_1000" -> stats.totalFocusSeconds / 60 to 1000
        "MARATHON" -> stats.longestSessionMinutes to 60
        "DEEP_5" -> stats.deepCompleted to 5
        "STREAK_3" -> stats.longestStreak to 3
        "STREAK_7" -> stats.longestStreak to 7
        "STREAK_30" -> stats.longestStreak to 30
        "EARLY_BIRD" -> stats.earlySessions to 1
        "HOME" -> stats.placedItems to 1
        "STREETS" -> stats.roadTiles to 4
        "CITY_10" -> stats.placedItems to 10
        "STAGE_3" -> stats.cityLevel to 4
        "STAGE_5" -> stats.cityLevel to 8
        "ARCHITECT" -> stats.maxItemLevel to 5
        "COLLECTOR" -> stats.distinctTypes to 8
        else -> 0 to 1
    }
}

/** Everything the Focus UI needs, derived from persisted rows. */
data class FocusOverview(
    val profile: FocusProfileEntity,
    val sessions: List<FocusSessionEntity>,
    val cityItems: List<CityItemEntity>,
    val achievements: List<FocusAchievementEntity>,
    val dailyRows: List<DailyFocusRow>,
    val level: LevelProgress,
    val city: CityLevelProgress,
    val cityBreakdown: FocusRewards.CityXpBreakdown,
    val todayKey: String,
    val todaySeconds: Int,
    val todaySessions: Int,
    val todayCoins: Int,
    val completedSessions: Int,
    val partialSessions: Int,
    val totalFocusSeconds: Int,
    val avgSessionMinutes: Int,
    val longestSessionMinutes: Int,
    val weeklySeconds: Int,
    val monthlySeconds: Int,
    val weeklySessions: Int,
    val monthlySessions: Int,
    val unlockedAchievementIds: Set<String>,
    val achievementStats: AchievementStats,
    val placedCount: Int,
    val storedCount: Int
) {
    val coins: Int get() = profile.coins
    val points: Int get() = profile.points
    val currentStreak: Int get() = profile.currentStreak
    val longestStreak: Int get() = profile.longestStreak
    val totalCoinsEarned: Int get() = profile.totalCoinsEarned
    val totalCoinsSpent: Int get() = profile.totalCoinsSpent
    val totalFocusMinutes: Int get() = totalFocusSeconds / 60
    val unlockedCount: Int get() = unlockedAchievementIds.size
    val hasAnySession: Boolean get() = sessions.isNotEmpty()
    fun unlockContext(): UnlockContext = UnlockContext(
        cityLevel = city.level,
        userLevel = level.level,
        totalFocusMinutes = totalFocusMinutes,
        ownedCount = 0
    )
    fun unlockContext(def: CityItemDef): UnlockContext = unlockContext().copy(
        ownedCount = cityItems.count { it.itemId == def.id }
    )
    fun isUnlocked(def: CityItemDef): Boolean = CityUnlocks.isUnlocked(def, unlockContext(def))
    fun lockReason(def: CityItemDef, arabic: Boolean): String? = CityUnlocks.lockReason(def, unlockContext(def), arabic)
    fun ownedCount(itemId: String): Int = cityItems.count { it.itemId == itemId }
    fun storedItems(): List<CityItemEntity> = cityItems.filter { !it.isPlaced }
    fun placedItems(): List<CityItemEntity> = cityItems.filter { it.isPlaced }
    fun dailySecondsFor(dayKey: String): Int = dailyRows.firstOrNull { it.dayKey == dayKey }?.seconds ?: 0
}

object FocusOverviewBuilder {
    fun build(
        profile: FocusProfileEntity?,
        sessions: List<FocusSessionEntity>,
        cityItems: List<CityItemEntity>,
        achievements: List<FocusAchievementEntity>,
        dailyRows: List<DailyFocusRow>,
        now: Long = System.currentTimeMillis(),
        tz: TimeZone = TimeZone.getDefault(),
        lifetime: FocusLifetimeTotals? = null
    ): FocusOverview {
        val safeProfile = profile ?: FocusProfileEntity()
        val todayKey = FocusTime.dayKey(now, tz)
        val completed = sessions.filter { it.status == "COMPLETED" }
        val completedCount = lifetime?.completedSessions ?: completed.size
        val totalSessions = lifetime?.totalSessions ?: sessions.size
        val partialCount = (totalSessions - completedCount).coerceAtLeast(0)
        val totalSeconds = lifetime?.totalFocusedSeconds ?: sessions.sumOf { it.focusedSeconds.coerceAtLeast(0) }
        val plannedSum = lifetime?.completedPlannedMinutes ?: completed.sumOf { it.plannedMinutes }
        val avgMinutes = if (completedCount <= 0) 0 else (plannedSum + completedCount / 2) / completedCount
        val longest = lifetime?.longestCompletedMinutes ?: (completed.maxOfOrNull { it.plannedMinutes } ?: 0)
        val weekKeys = FocusTime.lastDayKeys(todayKey, 7).toSet()
        val monthKeys = FocusTime.lastDayKeys(todayKey, 30).toSet()
        val weeklySessions = sessions.filter { it.dayKey in weekKeys }
        val monthlySessions = sessions.filter { it.dayKey in monthKeys }
        val useDaily = lifetime != null && dailyRows.isNotEmpty()
        val weeklyRows = if (useDaily) dailyRows.filter { it.dayKey in weekKeys } else emptyList()
        val monthlyRows = if (useDaily) dailyRows.filter { it.dayKey in monthKeys } else emptyList()
        val breakdown = FocusRewards.cityXpBreakdown(cityItems, totalSeconds)
        val city = FocusRewards.cityLevelProgress(breakdown.totalXp)
        val todayRows = sessions.filter { it.dayKey == todayKey }
        val level = FocusRewards.levelProgress(safeProfile.points)
        val stats = AchievementStats(
            completedSessions = completedCount,
            totalFocusSeconds = totalSeconds,
            longestSessionMinutes = longest,
            currentStreak = safeProfile.currentStreak,
            longestStreak = safeProfile.longestStreak,
            deepCompleted = lifetime?.deepCompletedSessions ?: completed.count { it.deepFocus },
            earlySessions = lifetime?.earlySessions ?: sessions.count { it.isEarly },
            cityLevel = city.level,
            placedItems = breakdown.placedCount,
            maxItemLevel = breakdown.maxItemLevel,
            distinctTypes = cityItems.distinctBy { it.itemId }.size,
            roadTiles = breakdown.roadTiles
        )
        return FocusOverview(
            profile = safeProfile,
            sessions = sessions,
            cityItems = cityItems,
            achievements = achievements,
            dailyRows = dailyRows,
            level = level,
            city = city,
            cityBreakdown = breakdown,
            todayKey = todayKey,
            todaySeconds = todayRows.sumOf { it.focusedSeconds },
            todaySessions = todayRows.size,
            todayCoins = todayRows.sumOf { it.coinsAwarded },
            completedSessions = completedCount,
            partialSessions = partialCount,
            totalFocusSeconds = totalSeconds,
            avgSessionMinutes = avgMinutes,
            longestSessionMinutes = longest,
            weeklySeconds = if (useDaily) weeklyRows.sumOf { it.seconds } else weeklySessions.sumOf { it.focusedSeconds },
            monthlySeconds = if (useDaily) monthlyRows.sumOf { it.seconds } else monthlySessions.sumOf { it.focusedSeconds },
            weeklySessions = if (useDaily) weeklyRows.sumOf { it.sessions } else weeklySessions.size,
            monthlySessions = if (useDaily) monthlyRows.sumOf { it.sessions } else monthlySessions.size,
            unlockedAchievementIds = achievements.map { it.id }.toSet(),
            achievementStats = stats,
            placedCount = cityItems.count { it.isPlaced },
            storedCount = cityItems.count { !it.isPlaced }
        )
    }
}
