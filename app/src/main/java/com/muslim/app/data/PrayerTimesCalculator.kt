package com.muslim.app.data

import java.util.Calendar
import kotlin.math.*

data class PrayerTimes(
    val fajr:Int,
    val sunrise:Int,
    val dhuhr:Int,
    val asr:Int,
    val maghrib:Int,
    val isha:Int
) {
    fun ordered():List<Int> = listOf(fajr,sunrise,dhuhr,asr,maghrib,isha)
}

object PrayerTimesCalculator {
    // Egyptian General Authority of Survey convention: Fajr 19.5°, Isha 17.5°.
    fun calculate(
        date:Calendar,
        latitude:Double,
        longitude:Double,
        timeZoneHours:Double,
        fajrAngle:Double=19.5,
        ishaAngle:Double=17.5,
        asrFactor:Double=1.0
    ):PrayerTimes {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        require(fajrAngle in 0.0..30.0 && ishaAngle in 0.0..30.0 && asrFactor>0.0)
        val day=date.get(Calendar.DAY_OF_YEAR)
        val gamma=2.0*PI/365.0*(day-1+(12.0-12.0)/24.0)
        val eq=229.18*(0.000075+0.001868*cos(gamma)-0.032077*sin(gamma)-0.014615*cos(2*gamma)-0.040849*sin(2*gamma))
        val decl=0.006918-0.399912*cos(gamma)+0.070257*sin(gamma)-0.006758*cos(2*gamma)+0.000907*sin(2*gamma)-0.002697*cos(3*gamma)+0.00148*sin(3*gamma)
        val lat=Math.toRadians(latitude)
        fun hourAngle(altitudeDegrees:Double):Double {
            val alt=Math.toRadians(altitudeDegrees)
            val cosine=(sin(alt)-sin(lat)*sin(decl))/(cos(lat)*cos(decl))
            return Math.toDegrees(acos(cosine.coerceIn(-1.0,1.0)))
        }
        val noon=720.0-4.0*longitude-eq+timeZoneHours*60.0
        fun minute(value:Double):Int = ((value.roundToInt()%1440)+1440)%1440
        val fajr=noon-4.0*hourAngle(-fajrAngle)
        val sunrise=noon-4.0*hourAngle(-0.833)
        val dhuhr=noon+2.0
        val asrAltitude=Math.toDegrees(atan(1.0/(asrFactor+tan(abs(lat-decl)))))
        val asr=noon+4.0*hourAngle(asrAltitude)
        val maghrib=noon+4.0*hourAngle(-0.833)
        val isha=noon+4.0*hourAngle(-ishaAngle)
        return PrayerTimes(minute(fajr),minute(sunrise),minute(dhuhr),minute(asr),minute(maghrib),minute(isha))
    }
}

data class PrayerCity(val id:String,val nameAr:String,val nameEn:String,val latitude:Double,val longitude:Double)
val egyptPrayerCities=listOf(
    PrayerCity("suez","السويس","Suez",29.9668,32.5498),
    PrayerCity("cairo","القاهرة","Cairo",30.0444,31.2357),
    PrayerCity("alexandria","الإسكندرية","Alexandria",31.2001,29.9187),
    PrayerCity("ismailia","الإسماعيلية","Ismailia",30.5965,32.2715),
    PrayerCity("portsaid","بورسعيد","Port Said",31.2653,32.3019),
    PrayerCity("aswan","أسوان","Aswan",24.0889,32.8998),
    PrayerCity("tanta","طنطا","Tanta",30.7865,31.0004),
    PrayerCity("mansoura","المنصورة","Mansoura",31.0409,31.3785)
)
