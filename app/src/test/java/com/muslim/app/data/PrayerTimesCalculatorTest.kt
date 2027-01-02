package com.muslim.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

class PrayerTimesCalculatorTest {
    @Test fun suezWinterTimesAreInExpectedOrderAndRange() {
        val date=GregorianCalendar(TimeZone.getTimeZone("Africa/Cairo")).apply {
            set(2026,Calendar.DECEMBER,30,12,0,0)
            set(Calendar.MILLISECOND,0)
        }
        val times=PrayerTimesCalculator.calculate(date,29.9668,32.5498,2.0)
        val ordered=times.ordered()
        assertTrue(ordered.zipWithNext().all { (a,b)->a<b })
        assertTrue(times.fajr in 300..330)
        assertTrue(times.sunrise in 390..420)
        assertTrue(times.dhuhr in 700..730)
        assertTrue(times.asr in 860..900)
        assertTrue(times.maghrib in 990..1030)
        assertTrue(times.isha in 1080..1120)
    }

    @Test fun cityCoordinatesProduceDifferentLocalPrayerTimes() {
        val date=GregorianCalendar(TimeZone.getTimeZone("Africa/Cairo")).apply { set(2026,Calendar.JUNE,15,12,0,0) }
        val suez=PrayerTimesCalculator.calculate(date,29.9668,32.5498,2.0)
        val alexandria=PrayerTimesCalculator.calculate(date,31.2001,29.9187,2.0)
        assertTrue(kotlin.math.abs(suez.maghrib-alexandria.maghrib)>2)
    }

    @Test fun minuteValuesStayWithinOneDay() {
        val date=GregorianCalendar(TimeZone.getTimeZone("Africa/Cairo")).apply { set(2026,Calendar.MARCH,1,12,0,0) }
        val times=PrayerTimesCalculator.calculate(date,30.0444,31.2357,2.0)
        assertEquals(6,times.ordered().size)
        assertTrue(times.ordered().all { it in 0..1439 })
    }
}
