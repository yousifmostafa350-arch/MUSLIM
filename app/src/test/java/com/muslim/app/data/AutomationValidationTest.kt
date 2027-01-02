package com.muslim.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomationValidationTest {
    @Test fun nameMustBePresentAndIsTrimmedToLimit() {
        assertNull(AutomationValidation.validName("   "))
        assertEquals("Morning review", AutomationValidation.validName("  Morning review  "))
        assertEquals(80, AutomationValidation.validName("x".repeat(200))!!.length)
    }

    @Test fun timeValidationAccepts24HourClockOnly() {
        assertNotNull(AutomationValidation.validTime("08:30"))
        assertNotNull(AutomationValidation.validTime("8:05"))
        assertNotNull(AutomationValidation.validTime("23:59"))
        assertNull(AutomationValidation.validTime("24:00"))
        assertNull(AutomationValidation.validTime("08:60"))
        assertNull(AutomationValidation.validTime("8"))
        assertEquals(510, AutomationValidation.minuteOfDay("08:30"))
        assertNull(AutomationValidation.minuteOfDay("25:00"))
    }

    @Test fun validatesTriggerAndActionCombinations() {
        assertNull(AutomationValidation.validateValue("TIME_OF_DAY", "08:00", "NOTIFY", "Review tasks", true))
        assertNotNull(AutomationValidation.validateValue("TIME_OF_DAY", "8 PM", "NOTIFY", "Review", true))
        assertNotNull(AutomationValidation.validateValue("TIME_OF_DAY", "08:00", "NOTIFY", "  ", false))
        assertNull(AutomationValidation.validateValue("TASK_COMPLETED", "", "CREATE_NOTE", "Done: {task}", true))
        assertNotNull(AutomationValidation.validateValue("TASK_COMPLETED", "", "CREATE_NOTE", " ", true))
        assertNotNull(AutomationValidation.validateValue("EVERY_SECOND", "", "NOTIFY", "x", true))
        assertNotNull(AutomationValidation.validateValue("TASK_COMPLETED", "", "SEND_EMAIL", "x", true))
    }

    @Test fun appliesTemplateVariables() {
        assertEquals(
            "Completed: Physics — 25 min",
            AutomationValidation.applyTemplate("Completed: {task} — {minutes} min", mapOf("task" to "Physics", "minutes" to "25"))
        )
        assertEquals("No placeholders", AutomationValidation.applyTemplate("  No placeholders  ", emptyMap()))
    }

    @Test fun catalogContainsExpectedTriggersAndActions() {
        assertNotNull(AutomationCatalog.trigger("TIME_OF_DAY"))
        assertNotNull(AutomationCatalog.trigger("TASK_OVERDUE"))
        assertNotNull(AutomationCatalog.action("NOTIFY"))
        assertNotNull(AutomationCatalog.action("CREATE_TASK"))
        assertNotNull(AutomationCatalog.action("CREATE_NOTE"))
        assertTrue(AutomationCatalog.triggers.size >= 5)
        assertTrue(AutomationCatalog.actions.all { it.needsValue })
    }
}
