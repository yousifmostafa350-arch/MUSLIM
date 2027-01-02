package com.muslim.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardProgressTest {
    @Test fun calculatesTaskHabitPrayerAndQuranProgress() {
        val result = DashboardProgress.calculate(
            tasks = listOf(
                TaskEntity(id=1, title="Read", isCompleted=true),
                TaskEntity(id=2, title="Write", isCompleted=false)
            ),
            habits = listOf(HabitEntity(id=1, title="Walk", weeklyTarget=5)),
            checkIns = listOf(
                HabitCheckInEntity(id=1, habitId=1, dateKey="2026-12-28"),
                HabitCheckInEntity(id=2, habitId=1, dateKey="2026-12-29")
            ),
            focusSessions = 3,
            focusMinutes = 75,
            islamicDays = listOf(
                IslamicDailyLogEntity(dateKey="2026-12-28", fajr=true, dhuhr=true, quranPages=4),
                IslamicDailyLogEntity(dateKey="2026-12-29", asr=true, maghrib=true, isha=true, quranPages=3)
            ),
            daysElapsedThisWeek = 2
        )

        assertEquals(1, result.completedTasks)
        assertEquals(2, result.totalTasks)
        assertEquals(2, result.completedHabitDays)
        assertEquals(5, result.targetHabitDays)
        assertEquals(3, result.focusSessions)
        assertEquals(75, result.focusMinutes)
        assertEquals(5, result.completedPrayers)
        assertEquals(10, result.prayerTarget)
        assertEquals(7, result.quranPages)
        assertEquals(0.5f, result.taskRatio, 0.001f)
        assertEquals(0.4f, result.habitRatio, 0.001f)
        assertEquals(0.5f, result.prayerRatio, 0.001f)
    }

    @Test fun emptyProgressHasSafeZeroRatiosAndClampsNegativeValues() {
        val result = DashboardProgress.calculate(
            tasks = emptyList(),
            habits = emptyList(),
            checkIns = emptyList(),
            focusSessions = -1,
            focusMinutes = -5,
            islamicDays = emptyList(),
            daysElapsedThisWeek = 0
        )

        assertEquals(0f, result.taskRatio, 0.001f)
        assertEquals(0f, result.habitRatio, 0.001f)
        assertEquals(0f, result.prayerRatio, 0.001f)
        assertEquals(0, result.focusSessions)
        assertEquals(0, result.focusMinutes)
    }
}
