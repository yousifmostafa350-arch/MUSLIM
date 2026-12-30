package com.muslim.app.data
import org.junit.Assert.*
import org.junit.Test

class DashboardDefaultsTest {
    @Test fun defaultDashboardContainsThreeOrderedWidgets() {
        assertEquals(3, DashboardDefaults.widgets.size)
        assertEquals(listOf(0,1,2), DashboardDefaults.widgets.map { it.position })
        assertTrue(DashboardDefaults.widgets.all { it.title.isNotBlank() && it.subtitle.isNotBlank() })
    }
    @Test fun roomGeneratesDefaultWidgetIds() {
        assertTrue(DashboardDefaults.widgets.all { it.id == 0L })
    }
}
