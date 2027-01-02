package com.muslim.app.focus

import com.muslim.app.data.CityItemEntity
import com.muslim.app.data.FocusLifetimeTotals
import com.muslim.app.data.FocusSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusRewardsTest {

    private fun input(
        planned: Int = 25,
        focusedSeconds: Int = planned * 60,
        completed: Boolean = true,
        deep: Boolean = false,
        streak: Int = 0,
        lastDay: String = "",
        today: String = "2026-12-31",
        earnedToday: Int = 0
    ) = SessionRewardInput(
        plannedMinutes = planned,
        focusedSeconds = focusedSeconds,
        completed = completed,
        deepFocus = deep,
        currentStreak = streak,
        lastFocusDay = lastDay,
        todayKey = today,
        coinsEarnedToday = earnedToday
    )

    @Test fun completedSession_rewardsFocusedTimeWithCompletionAndStreakBonus() {
        val reward = FocusRewards.calculate(input())
        assertTrue(reward.valid)
        // 1500s focused => 12 base, completion bonus = 2 + round(7.5) = 10, first-day streak bonus = 2
        assertEquals(12, reward.baseCoins)
        assertEquals(10, reward.completionBonus)
        assertEquals(2, reward.streakBonus)
        assertEquals(24, reward.coins)
        assertEquals(30, reward.points) // 25 planned + 5 for a session of 25+ minutes
        assertEquals(1, reward.newStreak)
        assertTrue(reward.streakIncreased)
        assertFalse(reward.dailyCapApplied)
    }

    @Test fun deepFocus_addsTenPercentOfBaseAndCompletionAndExtraPoints() {
        val normal = FocusRewards.calculate(input(deep = false))
        val deep = FocusRewards.calculate(input(deep = true))
        assertEquals((normal.baseCoins + normal.completionBonus) / 10, deep.deepBonus)
        assertEquals(normal.coins + deep.deepBonus, deep.coins)
        assertEquals(normal.points + 3, deep.points)
    }

    @Test fun completionBonus_scalesWithPlannedMinutes() {
        val short = FocusRewards.calculate(input(planned = 10))
        val long = FocusRewards.calculate(input(planned = 60))
        assertTrue(long.completionBonus > short.completionBonus)
        assertTrue(long.points > short.points)
        // 10 min session: no 25-minute point bonus
        assertEquals(10, short.points)
        // 60 min session: 60 + 5
        assertEquals(65, long.points)
    }

    @Test fun streak_incrementsOnConsecutiveDay_andResetsAfterGap() {
        val continued = FocusRewards.calculate(input(streak = 3, lastDay = "2026-12-30", today = "2026-12-31"))
        assertEquals(4, continued.newStreak)
        assertTrue(continued.streakIncreased)
        assertEquals(5, continued.streakBonus) // 2 + (4 - 1)
        assertEquals(4, continued.newLongestStreak)

        val reset = FocusRewards.calculate(input(streak = 10, lastDay = "2026-12-20", today = "2026-12-31"))
        assertEquals(1, reset.newStreak)
        assertTrue(reset.streakIncreased)
        assertEquals(2, reset.streakBonus)
        assertEquals(10, reset.newLongestStreak) // longest streak is remembered
    }

    @Test fun secondSessionOnSameDay_keepsStreakWithoutExtraStreakBonus() {
        val reward = FocusRewards.calculate(input(streak = 4, lastDay = "2026-12-31", today = "2026-12-31"))
        assertEquals(4, reward.newStreak)
        assertFalse(reward.streakIncreased)
        assertEquals(0, reward.streakBonus)
        assertEquals(reward.baseCoins + reward.completionBonus, reward.coins)
    }

    @Test fun streakBonus_isCappedAtTenCoins() {
        val reward = FocusRewards.calculate(input(streak = 40, lastDay = "2026-12-30", today = "2026-12-31"))
        assertEquals(41, reward.newStreak)
        assertEquals(10, reward.streakBonus) // 2 + min(40, 8)
    }

    @Test fun partialSession_requiresFiveMinutes_andPaysReducedRateWithoutBonuses() {
        val tooShort = FocusRewards.calculate(input(completed = false, focusedSeconds = 299))
        assertFalse(tooShort.valid)
        assertEquals(0, tooShort.coins)

        val tenMinutes = FocusRewards.calculate(input(completed = false, focusedSeconds = 600, streak = 5, lastDay = "2026-12-30"))
        assertTrue(tenMinutes.valid)
        assertEquals(2, tenMinutes.coins) // 600 / 240
        assertEquals(0, tenMinutes.completionBonus)
        assertEquals(0, tenMinutes.streakBonus)
        assertEquals(0, tenMinutes.points)
        assertEquals(5, tenMinutes.newStreak) // partial sessions never change the streak
        assertFalse(tenMinutes.streakIncreased)
    }

    @Test fun partialSession_nearDailyCap_isCappedNotInvalid() {
        val capped = FocusRewards.calculate(input(completed = false, focusedSeconds = 1200, earnedToday = 399))
        assertTrue(capped.valid)
        assertEquals(1, capped.coins)
        assertTrue(capped.dailyCapApplied)

        val full = FocusRewards.calculate(input(completed = false, focusedSeconds = 1200, earnedToday = 400))
        assertTrue(full.valid)
        assertEquals(0, full.coins)
    }

    @Test fun completedSession_dailyCapLimitsCoinsButStillCounts() {
        val reward = FocusRewards.calculate(input(planned = 60, earnedToday = 395))
        assertTrue(reward.valid)
        assertEquals(5, reward.coins)
        assertTrue(reward.dailyCapApplied)
        assertTrue(reward.points > 0)
        assertEquals(1, reward.newStreak)
    }

    @Test fun completedSession_cannotBeShorterThanFiveFocusedMinutes() {
        // A completed 4-minute session is below the 5 minute validity threshold.
        val reward = FocusRewards.calculate(input(planned = 4))
        assertFalse(reward.valid)
        assertEquals(0, reward.coins)
    }

    @Test fun repeatedSessions_neverExceedTheDailyCoinCap() {
        // Even if many sessions finish in one day, session coins are bounded by the daily cap.
        var earned = 0
        var streak = 0
        var lastDay = ""
        var totalPoints = 0
        repeat(30) {
            val reward = FocusRewards.calculate(
                input(planned = 60, deep = true, streak = streak, lastDay = lastDay, today = "2026-12-31", earnedToday = earned)
            )
            earned += reward.coins
            streak = reward.newStreak
            lastDay = "2026-12-31"
            totalPoints += reward.points
        }
        assertEquals(FocusRewards.DAILY_COIN_CAP, earned)
        assertEquals(30 * 68, totalPoints) // 60 + 5 + 3 points per deep hour
    }

    @Test fun levels_progressMonotonicallyWithPoints() {
        assertEquals(0, FocusRewards.pointsForLevel(1))
        assertEquals(100, FocusRewards.pointsForLevel(2))
        assertEquals(300, FocusRewards.pointsForLevel(3))
        assertEquals(1, FocusRewards.levelForPoints(0))
        assertEquals(1, FocusRewards.levelForPoints(99))
        assertEquals(2, FocusRewards.levelForPoints(100))
        assertEquals(2, FocusRewards.levelForPoints(299))
        assertEquals(3, FocusRewards.levelForPoints(300))

        val progress = FocusRewards.levelProgress(250)
        assertEquals(2, progress.level)
        assertEquals(150, progress.intoLevel)
        assertEquals(200, progress.span)
        assertEquals(50, progress.pointsToNext)
        assertEquals(0.75f, progress.fraction, 0.0001f)
    }

    @Test fun cityLevels_followQuadraticThresholdsAndStages() {
        assertEquals(0, FocusRewards.cityXpForLevel(1))
        assertEquals(120, FocusRewards.cityXpForLevel(2))
        assertEquals(360, FocusRewards.cityXpForLevel(3))
        assertEquals(1, FocusRewards.cityLevelForXp(0))
        assertEquals(1, FocusRewards.cityLevelForXp(119))
        assertEquals(2, FocusRewards.cityLevelForXp(120))
        assertEquals(4, FocusRewards.cityLevelForXp(720))

        val level1 = FocusRewards.cityLevelProgress(0)
        assertEquals(1, level1.stage.index)
        assertEquals(2, level1.nextStage?.index)

        val level2 = FocusRewards.cityLevelProgress(120)
        assertEquals(2, level2.level)
        assertEquals(0, level2.intoLevel)
        assertEquals(2, level2.stage.index)

        // Stage thresholds: 1@L1, 2@L2, 3@L4, 4@L6, 5@L8
        assertEquals(1, CityCatalog.stageForCityLevel(1).index)
        assertEquals(2, CityCatalog.stageForCityLevel(2).index)
        assertEquals(2, CityCatalog.stageForCityLevel(3).index)
        assertEquals(3, CityCatalog.stageForCityLevel(4).index)
        assertEquals(4, CityCatalog.stageForCityLevel(6).index)
        assertEquals(5, CityCatalog.stageForCityLevel(8).index)
        assertNull(CityCatalog.nextStage(CityCatalog.stageForCityLevel(8).index))
    }

    @Test fun cityXp_countsLevelsAndRoadConnectedBuildingsBonus() {
        val house = CityCatalog.item("small_house")!!
        val road = CityCatalog.item("road")!!
        val tree = CityCatalog.item("tree")!!
        assertTrue(house.roadBonus)
        assertFalse(tree.roadBonus)

        val items = listOf(
            CityItemEntity(id = 1, itemId = road.id, gridX = 2, gridY = 2, isPlaced = true),
            CityItemEntity(id = 2, itemId = house.id, gridX = 2, gridY = 3, level = 2, isPlaced = true),
            CityItemEntity(id = 3, itemId = tree.id, gridX = 6, gridY = 6, isPlaced = true),
            CityItemEntity(id = 4, itemId = house.id, gridX = 0, gridY = 0, isPlaced = false) // stored: ignored
        )
        val breakdown = FocusRewards.cityXpBreakdown(items)
        // base = road 5 + house 35*2 + tree 8 = 83, connection bonus = 35/2 = 17
        assertEquals(83, breakdown.baseXp)
        assertEquals(17, breakdown.connectionBonus)
        assertEquals(100, breakdown.totalXp)
        assertEquals(3, breakdown.placedCount)
        assertEquals(1, breakdown.connectedBuildings)
        assertEquals(1, breakdown.roadTiles)
        assertEquals(3, breakdown.distinctTypes)
        assertEquals(2, breakdown.maxItemLevel)
        assertEquals(100, FocusRewards.cityXp(items))
    }

    @Test fun focusTimeAloneContributesToCityXp() {
        val tree = CityCatalog.item("tree")!!
        val items = listOf(CityItemEntity(id = 1, itemId = tree.id, gridX = 1, gridY = 1, isPlaced = true))
        val withoutFocus = FocusRewards.cityXpBreakdown(items, focusSeconds = 0)
        assertEquals(0, withoutFocus.focusXp)
        assertEquals(tree.xp, withoutFocus.totalXp)
        assertEquals(withoutFocus.totalXp, FocusRewards.cityXp(items))

        // 60 focused minutes -> 3600 / 180 = 20 city XP directly from focus.
        val withFocus = FocusRewards.cityXpBreakdown(items, focusSeconds = 3600)
        assertEquals(20, withFocus.focusXp)
        assertEquals(tree.xp + 20, withFocus.totalXp)
        // Partial minutes never round up into free XP.
        assertEquals(19, FocusRewards.focusCityXp(3599))
        assertEquals(0, FocusRewards.focusCityXp(-50))

        // Overview builder derives the same direct focus XP from recorded sessions.
        val sessions = listOf(
            FocusSessionEntity(
                id = 1, durationMinutes = 25, completedAt = 1_700_000_000_000,
                plannedMinutes = 25, focusedSeconds = 1500, status = "COMPLETED",
                coinsAwarded = 15, pointsAwarded = 30, dayKey = "2023-11-14"
            ),
            FocusSessionEntity(
                id = 2, durationMinutes = 30, completedAt = 1_700_000_100_000,
                plannedMinutes = 30, focusedSeconds = 2100, status = "PARTIAL",
                coinsAwarded = 8, pointsAwarded = 0, dayKey = "2023-11-14"
            )
        )
        val overview = FocusOverviewBuilder.build(
            profile = null,
            sessions = sessions,
            cityItems = items,
            achievements = emptyList(),
            dailyRows = emptyList(),
            now = 1_700_000_200_000
        )
        val expectedFocusXp = (1500 + 2100) / FocusRewards.FOCUS_SECONDS_PER_CITY_XP
        assertEquals(expectedFocusXp, overview.cityBreakdown.focusXp)
        assertEquals(tree.xp + expectedFocusXp, overview.cityBreakdown.totalXp)
        assertEquals(tree.xp + expectedFocusXp, overview.city.xp)
    }

    @Test fun overviewBuilder_usesLifetimeTotalsInsteadOfOnlyLoadedRecentSessions() {
        // Only one recent session is loaded for display, but lifetime totals cover 500 sessions.
        val recent = listOf(
            FocusSessionEntity(
                id = 1, durationMinutes = 25, completedAt = 1_700_000_000_000,
                plannedMinutes = 25, focusedSeconds = 1500, status = "COMPLETED",
                coinsAwarded = 15, pointsAwarded = 30, dayKey = "2023-11-14"
            )
        )
        val lifetime = FocusLifetimeTotals(
            totalSessions = 500,
            completedSessions = 480,
            totalFocusedSeconds = 500 * 1500,
            completedPlannedMinutes = 480 * 25,
            longestCompletedMinutes = 90,
            deepCompletedSessions = 120,
            earlySessions = 40
        )
        val overview = FocusOverviewBuilder.build(
            profile = null,
            sessions = recent,
            cityItems = emptyList(),
            achievements = emptyList(),
            dailyRows = emptyList(),
            now = 1_700_000_200_000,
            lifetime = lifetime
        )
        assertEquals(480, overview.completedSessions)
        assertEquals(20, overview.partialSessions)
        assertEquals(750_000, overview.totalFocusSeconds)
        assertEquals(25, overview.avgSessionMinutes)
        assertEquals(90, overview.longestSessionMinutes)
        assertEquals(120, overview.achievementStats.deepCompleted)
        assertEquals(40, overview.achievementStats.earlySessions)
        // Direct city growth is based on all 750,000 focused seconds, not just the recent row.
        assertEquals(750_000 / FocusRewards.FOCUS_SECONDS_PER_CITY_XP, overview.cityBreakdown.focusXp)
        assertEquals(750_000 / FocusRewards.FOCUS_SECONDS_PER_CITY_XP, overview.city.xp)
        assertEquals(750_000 / FocusRewards.FOCUS_SECONDS_PER_CITY_XP, FocusRewards.cityXp(emptyList(), lifetime.totalFocusedSeconds))
    }

    @Test fun hasAdjacentRoad_onlyConsidersPlacedRoads() {
        val road = CityItemEntity(itemId = "road", gridX = 1, gridY = 1, isPlaced = true)
        assertTrue(FocusRewards.hasAdjacentRoad(2, 1, listOf(road)))
        assertTrue(FocusRewards.hasAdjacentRoad(1, 2, listOf(road)))
        assertFalse(FocusRewards.hasAdjacentRoad(2, 2, listOf(road)))
        assertFalse(FocusRewards.hasAdjacentRoad(2, 1, listOf(road.copy(isPlaced = false))))
    }

    @Test fun upgradeCost_growsWithLevelAndRoundsToFive() {
        val house = CityCatalog.item("small_house")!!
        assertEquals(4, house.maxLevel)
        val c1 = FocusRewards.upgradeCost(house, 1)
        val c2 = FocusRewards.upgradeCost(house, 2)
        val c3 = FocusRewards.upgradeCost(house, 3)
        assertEquals(0, c1 % 5)
        assertEquals(0, c2 % 5)
        assertEquals(0, c3 % 5)
        assertTrue(c1 >= 15)
        assertTrue(c2 > c1)
        assertTrue(c3 > c2)
        assertEquals(0, FocusRewards.upgradeCost(house, house.maxLevel)) // already max level
        val tree = CityCatalog.item("tree")!!
        assertEquals(0, FocusRewards.upgradeCost(tree, 1)) // not upgradeable
    }

    @Test fun placement_rulesRespectBoundsOccupancyAndIgnoreId() {
        val a = CityItemEntity(id = 1, itemId = "tree", gridX = 3, gridY = 3, isPlaced = true)
        val stored = CityItemEntity(id = 2, itemId = "tree", gridX = 4, gridY = 4, isPlaced = false)
        val items = listOf(a, stored)
        assertFalse(FocusRewards.canPlaceAt(items, 3, 3))
        assertTrue(FocusRewards.canPlaceAt(items, 3, 3, ignoreId = 1)) // moving an item onto its own tile
        assertTrue(FocusRewards.canPlaceAt(items, 4, 4)) // stored item's old coordinates are free
        assertFalse(FocusRewards.canPlaceAt(items, -1, 0))
        assertFalse(FocusRewards.canPlaceAt(items, 8, 0))
        assertTrue(FocusRewards.canPlaceAt(items, 7, 7))

        val free = FocusRewards.nextFreeTile(listOf(a))
        assertNotNull(free)
        assertTrue(free != (3 to 3))
    }

    @Test fun cityCapacity_allows48PlacedItemsOn8x8Grid() {
        assertEquals(8, CityCatalog.GRID_SIZE)
        assertEquals(48, CityCatalog.MAX_PLACED_ITEMS)
        val items = mutableListOf<CityItemEntity>()
        var id = 1L
        for (y in 0 until 8) for (x in 0 until 6) {
            items += CityItemEntity(id = id++, itemId = "road", gridX = x, gridY = y, isPlaced = true)
        }
        assertEquals(CityCatalog.MAX_PLACED_ITEMS, items.count { it.isPlaced })
        assertTrue(FocusRewards.canPlaceAt(items, 6, 0))
        assertFalse(FocusRewards.canPlaceAt(items, 5, 7))
    }

    @Test fun catalog_isWellFormedAndEveryCategoryHasItems() {
        val items = CityCatalog.items
        assertEquals(39, items.size)
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertEquals(7, CityCatalog.categories.size)
        CityCatalog.categories.forEach { category ->
            assertTrue("Category ${category.key} should have items", CityCatalog.itemsIn(category).isNotEmpty())
        }
        val visuals = items.map { it.visual }.toSet()
        assertEquals("Every catalog item should have its own artwork", items.size, visuals.size)
        items.forEach { def ->
            assertTrue(def.price > 0)
            assertTrue(def.xp > 0)
            assertTrue(def.nameAr.isNotBlank() && def.nameEn.isNotBlank())
            assertTrue(def.descAr.isNotBlank() && def.descEn.isNotBlank())
            assertTrue(def.requiredStage in 1..5)
            assertTrue(def.maxLevel >= 1)
            assertTrue(def.heightTiles > 0f)
        }
    }

    @Test fun economy_firstItemIsAffordableAfterOneShortSession_andFirstHouseWithinFirstDay() {
        val cheapest = CityCatalog.items.minByOrNull { it.price }!!
        val houseDef = CityCatalog.item("small_house")!!

        // One standard 25-minute session on a fresh account.
        val firstSession = FocusRewards.calculate(input(planned = 25))
        assertTrue("Cheapest item (${cheapest.id}) must be affordable after one session", firstSession.coins >= cheapest.price)

        // Even a single 10-minute session unlocks the cheapest starter item.
        val shortSession = FocusRewards.calculate(input(planned = 10))
        assertTrue(shortSession.coins >= CityCatalog.item("bush")!!.price)

        // Simulate the first day: three 25-minute sessions with breaks between them.
        var coins = 0
        var streak = 0
        var lastDay = ""
        val today = "2026-12-31"
        repeat(3) {
            val r = FocusRewards.calculate(
                input(planned = 25, streak = streak, lastDay = lastDay, today = today, earnedToday = coins)
            )
            coins += r.coins
            streak = r.newStreak
            lastDay = today
        }
        assertTrue("First house (${houseDef.price}) must be affordable within the first day (earned $coins)", coins >= houseDef.price)
        // The economy should not be trivially inflated either: one session must not buy a house.
        assertTrue(firstSession.coins < houseDef.price)
    }

    @Test fun catalog_unlockRulesExplainRequirementsAndStarterItemsAreOpen() {
        val stageOne = UnlockContext(cityLevel = 1, userLevel = 1, totalFocusMinutes = 0, ownedCount = 0)
        CityCatalog.starterIds.forEach { id ->
            val def = CityCatalog.item(id)
            assertNotNull(def)
            assertNull("Starter item $id should be available at the beginning", CityUnlocks.lockReason(def!!, stageOne, false))
        }
        val fountain = CityCatalog.item("fountain")!!
        val fountainLock = CityUnlocks.lockReason(fountain, stageOne, false)
        assertNotNull(fountainLock)
        assertTrue(fountainLock!!.contains("level", ignoreCase = true))

        val premiumLockAr = CityUnlocks.lockReason(fountain, stageOne, true)
        assertNotNull(premiumLockAr)
        assertFalse(premiumLockAr == fountainLock)

        val tooMany = UnlockContext(cityLevel = 8, userLevel = 20, totalFocusMinutes = 100_000, ownedCount = 1)
        val maxOne = CityCatalog.items.first { it.maxOwned == 1 }!!
        assertNotNull(CityUnlocks.lockReason(maxOne, tooMany.copy(ownedCount = 1), false))
        assertNull(CityUnlocks.lockReason(maxOne, tooMany.copy(ownedCount = 0), false))

        val shortFocus = UnlockContext(cityLevel = 8, userLevel = 20, totalFocusMinutes = 10, ownedCount = 0)
        val gatedByFocus = CityCatalog.items.first { it.requiredFocusMinutes > 0 }
        assertNotNull(CityUnlocks.lockReason(gatedByFocus, shortFocus, false))

        val lowLevel = UnlockContext(cityLevel = 8, userLevel = 1, totalFocusMinutes = 100_000, ownedCount = 0)
        val gatedByUserLevel = CityCatalog.items.first { it.requiredLevel > 5 }
        assertNotNull(CityUnlocks.lockReason(gatedByUserLevel, lowLevel, false))
    }

    @Test fun catalog_stageGatesFollowStageLevelsNotRawStageIndex() {
        // fountain requires stage 3, which begins at city level 4 (not city level 3).
        val fountain = CityCatalog.item("fountain")!!
        val atLevel3 = UnlockContext(cityLevel = 3, userLevel = 99, totalFocusMinutes = 100_000, ownedCount = 0)
        val atLevel4 = atLevel3.copy(cityLevel = 4)
        assertNotNull(CityUnlocks.lockReason(fountain, atLevel3, false))
        assertNull(CityUnlocks.lockReason(fountain, atLevel4, false))

        // stage 5 items unlock at city level 8, not level 5.
        val stage5Item = CityCatalog.items.first { it.requiredStage == 5 }
        assertNotNull(CityUnlocks.lockReason(stage5Item, UnlockContext(cityLevel = 7, userLevel = 99, totalFocusMinutes = 100_000, ownedCount = 0), false))
        assertNull(CityUnlocks.lockReason(stage5Item, UnlockContext(cityLevel = 8, userLevel = 99, totalFocusMinutes = 100_000, ownedCount = 0), false))

        // The reason message names the exact level so UI copy and behaviour agree.
        val reason = CityUnlocks.lockReason(fountain, atLevel3, false)!!
        assertTrue(reason.contains("level 4"))
    }

    @Test fun focusTime_dayKeysAndNextDayHelpers() {
        assertEquals("2027-01-01", FocusTime.addDays("2026-12-31", 1))
        assertEquals("2026-12-30", FocusTime.addDays("2026-12-31", -1))
        assertTrue(FocusTime.isNextDay("2026-12-31", "2027-01-01"))
        assertFalse(FocusTime.isNextDay("2026-12-31", "2026-12-31"))
        assertFalse(FocusTime.isNextDay("", "2026-12-31"))
        val week = FocusTime.lastDayKeys("2026-12-31", 7)
        assertEquals(7, week.size)
        assertEquals("2026-12-25", week.first())
        assertEquals("2026-12-31", week.last())
        val month = FocusTime.lastDayKeys("2026-03-01", 30)
        assertEquals(30, month.size)
        assertEquals("2026-01-31", month.first())
        assertNotNull(FocusTime.epochDay("2026-12-31"))
        assertNull(FocusTime.epochDay("bad-key"))
    }
}
