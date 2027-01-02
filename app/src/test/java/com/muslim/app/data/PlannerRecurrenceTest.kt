package com.muslim.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PlannerRecurrenceTest {
    private fun millis(year: Int, month: Int, day: Int, hour: Int = 9, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            set(year, month, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test fun expandsDailyAndWeeklyRecurrencesWithinRange() {
        val start = millis(2027, Calendar.JANUARY, 4, 9)
        val daily = PlannerEventEntity(id = 1, title = "Standup", startsAt = start, recurrence = "DAILY")
        val end = millis(2027, Calendar.JANUARY, 8, 0)
        assertEquals(4, PlannerValidation.occurrencesBetween(daily, start, end).size)

        val weekly = PlannerEventEntity(id = 2, title = "Review", startsAt = start, recurrence = "WEEKLY")
        val rangeEnd = millis(2027, Calendar.JANUARY, 25, 0)
        assertEquals(3, PlannerValidation.occurrencesBetween(weekly, start, rangeEnd).size)

        val once = PlannerEventEntity(id = 3, title = "One-off", startsAt = start, recurrence = "NONE")
        assertEquals(listOf(start), PlannerValidation.occurrencesBetween(once, start, end))
        assertTrue(PlannerValidation.occurrencesBetween(once, end, end + 86_400_000L).isEmpty())
    }

    @Test fun recurrenceAlignmentWorksWhenEventStartedBeforeRange() {
        val start = millis(2027, Calendar.JANUARY, 1, 9)
        val daily = PlannerEventEntity(id = 1, title = "Habit", startsAt = start, recurrence = "DAILY")
        val rangeStart = millis(2027, Calendar.JANUARY, 10, 0)
        val rangeEnd = millis(2027, Calendar.JANUARY, 13, 0)
        val occurrences = PlannerValidation.occurrencesBetween(daily, rangeStart, rangeEnd)
        assertEquals(3, occurrences.size)
        assertTrue(occurrences.all { it in rangeStart until rangeEnd })
    }

    @Test fun conflictCountDetectsOverlapsAndIgnoresSelf() {
        val base = millis(2027, Calendar.JANUARY, 10, 10)
        val events = listOf(
            PlannerEventEntity(id = 1, title = "Meeting", startsAt = base, endsAt = base + 60 * 60_000L),
            PlannerEventEntity(id = 2, title = "Call", startsAt = base + 30 * 60_000L, endsAt = base + 90 * 60_000L),
            PlannerEventEntity(id = 3, title = "Later", startsAt = base + 120 * 60_000L, endsAt = base + 180 * 60_000L)
        )
        assertEquals(2, PlannerValidation.conflictCount(events, base, base + 60 * 60_000L))
        assertEquals(1, PlannerValidation.conflictCount(events, base, base + 60 * 60_000L, ignoreId = 2))
        assertEquals(0, PlannerValidation.conflictCount(events, base + 90 * 60_000L, base + 110 * 60_000L))
        assertTrue(PlannerValidation.overlaps(0, 10, 9, 20))
        assertFalse(PlannerValidation.overlaps(0, 10, 10, 20))
    }

    @Test fun recurringEventConflictsAreDetected() {
        val dayOne = millis(2027, Calendar.JANUARY, 4, 9)
        val weekly = PlannerEventEntity(id = 1, title = "Class", startsAt = dayOne, endsAt = dayOne + 60 * 60_000L, recurrence = "WEEKLY")
        val nextWeek = dayOne + 7 * 24 * 60 * 60_000L
        assertEquals(1, PlannerValidation.conflictCount(listOf(weekly), nextWeek + 10 * 60_000L, nextWeek + 50 * 60_000L))
        assertEquals(0, PlannerValidation.conflictCount(listOf(weekly), nextWeek + 2 * 60 * 60_000L, nextWeek + 3 * 60 * 60_000L))
    }

    @Test fun habitStreakCountsConsecutiveDaysAndForgivesToday() {
        val now = Calendar.getInstance().apply {
            set(2027, Calendar.JANUARY, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val checkIns = listOf(
            HabitCheckInEntity(id = 1, habitId = 1, dateKey = "2027-01-10"),
            HabitCheckInEntity(id = 2, habitId = 1, dateKey = "2027-01-09"),
            HabitCheckInEntity(id = 3, habitId = 1, dateKey = "2027-01-08"),
            HabitCheckInEntity(id = 4, habitId = 1, dateKey = "2027-01-06"),
            HabitCheckInEntity(id = 5, habitId = 2, dateKey = "2027-01-10")
        )
        assertEquals(3, habitStreak(checkIns, habitId = 1, now = now))
        // If today is not checked yet, the streak still counts up to yesterday.
        val withoutToday = checkIns.filter { it.dateKey != "2027-01-10" }
        assertEquals(2, habitStreak(withoutToday, habitId = 1, now = now))
        assertEquals(1, habitStreak(checkIns, habitId = 2, now = now))
        assertEquals(0, habitStreak(checkIns, habitId = 3, now = now))
    }

    @Test fun cleaningHelpersNormalizeUserInput() {
        assertEquals("NONE", PlannerValidation.cleanRecurrence("HOURLY"))
        assertEquals("WEEKLY", PlannerValidation.cleanRecurrence("WEEKLY"))
        assertEquals("ACTIVE", PlannerValidation.cleanProjectStatus("WEIRD"))
        assertEquals("GENERAL", PlannerValidation.cleanCategory("   "))
        assertEquals("study, physics", PlannerValidation.cleanTags(" #study, physics ، study "))
        assertEquals("2027-01-05 14:30", PlannerValidation.formatDateTime(PlannerValidation.parseDateTime("2027-01-05 14:30")!!))
    }
}
