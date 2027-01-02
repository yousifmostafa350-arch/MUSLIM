package com.muslim.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "islamic_daily_logs")
data class IslamicDailyLogEntity(
    @PrimaryKey val dateKey: String,
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val quranPages: Int = 0,
    val morningAdhkar: Int = 0,
    val eveningAdhkar: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationMinutes: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val taskId: Long? = null,
    /** Planned focus duration in minutes. */
    val plannedMinutes: Int = durationMinutes,
    /** Actual focused seconds (excludes paused time and breaks). */
    val focusedSeconds: Int = durationMinutes * 60,
    /** COMPLETED when the full planned focus duration was reached, PARTIAL when ended early. */
    val status: String = "COMPLETED",
    val coinsAwarded: Int = 0,
    val pointsAwarded: Int = 0,
    val streakBonus: Int = 0,
    val deepFocus: Boolean = false,
    /** Unique id of the originating timer session; used to prevent duplicate rewards. */
    val sessionKey: String? = null,
    /** Local calendar day (yyyy-MM-dd) on which the session finished. */
    val dayKey: String = "",
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val isEarly: Boolean = false,
    val blockedCount: Int = 0
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahName: String,
    val ayahNumber: Int,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dhikr_counts", primaryKeys = ["dateKey", "dhikrId"])
data class DhikrCountEntity(
    val dateKey: String,
    val dhikrId: String,
    val count: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

data class DhikrItem(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val target: Int,
    val source: String
)

/** A small curated set of well-known adhkar. Sources are named so users can verify them. */
object AdhkarLibrary {
    val adhkar = listOf(
        DhikrItem(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "Subhan Allah",
            english = "Glory be to Allah",
            target = 33,
            source = "Bukhari & Muslim"
        ),
        DhikrItem(
            id = "alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            english = "All praise is due to Allah",
            target = 33,
            source = "Bukhari & Muslim"
        ),
        DhikrItem(
            id = "allahuakbar",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            english = "Allah is the Greatest",
            target = 34,
            source = "Bukhari & Muslim"
        ),
        DhikrItem(
            id = "tahlil",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illa Allah",
            english = "There is no deity except Allah",
            target = 100,
            source = "Bukhari & Muslim"
        ),
        DhikrItem(
            id = "istighfar",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            english = "I seek Allah's forgiveness",
            target = 100,
            source = "Sahih Muslim"
        ),
        DhikrItem(
            id = "hawqala",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            english = "There is no power nor strength except with Allah",
            target = 100,
            source = "Bukhari & Muslim"
        )
    )

    val morning = listOf(
        "Ayat al-Kursi — Quran 2:255 (recited once in the morning)",
        "Surah Al-Ikhlas, Al-Falaq and An-Nas (three times)",
        "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ — Sahih Muslim",
        "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ — Jami' at-Tirmidhi",
        "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا (three times) — Sunan Abi Dawud",
        "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ (three times) — Jami' at-Tirmidhi"
    )

    val evening = listOf(
        "Ayat al-Kursi — Quran 2:255 (recited once in the evening)",
        "Surah Al-Ikhlas, Al-Falaq and An-Nas (three times)",
        "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ — Sahih Muslim",
        "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ — Jami' at-Tirmidhi",
        "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا (three times) — Sunan Abi Dawud",
        "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ (three times) — Sahih Muslim"
    )
}
