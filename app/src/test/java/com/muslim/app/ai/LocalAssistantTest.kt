package com.muslim.app.ai

import com.muslim.app.data.PlannerValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class LocalAssistantTest {
    // Wednesday 30 December 2026, 10:00 local time.
    private val now: Long = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 30, 10, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun at(dayOffset: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test fun normalizesArabicDigitsAndDiacritics() {
        assertEquals("مهمه 123", LocalAssistant.normalize("  مَهَمَّةٌ ١٢٣؟ "))
        assertEquals("انا", LocalAssistant.normalize("أنا"))
    }

    @Test fun parsesArabicAddTaskWithTomorrowAndEveningTime() {
        val intent = LocalAssistant.parse("ضيف مهمة مذاكرة الفيزياء بكرة الساعة 5", now)
        assertTrue(intent is AssistantIntent.AddTask)
        intent as AssistantIntent.AddTask
        assertEquals("مذاكره الفيزياء", intent.title)
        assertEquals(at(1, 17), intent.dueAt)
    }

    @Test fun parsesEnglishAddTaskWithPmTime() {
        val intent = LocalAssistant.parse("Add task study physics tomorrow at 5pm", now)
        assertTrue(intent is AssistantIntent.AddTask)
        intent as AssistantIntent.AddTask
        assertEquals("study physics", intent.title)
        assertEquals(at(1, 17), intent.dueAt)
    }

    @Test fun parsesCompleteAndDeleteTaskCommands() {
        val complete = LocalAssistant.parse("خلصت مهمة مذاكرة الفيزياء", now) as AssistantIntent.CompleteTask
        assertEquals("مذاكره الفيزياء", complete.query)
        val delete = LocalAssistant.parse("delete task study physics", now) as AssistantIntent.DeleteTask
        assertEquals("study physics", delete.query)
        val deleteImplicit = LocalAssistant.parse("احذف المهمة دي", now) as AssistantIntent.DeleteTask
        assertNull(deleteImplicit.query)
    }

    @Test fun parsesTopPrioritiesWithCountAndTodayRange() {
        val intent = LocalAssistant.parse("إيه أهم 3 حاجات لازم أعملها النهارده؟", now)
        assertTrue(intent is AssistantIntent.TopPriorities)
        intent as AssistantIntent.TopPriorities
        assertEquals(3, intent.count)
        assertEquals(at(0, 0), intent.dayStart)
        assertEquals(at(1, 0), intent.dayEnd)
    }

    @Test fun parsesPlanDayWeeklyReviewAndOverdue() {
        val plan = LocalAssistant.parse("نظملي يومي", now) as AssistantIntent.PlanDay
        assertEquals(at(0, 0), plan.dayStart)
        assertEquals(at(1, 0), plan.dayEnd)
        assertEquals(0, plan.dayOffset)
        assertEquals(AssistantIntent.WeeklyReview, LocalAssistant.parse("راجع معايا إنجاز الأسبوع", now))
        assertEquals(AssistantIntent.WeeklyReview, LocalAssistant.parse("weekly review", now))
        assertEquals(AssistantIntent.OverdueTasks, LocalAssistant.parse("المهام المتأخرة", now))
        assertEquals(AssistantIntent.OverdueTasks, LocalAssistant.parse("show overdue tasks", now))
    }

    @Test fun parsesArabicAndEnglishNotes() {
        val arabic = LocalAssistant.parse("اكتب ملاحظة: فكرة جديدة", now) as AssistantIntent.AddNote
        assertEquals("فكره جديده", arabic.content)
        val english = LocalAssistant.parse("add note: buy milk and bread", now) as AssistantIntent.AddNote
        assertEquals("buy milk and bread", english.content)
    }

    @Test fun parsesNoteSearch() {
        val english = LocalAssistant.parse("search notes for physics", now) as AssistantIntent.SearchNotes
        assertEquals("physics", english.query)
        val arabic = LocalAssistant.parse("ابحث في الملاحظات عن الفيزياء", now) as AssistantIntent.SearchNotes
        assertEquals("الفيزياء", arabic.query)
    }

    @Test fun parsesProjectsAndEvents() {
        val project = LocalAssistant.parse("اعمل مشروع جديد لتنظيم المذاكرة", now) as AssistantIntent.AddProject
        assertEquals("تنظيم المذاكره", project.title)
        val englishProject = LocalAssistant.parse("Create project study plan", now) as AssistantIntent.AddProject
        assertEquals("study plan", englishProject.title)
        val event = LocalAssistant.parse("ضيف موعد اجتماع بكرة الساعة 3 العصر", now) as AssistantIntent.AddEvent
        assertEquals("اجتماع", event.title)
        assertEquals(at(1, 15), event.startsAt)
    }

    @Test fun parsesSummaryHelpAndUnknown() {
        assertEquals(AssistantIntent.DailySummary, LocalAssistant.parse("لخص يومي", now))
        assertEquals(AssistantIntent.DailySummary, LocalAssistant.parse("summarize my day", now))
        assertEquals(AssistantIntent.Help, LocalAssistant.parse("help", now))
        assertEquals(AssistantIntent.Help, LocalAssistant.parse("بتعمل ايه", now))
        assertEquals(AssistantIntent.Unknown, LocalAssistant.parse("tell me a joke", now))
        assertEquals(AssistantIntent.Unknown, LocalAssistant.parse("   ", now))
    }

    @Test fun taskMatcherPrefersBestNormalizedMatch() {
        val tasks = listOf(
            com.muslim.app.data.TaskEntity(id = 1, title = "مذاكرة الفيزياء"),
            com.muslim.app.data.TaskEntity(id = 2, title = "شراء الخضار"),
            com.muslim.app.data.TaskEntity(id = 3, title = "Study physics chapter 2")
        )
        assertEquals(1L, AssistantTaskMatcher.findBest(tasks, "الفيزيا", null)?.id)
        assertEquals(3L, AssistantTaskMatcher.findBest(tasks, "physics", null)?.id)
        assertEquals(2L, AssistantTaskMatcher.findBest(tasks, null, 2L)?.id)
        assertNull(AssistantTaskMatcher.findBest(tasks, null, 99L))
        assertNull(AssistantTaskMatcher.findBest(tasks, "zzz", null))
    }

    @Test fun parsedDateTimeRoundTripsThroughPlannerFormat() {
        val intent = LocalAssistant.parse("اضف مهمة مراجعة التقرير غدا الساعة 9 الصبح", now) as AssistantIntent.AddTask
        assertEquals(at(1, 9), intent.dueAt)
        val formatted = PlannerValidation.formatDateTime(intent.dueAt!!)
        assertEquals(intent.dueAt, PlannerValidation.parseDateTime(formatted))
    }
}
