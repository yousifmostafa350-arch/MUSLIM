package com.muslim.app.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {
    @Test fun parsesQuietTimesAndFallsBackOnInvalidValues() {
        assertEquals(22 * 60, NotificationPolicy.parseMinutes("22:00", 0))
        assertEquals(7 * 60 + 5, NotificationPolicy.parseMinutes("7:05", 0))
        assertEquals(90, NotificationPolicy.parseMinutes("nonsense", 90))
        assertEquals(90, NotificationPolicy.parseMinutes("25:00", 90))
    }

    @Test fun quietWindowCrossesMidnight() {
        // 22:00 → 07:00
        assertTrue(NotificationPolicy.inQuietHours(22 * 60, 22 * 60, 7 * 60))
        assertTrue(NotificationPolicy.inQuietHours(23 * 60 + 59, 22 * 60, 7 * 60))
        assertTrue(NotificationPolicy.inQuietHours(0, 22 * 60, 7 * 60))
        assertTrue(NotificationPolicy.inQuietHours(6 * 60 + 59, 22 * 60, 7 * 60))
        assertFalse(NotificationPolicy.inQuietHours(7 * 60, 22 * 60, 7 * 60))
        assertFalse(NotificationPolicy.inQuietHours(12 * 60, 22 * 60, 7 * 60))
        assertFalse(NotificationPolicy.inQuietHours(21 * 60 + 59, 22 * 60, 7 * 60))
    }

    @Test fun quietWindowWithinSameDayAndEmptyWindow() {
        // 09:00 → 17:00
        assertTrue(NotificationPolicy.inQuietHours(9 * 60, 9 * 60, 17 * 60))
        assertTrue(NotificationPolicy.inQuietHours(16 * 60 + 59, 9 * 60, 17 * 60))
        assertFalse(NotificationPolicy.inQuietHours(17 * 60, 9 * 60, 17 * 60))
        assertFalse(NotificationPolicy.inQuietHours(8 * 60 + 59, 9 * 60, 17 * 60))
        assertFalse(NotificationPolicy.inQuietHours(12 * 60, 60, 60))
    }

    @Test fun prayerNotificationsBypassQuietHoursButRespectTypeToggleLogic() {
        val quiet = NotificationPrefs(quietHoursEnabled = true, quietStartMinute = 22 * 60, quietEndMinute = 7 * 60)
        val decision = NotificationPolicy.decide(NotificationPolicy.TYPE_PRAYER, quiet, nowMinute = 2 * 60)
        assertTrue(decision.deliver)
        assertEquals("ok", decision.reason)
    }

    @Test fun quietHoursSuppressOtherTypes() {
        val quiet = NotificationPrefs(quietHoursEnabled = true, quietStartMinute = 22 * 60, quietEndMinute = 7 * 60)
        for (type in listOf(
            NotificationPolicy.TYPE_TASK,
            NotificationPolicy.TYPE_FOCUS,
            NotificationPolicy.TYPE_AUTOMATION,
            NotificationPolicy.TYPE_HABIT,
            NotificationPolicy.TYPE_CALENDAR
        )) {
            val decision = NotificationPolicy.decide(type, quiet, nowMinute = 23 * 60)
            assertFalse(decision.deliver)
            assertEquals("quiet_hours", decision.reason)
            assertTrue(NotificationPolicy.decide(type, quiet, nowMinute = 12 * 60).deliver)
        }
    }

    @Test fun perTypeTogglesDisableDelivery() {
        val prefs = NotificationPrefs(
            taskEnabled = false, focusEnabled = false, automationEnabled = false, habitEnabled = false,
            quietHoursEnabled = false
        )
        assertEquals("disabled", NotificationPolicy.decide(NotificationPolicy.TYPE_TASK, prefs, 600).reason)
        assertEquals("disabled", NotificationPolicy.decide(NotificationPolicy.TYPE_CALENDAR, prefs, 600).reason)
        assertEquals("disabled", NotificationPolicy.decide(NotificationPolicy.TYPE_FOCUS, prefs, 600).reason)
        assertEquals("disabled", NotificationPolicy.decide(NotificationPolicy.TYPE_AUTOMATION, prefs, 600).reason)
        assertEquals("disabled", NotificationPolicy.decide(NotificationPolicy.TYPE_HABIT, prefs, 600).reason)
        assertTrue(NotificationPolicy.decide(NotificationPolicy.TYPE_PRAYER, prefs, 600).deliver)
        assertTrue(NotificationPolicy.decide(NotificationPolicy.TYPE_COMMUNICATION, prefs, 600).deliver)
    }
}
