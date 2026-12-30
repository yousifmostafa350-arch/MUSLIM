package com.muslim.app.data

data class DashboardProgress(
    val completedTasks: Int,
    val totalTasks: Int,
    val completedHabitDays: Int,
    val targetHabitDays: Int,
    val focusSessions: Int,
    val focusMinutes: Int,
    val completedPrayers: Int,
    val prayerTarget: Int,
    val quranPages: Int
) {
    val taskRatio: Float get() = ratio(completedTasks, totalTasks)
    val habitRatio: Float get() = ratio(completedHabitDays, targetHabitDays)
    val prayerRatio: Float get() = ratio(completedPrayers, prayerTarget)

    companion object {
        private fun ratio(done: Int, target: Int): Float =
            if (target <= 0) 0f else (done.toFloat() / target).coerceIn(0f, 1f)

        fun calculate(
            tasks: List<TaskEntity>,
            habits: List<HabitEntity>,
            checkIns: List<HabitCheckInEntity>,
            focusSessions: Int,
            focusMinutes: Int,
            islamicDays: List<IslamicDailyLogEntity>,
            daysElapsedThisWeek: Int
        ): DashboardProgress {
            val completedPrayers = islamicDays.sumOf { day ->
                listOf(day.fajr, day.dhuhr, day.asr, day.maghrib, day.isha).count { it }
            }
            return DashboardProgress(
                completedTasks = tasks.count { it.isCompleted },
                totalTasks = tasks.size,
                completedHabitDays = checkIns.size,
                targetHabitDays = habits.sumOf { it.weeklyTarget.coerceIn(1, 7) },
                focusSessions = focusSessions.coerceAtLeast(0),
                focusMinutes = focusMinutes.coerceAtLeast(0),
                completedPrayers = completedPrayers,
                prayerTarget = daysElapsedThisWeek.coerceIn(0, 7) * 5,
                quranPages = islamicDays.sumOf { it.quranPages.coerceAtLeast(0) }
            )
        }
    }
}
