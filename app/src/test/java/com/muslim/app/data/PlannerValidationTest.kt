package com.muslim.app.data
import org.junit.Assert.*
import org.junit.Test

class PlannerValidationTest {
 @Test fun blankTitlesAreRejected(){assertNull(PlannerValidation.cleanTitle("   "));assertEquals("Study",PlannerValidation.cleanTitle("  Study  "))}
 @Test fun descriptionsAreTrimmed(){assertEquals("Review chapter one",PlannerValidation.cleanDescription("  Review chapter one  "))}
 @Test fun dateTimeParsingRejectsInvalidInput(){assertNotNull(PlannerValidation.parseDateTime("2027-01-05 14:30"));assertNull(PlannerValidation.parseDateTime("2027-02-30 14:30"));assertNull(PlannerValidation.parseDateTime("not a date"));assertNull(PlannerValidation.parseDateTime("2027-01-05 14:30extra"))}
 @Test fun weeklyTargetIsBounded(){assertEquals(1,PlannerValidation.validWeeklyTarget(-2));assertEquals(4,PlannerValidation.validWeeklyTarget(4));assertEquals(7,PlannerValidation.validWeeklyTarget(10))}
}
