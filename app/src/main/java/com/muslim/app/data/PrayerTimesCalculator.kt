package com.muslim.app.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class PrayerTimes(
    val fajr: Int,
    val sunrise: Int,
    val dhuhr: Int,
    val asr: Int,
    val maghrib: Int,
    val isha: Int
) {
    fun ordered(): List<Int> = listOf(fajr, sunrise, dhuhr, asr, maghrib, isha)
}

data class PrayerMethod(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int = 0
)

object PrayerMethods {
    val EGYPTIAN = PrayerMethod("EGYPTIAN", "الهيئة المصرية العامة للمساحة", "Egyptian General Authority of Survey", 19.5, 17.5)
    val MWL = PrayerMethod("MWL", "رابطة العالم الإسلامي", "Muslim World League", 18.0, 17.0)
    val UMM_AL_QURA = PrayerMethod("UMM_AL_QURA", "أم القرى", "Umm Al-Qura University, Makkah", 18.5, 0.0, 90)
    val KARACHI = PrayerMethod("KARACHI", "جامعة العلوم الإسلامية بكراتشي", "University of Islamic Sciences, Karachi", 18.0, 18.0)
    val ISNA = PrayerMethod("ISNA", "الجمعية الإسلامية بأمريكا الشمالية", "Islamic Society of North America", 15.0, 15.0)

    val all = listOf(EGYPTIAN, MWL, UMM_AL_QURA, KARACHI, ISNA)
    fun byId(id: String): PrayerMethod = all.firstOrNull { it.id == id } ?: EGYPTIAN
}

object PrayerTimesCalculator {
    /**
     * Standard solar-position calculation (PrayTimes-style equations).
     * Asr uses the majority (Shafi'i/Maliki/Hanbali) shadow factor of 1.0.
     * Minute values are local clock minutes for the supplied time zone offset.
     */
    fun calculate(
        date: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        method: PrayerMethod = PrayerMethods.EGYPTIAN,
        asrFactor: Double = 1.0
    ): PrayerTimes = calculateAngles(
        date, latitude, longitude, timeZoneHours,
        method.fajrAngle, method.ishaAngle, asrFactor, method.ishaIntervalMinutes
    )

    fun calculate(
        date: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        fajrAngle: Double,
        ishaAngle: Double,
        asrFactor: Double = 1.0
    ): PrayerTimes = calculateAngles(date, latitude, longitude, timeZoneHours, fajrAngle, ishaAngle, asrFactor, 0)

    private fun calculateAngles(
        date: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        fajrAngle: Double,
        ishaAngle: Double,
        asrFactor: Double,
        ishaIntervalMinutes: Int
    ): PrayerTimes {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Invalid coordinates" }
        require(fajrAngle in 0.0..30.0 && ishaAngle in 0.0..30.0 && asrFactor > 0.0) { "Invalid calculation parameters" }
        val day = date.get(Calendar.DAY_OF_YEAR)
        val gamma = 2.0 * Math.PI / 365.0 * (day - 1 + (12.0 - 12.0) / 24.0)
        val eq = 229.18 * (
            0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma)
            )
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val lat = Math.toRadians(latitude)

        fun hourAngle(altitudeDegrees: Double): Double {
            val alt = Math.toRadians(altitudeDegrees)
            val cosine = (sin(alt) - sin(lat) * sin(decl)) / (cos(lat) * cos(decl))
            return Math.toDegrees(acos(cosine.coerceIn(-1.0, 1.0)))
        }

        val noon = 720.0 - 4.0 * longitude - eq + timeZoneHours * 60.0
        fun minute(value: Double): Int = value.roundToInt().coerceIn(0, 1439)

        val fajr = noon - 4.0 * hourAngle(-fajrAngle)
        val sunrise = noon - 4.0 * hourAngle(-0.833)
        val dhuhr = noon + 2.0
        val asrAltitude = Math.toDegrees(atan(1.0 / (asrFactor + tan(abs(lat - decl)))))
        val asr = noon + 4.0 * hourAngle(asrAltitude)
        val maghrib = noon + 4.0 * hourAngle(-0.833)
        val isha = if (ishaIntervalMinutes > 0) maghrib + ishaIntervalMinutes else noon + 4.0 * hourAngle(-ishaAngle)
        return PrayerTimes(minute(fajr), minute(sunrise), minute(dhuhr), minute(asr), minute(maghrib), minute(isha))
    }

    fun format(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)

    /** Returns the next prayer index (0=Fajr,1=Dhuhr,2=Asr,3=Maghrib,4=Isha) and minutes remaining. */
    fun nextPrayer(times: PrayerTimes, nowMinuteOfDay: Int): Pair<Int, Int> {
        val prayers = listOf(times.fajr, times.dhuhr, times.asr, times.maghrib, times.isha)
        prayers.forEachIndexed { index, minute ->
            if (minute > nowMinuteOfDay) return index to (minute - nowMinuteOfDay)
        }
        return 0 to ((24 * 60 - nowMinuteOfDay) + prayers.first())
    }
}

data class PrayerCity(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val recommendedMethod: String
)

val egyptPrayerCities = listOf(
    PrayerCity("suez", "السويس", "Suez", 29.9668, 32.5498, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("cairo", "القاهرة", "Cairo", 30.0444, 31.2357, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("alexandria", "الإسكندرية", "Alexandria", 31.2001, 29.9187, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("ismailia", "الإسماعيلية", "Ismailia", 30.5965, 32.2715, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("portsaid", "بورسعيد", "Port Said", 31.2653, 32.3019, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("aswan", "أسوان", "Aswan", 24.0889, 32.8998, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("tanta", "طنطا", "Tanta", 30.7865, 31.0004, "Africa/Cairo", "EGYPTIAN"),
    PrayerCity("mansoura", "المنصورة", "Mansoura", 31.0409, 31.3785, "Africa/Cairo", "EGYPTIAN")
)

val prayerCities = egyptPrayerCities + listOf(
    PrayerCity("makkah", "مكة المكرمة", "Makkah", 21.4225, 39.8262, "Asia/Riyadh", "UMM_AL_QURA"),
    PrayerCity("madinah", "المدينة المنورة", "Madinah", 24.4686, 39.6142, "Asia/Riyadh", "UMM_AL_QURA"),
    PrayerCity("riyadh", "الرياض", "Riyadh", 24.7136, 46.6753, "Asia/Riyadh", "UMM_AL_QURA"),
    PrayerCity("amman", "عمّان", "Amman", 31.9454, 35.9284, "Asia/Amman", "MWL"),
    PrayerCity("jerusalem", "القدس", "Jerusalem", 31.7683, 35.2137, "Asia/Jerusalem", "MWL"),
    PrayerCity("damascus", "دمشق", "Damascus", 33.5138, 36.2765, "Asia/Damascus", "MWL"),
    PrayerCity("baghdad", "بغداد", "Baghdad", 33.3152, 44.3661, "Asia/Baghdad", "MWL"),
    PrayerCity("kuwait", "الكويت", "Kuwait City", 29.3759, 47.9774, "Asia/Kuwait", "MWL"),
    PrayerCity("doha", "الدوحة", "Doha", 25.2854, 51.5310, "Asia/Qatar", "MWL"),
    PrayerCity("dubai", "دبي", "Dubai", 25.2048, 55.2708, "Asia/Dubai", "MWL"),
    PrayerCity("khartoum", "الخرطوم", "Khartoum", 15.5007, 32.5599, "Africa/Khartoum", "EGYPTIAN"),
    PrayerCity("tunis", "تونس", "Tunis", 36.8065, 10.1815, "Africa/Tunis", "MWL"),
    PrayerCity("algiers", "الجزائر", "Algiers", 36.7538, 3.0588, "Africa/Algiers", "MWL"),
    PrayerCity("casablanca", "الدار البيضاء", "Casablanca", 33.5731, -7.5898, "Africa/Casablanca", "MWL"),
    PrayerCity("newyork", "نيويورك", "New York", 40.7128, -74.0060, "America/New_York", "ISNA"),
    PrayerCity("kualalumpur", "كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "MWL"),
    PrayerCity("jakarta", "جاكرتا", "Jakarta", -6.2088, 106.8456, "Asia/Jakarta", "MWL"),
    PrayerCity("karachi", "كراتشي", "Karachi", 24.8607, 67.0011, "Asia/Karachi", "KARACHI"),
    PrayerCity("lahore", "لاهور", "Lahore", 31.5204, 74.3587, "Asia/Karachi", "KARACHI"),
    PrayerCity("delhi", "دلهي", "New Delhi", 28.6139, 77.2090, "Asia/Kolkata", "KARACHI"),
    PrayerCity("dhaka", "دكا", "Dhaka", 23.8103, 90.4125, "Asia/Dhaka", "KARACHI")
)

fun findPrayerCity(id: String): PrayerCity = prayerCities.firstOrNull { it.id == id } ?: prayerCities.first()

fun cityTimeZoneOffsetHours(city: PrayerCity, date: Calendar): Double =
    TimeZone.getTimeZone(city.timeZoneId).getOffset(date.timeInMillis) / 3_600_000.0
