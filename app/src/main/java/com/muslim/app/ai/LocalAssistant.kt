package com.muslim.app.ai

import java.util.Calendar
import java.util.Locale

sealed interface AssistantIntent {
    data class AddTask(val title: String, val dueAt: Long? = null, val priority: Int = 1) : AssistantIntent
    data class AddProject(val title: String) : AssistantIntent
    data class AddEvent(val title: String, val startsAt: Long) : AssistantIntent
    data class AddNote(val title: String, val content: String) : AssistantIntent
    data class CompleteTask(val query: String?) : AssistantIntent
    data class DeleteTask(val query: String?) : AssistantIntent
    data class TopPriorities(val count: Int = 3, val dayStart: Long? = null, val dayEnd: Long? = null) : AssistantIntent
    data class PlanDay(val dayStart: Long, val dayEnd: Long, val dayOffset: Int = 0) : AssistantIntent
    data object WeeklyReview : AssistantIntent
    data object OverdueTasks : AssistantIntent
    data class SearchNotes(val query: String) : AssistantIntent
    data object DailySummary : AssistantIntent
    data object Help : AssistantIntent
    data object Unknown : AssistantIntent
}

/**
 * Deterministic on-device understanding for common Arabic (Egyptian-friendly) and English commands.
 * The parser is pure so it is fully unit-testable; application actions live in the ViewModel.
 */
object LocalAssistant {
    private val diacritics = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val arabicDigits = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9'
    )

    fun normalize(raw: String): String {
        val converted = buildString {
            raw.forEach { c -> append(arabicDigits[c] ?: c) }
        }
        return converted
            .replace(diacritics, "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه').replace('ؤ', 'و').replace('ئ', 'ي')
            .replace("ﻻ", "لا")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trimEnd('.', '!', '؟', '?', '،', ',', '؛', ';')
            .trim()
    }

    private data class WhenResult(
        val dateTime: Long?,
        val dayStart: Long,
        val dayEnd: Long,
        val dateFound: Boolean,
        val timeFound: Boolean,
        val dayOffset: Int,
        val remaining: String
    )

    private fun startOfDay(base: Calendar, offsetDays: Int): Calendar =
        (base.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    private fun removeMatch(text: String, match: MatchResult?): Pair<String, MatchResult?> {
        if (match == null) return text to null
        val without = (text.substring(0, match.range.first) + " " + text.substring(match.range.last + 1))
            .replace(Regex("\\s+"), " ")
            .trim()
        return without to match
    }

    private fun extractDate(input: String, now: Calendar): Pair<String, Pair<Boolean, Int>> {
        var working = input
        var found = false
        var dayOffset = 0

        fun apply(regex: Regex, offsetFor: (MatchResult) -> Int) {
            if (found) return
            val match = regex.find(working)
            if (match != null) {
                dayOffset = offsetFor(match)
                found = true
                working = removeMatch(working, match).first
            }
        }

        apply(Regex("\\b(?:day\\s+after\\s+tomorrow)\\b")) { 2 }
        apply(Regex("(?:^|\\s)(?:بعد\\s+بكره|بعد\\s+بكرة)(?=\\s|$)")) { 2 }
        apply(Regex("\\b(?:tomorrow)\\b")) { 1 }
        apply(Regex("(?:^|\\s)(?:بكره|بكرة|غدا|غدًا|غداً)(?=\\s|$)")) { 1 }
        apply(Regex("\\b(?:today|tonight)\\b")) { 0 }
        apply(Regex("(?:^|\\s)(?:النهارده|النهاردة|اليوم)(?=\\s|$)")) { 0 }

        val weekdayMap = mapOf(
            "saturday" to Calendar.SATURDAY, "sunday" to Calendar.SUNDAY, "monday" to Calendar.MONDAY,
            "tuesday" to Calendar.TUESDAY, "wednesday" to Calendar.WEDNESDAY,
            "thursday" to Calendar.THURSDAY, "friday" to Calendar.FRIDAY,
            "السبت" to Calendar.SATURDAY, "الاحد" to Calendar.SUNDAY, "الاتنين" to Calendar.MONDAY,
            "الاثنين" to Calendar.MONDAY, "الثلاثاء" to Calendar.TUESDAY, "الاربعاء" to Calendar.WEDNESDAY,
            "الخميس" to Calendar.THURSDAY, "الجمعه" to Calendar.FRIDAY
        )
        if (!found) {
            val english = Regex("\\b(?:(next)\\s+)?(saturday|sunday|monday|tuesday|wednesday|thursday|friday)\\b").find(working)
            if (english != null) {
                val target = weekdayMap[english.groupValues[2]] ?: Calendar.SUNDAY
                val current = now.get(Calendar.DAY_OF_WEEK)
                var ahead = (target - current + 7) % 7
                if (ahead == 0 && english.groupValues[1].isNotEmpty()) ahead = 7
                dayOffset = ahead
                found = true
                working = removeMatch(working, english).first
            } else {
                val arabic = Regex("(?:^|\\s)(السبت|الاحد|الاتنين|الاثنين|الثلاثاء|الاربعاء|الخميس|الجمعه)(?=\\s|$)").find(working)
                if (arabic != null) {
                    val target = weekdayMap[arabic.groupValues[1]] ?: Calendar.SUNDAY
                    dayOffset = (target - now.get(Calendar.DAY_OF_WEEK) + 7) % 7
                    found = true
                    working = removeMatch(working, arabic).first
                }
            }
        }
        return working to (found to dayOffset)
    }

    private fun convertHour(hour: Int, period: String?): Int? {
        if (hour !in 0..23) return null
        val p = period?.trim()?.lowercase(Locale.ROOT)
        if (p.isNullOrEmpty()) {
            return when {
                hour in 1..7 -> hour + 12
                else -> hour
            }
        }
        val isAm = p in setOf("الصبح", "صباحا", "صباحًا", "صباح", "am")
        val isPm = p in setOf("بالليل", "بليل", "مساء", "مساءً", "مساءا", "عصرا", "عصرًا", "العصر", "الظهر", "pm")
        return when {
            isAm -> if (hour == 12) 0 else hour
            isPm -> if (hour in 1..11) hour + 12 else hour
            else -> if (hour in 1..7) hour + 12 else hour
        }
    }

    private fun extractTime(input: String): Pair<String, Pair<Boolean, Int>> {
        var working = input
        var minuteOfDay: Int? = null

        fun tryMatch(regex: Regex, fixedPeriod: String? = null): Boolean {
            val match = regex.find(working) ?: return false
            val hour = match.groupValues[1].toIntOrNull() ?: return false
            val minute = match.groupValues[2].ifBlank { "0" }.toIntOrNull() ?: return false
            if (minute !in 0..59) return false
            val period = if (fixedPeriod != null) fixedPeriod else match.groupValues.getOrNull(3)?.takeIf { it.isNotBlank() }
            val converted = convertHour(hour, period) ?: return false
            minuteOfDay = converted * 60 + minute
            working = removeMatch(working, match).first
            return true
        }

        // Arabic: الساعة 5، الساعة 5:30، الساعة 5 بالليل
        val arabicHour = Regex("(?:الساعه|الساعة)\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(الصبح|صباحا|صباحًا|صباح|بالليل|بليل|مساء|مساءً|مساءا|عصرا|عصرًا|العصر|الظهر)?")
        // Arabic: 5 الصبح / 5:30 مساءً
        val arabicPeriod = Regex("(?:^|\\s)(\\d{1,2})(?::(\\d{2}))?\\s*(الصبح|صباحا|صباحًا|بالليل|بليل|مساء|مساءً|مساءا|عصرا|عصرًا)(?=\\s|$)")
        // 24h / colon time anywhere: 17:30
        val colon = Regex("(?:^|\\s)(\\d{1,2}):(\\d{2})(?:\\s*(am|pm))?(?=\\s|$)")
        // English: at 5, at 5 pm, at 17:30
        val englishAt = Regex("\\bat\\s+(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?\\b")
        // English: 5pm (no space)
        val englishPeriod = Regex("\\b(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)\\b")

        if (!tryMatch(arabicHour, null) && !tryMatch(arabicPeriod, null) &&
            !tryMatch(colon, null) && !tryMatch(englishAt, null) && !tryMatch(englishPeriod, null)
        ) {
            // no explicit time
        }
        return working to Pair(minuteOfDay != null, minuteOfDay ?: 0)
    }

    private fun resolveWhen(input: String, nowMillis: Long, defaultHour: Int = 9): WhenResult {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val (afterDate, dateInfo) = extractDate(input, now)
        val (afterTime, timeInfo) = extractTime(afterDate)
        val dateFound = dateInfo.first
        val dayOffset = dateInfo.second
        val timeFound = timeInfo.first
        val minuteOfDay = timeInfo.second

        val day = startOfDay(now, if (dateFound) dayOffset else 0)
        val end = (day.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        var resolved: Long? = null
        if (dateFound || timeFound) {
            val candidate = (day.clone() as Calendar).apply {
                val m = if (timeFound) minuteOfDay else defaultHour * 60
                set(Calendar.HOUR_OF_DAY, m / 60)
                set(Calendar.MINUTE, m % 60)
            }
            if (!dateFound && timeFound && candidate.timeInMillis <= nowMillis) candidate.add(Calendar.DAY_OF_YEAR, 1)
            resolved = candidate.timeInMillis
        }
        return WhenResult(
            dateTime = resolved,
            dayStart = day.timeInMillis,
            dayEnd = end.timeInMillis,
            dateFound = dateFound,
            timeFound = timeFound,
            dayOffset = if (dateFound) dayOffset else 0,
            remaining = afterTime.trim()
        )
    }

    private fun cleanArabicTitle(raw: String): String =
        raw.replace(Regex("^(?:\\s|:|-|،)+"), "")
            .replace(Regex("^(?:(?:مهمه|مهمة|جديده|جديدة|جديد|بعنوان|بخصوص|عن|لي)\\s+)+"), "")
            .replace(Regex("^في\\s+"), "")
            .trim()
            .trimEnd('.', '!', '؟', '?', '،', ',')
            .trim()

    private fun cleanEnglishTitle(raw: String): String =
        raw.replace(Regex("^(?:\\s|:|-)+"), "")
            .replace(Regex("^(?:a\\s+|an\\s+|the\\s+|new\\s+|to\\s+)+"), "")
            .trim()
            .trimEnd('.', '!', '?', ',')
            .trim()

    private fun detectedDayRange(input: String, nowMillis: Long): Pair<Long, Long>? {
        val normalized = normalize(input)
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val lookForToday = Regex("(?:^|\\s)(?:النهارده|اليوم)(?=\\s|$)|\\btoday\\b").containsMatchIn(normalized)
        val lookForTomorrow = Regex("(?:^|\\s)(?:بكره|غدا)(?=\\s|$)|\\btomorrow\\b").containsMatchIn(normalized)
        val offset = when {
            lookForTomorrow -> 1
            lookForToday -> 0
            else -> return null
        }
        val start = startOfDay(now, offset)
        val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return start.timeInMillis to end.timeInMillis
    }

    fun parse(raw: String, nowMillis: Long = System.currentTimeMillis()): AssistantIntent {
        val text = normalize(raw).lowercase(Locale.ROOT)
        if (text.isBlank()) return AssistantIntent.Unknown

        val stage = """(?:ضيف|اضف|حط|سجل|اعمل|انشئ|سوي)"""
        val project = """(?:مشروع)"""
        val task = """(?:مهمه)"""
        val event = """(?:موعد|اجتماع|حدث|ميعاد)"""
        val note = """(?:ملاحظه|نوته|نوتة)"""

        // --- Delete task (destructive) ---
        Regex("^(?:احذف|امسح|شيل|الغي)\\s+(?:المهمه|مهمه)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1].trim()
            return AssistantIntent.DeleteTask(
                if (rest in setOf("", "دي", "ده", "هذه", "هذا", "المهمه دي", "المهمه هذه", "بتاعت")) null else rest
            )
        }
        Regex("^(?:delete|remove)\\s+(?:the\\s+|this\\s+)?(?:task)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1].trim()
            if (rest.isEmpty() || rest in setOf("it", "this", "that", "this task")) {
                return AssistantIntent.DeleteTask(null)
            }
            return AssistantIntent.DeleteTask(cleanEnglishTitle(rest))
        }

        // --- Complete task ---
        Regex("^(?:خلصت|انجزت|تممت|قفلت|كملت|تمت)\\s*(?:المهمه|مهمه)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = cleanArabicTitle(match.groupValues[1])
            return AssistantIntent.CompleteTask(
                if (rest in setOf("", "دي", "ده", "هذه", "هذا", "المهمه", "المهمه دي", "المهمه هذه")) null else rest
            )
        }
        Regex("^(?:complete|finish|done|i\\s+finished|i\\s+completed|mark)\\s*(?:the\\s+|a\\s+)?(?:task)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = cleanEnglishTitle(match.groupValues[1])
            return AssistantIntent.CompleteTask(
                if (rest.isEmpty() || rest in setOf("it", "this", "that", "this task", "task")) null else rest
            )
        }

        // --- Project ---
        Regex("^$stage\\s+(?:لي\\s+)?$project(?:\\s+جديد)?(?:\\s+(?:اسمه|بعنوان|بخصوص|عن|لي)\\s+|\\s*:\\s*|\\s+ل(?=\\S)|\\s+)?(.*)$").matchEntire(text)?.let { match ->
            val rawTitle = cleanArabicTitle(match.groupValues[1])
            return AssistantIntent.AddProject(rawTitle.ifEmpty { "مشروع جديد" })
        }
        Regex("^مشروع(?:\\s+جديد)?\\s*:\\s*(.+)$").matchEntire(text)?.let { match ->
            return AssistantIntent.AddProject(cleanArabicTitle(match.groupValues[1]))
        }
        Regex("^(?:create|start|add|new|make)\\s+(?:a\\s+|an\\s+)?(?:new\\s+)?project\\s*(?:called|named|for|about)?\\s*[:：]?\\s*(.*)$").matchEntire(text)?.let { match ->
            val title = cleanEnglishTitle(match.groupValues[1]).ifEmpty { "New project" }
            return AssistantIntent.AddProject(title)
        }

        // --- Event ---
        Regex("^(?:$stage|عندي)\\s+(?:لي\\s+)?$event(?:\\s+جديد)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis, defaultHour = 9)
            val title = cleanArabicTitle(whenResult.remaining).ifEmpty { "موعد جديد" }
            val startsAt = whenResult.dateTime ?: ((nowMillis / 3_600_000L) + 1) * 3_600_000L
            return AssistantIntent.AddEvent(title, startsAt)
        }
        Regex("^(?:add|create|new|schedule)\\s+(?:an?\\s+)?(?:event|meeting|appointment)\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis, defaultHour = 9)
            val title = cleanEnglishTitle(whenResult.remaining).ifEmpty { "New event" }
            val startsAt = whenResult.dateTime ?: ((nowMillis / 3_600_000L) + 1) * 3_600_000L
            return AssistantIntent.AddEvent(title, startsAt)
        }

        // --- Note ---
        Regex("^(?:اكتب|احفظ|سجل|$stage)\\s+(?:لي\\s+)?$note\\s*[:：]?\\s*(.*)$").matchEntire(text)?.let { match ->
            val body = match.groupValues[1].trim().trimEnd('.', '!', '،')
            if (body.isNotEmpty()) {
                val words = body.split(' ')
                return AssistantIntent.AddNote(title = words.take(6).joinToString(" ").take(60), content = body)
            }
        }
        Regex("^$note\\s*[:：]\\s*(.+)$").matchEntire(text)?.let { match ->
            val body = match.groupValues[1].trim()
            val words = body.split(' ')
            return AssistantIntent.AddNote(title = words.take(6).joinToString(" ").take(60), content = body)
        }
        Regex("^(?:add|create|save|write|new)\\s+(?:a\\s+|an\\s+)?note\\s*[:：]?\\s*(.*)$").matchEntire(text)?.let { match ->
            val body = cleanEnglishTitle(match.groupValues[1])
            if (body.isNotEmpty()) {
                val words = body.split(' ')
                return AssistantIntent.AddNote(title = words.take(6).joinToString(" ").take(60), content = body)
            }
        }

        // --- Priority review before generic "what do I have" summary ---
        val priorityArabic = text.contains("اهم") && Regex("(?:حاجه|حاجات|مهمه|مهام|اولويه|اولوياتي|حاجاتي)").containsMatchIn(text)
        val priorityEnglish = Regex("\\btop\\s+\\d+\\s+(?:priorities|tasks|things)\\b|\\bmost\\s+important\\b|\\bwhat\\s+should\\s+i\\s+do\\b|\\bwhat\\s+are\\s+my\\s+priorities\\b").containsMatchIn(text)
        if (priorityArabic || priorityEnglish) {
            val count = Regex("(\\d{1,2})").find(text)?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 10) ?: 3
            val range = detectedDayRange(text, nowMillis)
            return AssistantIntent.TopPriorities(count, range?.first, range?.second)
        }

        // --- Plan day ---
        val planArabic = Regex("(?:نظم|رتب|خطط|اعمل|سوي|جهز)\\s*(?:لي)?\\s*يومي|خطه\\s*(?:يومي|لليوم|اليوم)|برنامج\\s*يومي").containsMatchIn(text)
        val planEnglish = Regex("\\b(?:plan|organize|organise|schedule)\\s+my\\s+day\\b").containsMatchIn(text)
        if (planArabic || planEnglish) {
            val whenResult = resolveWhen(text, nowMillis)
            return AssistantIntent.PlanDay(whenResult.dayStart, whenResult.dayEnd, whenResult.dayOffset)
        }

        // --- Weekly review ---
        val weeklyArabic = Regex("(?:راجع|مراجعه|راجعلي|قييم)\\s*(?:معايا|معي|لي)?\\s*(?:انجاز|اداء|نتايج)?\\s*(?:الاسبوع|اسبوعي)").containsMatchIn(text) ||
            text.contains("انجاز الاسبوع")
        val weeklyEnglish = Regex("\\b(?:weekly\\s+review|review\\s+my\\s+week|how\\s+was\\s+my\\s+week)\\b").containsMatchIn(text)
        if (weeklyArabic || weeklyEnglish) return AssistantIntent.WeeklyReview

        // --- Overdue ---
        if (Regex("(?:متاخر|متاخره|متاخرين)").containsMatchIn(text) && Regex("(?:مهام|مهمه|حاجات)").containsMatchIn(text) ||
            Regex("\\boverdue\\b").containsMatchIn(text)
        ) {
            return AssistantIntent.OverdueTasks
        }

        // --- Search notes ---
        Regex("^(?:دور|ابحث|فتش)\\s+(?:لي\\s+)?(?:في\\s+)?(?:الملاحظات|ملاحظاتي)?\\s*(?:عن|على|في)?\\s*(.+)$").matchEntire(text)?.let { match ->
            val query = match.groupValues[1].trim()
            if (query.isNotEmpty() && (text.contains("ملاحظ") || text.startsWith("دور") || text.startsWith("ابحث") || text.startsWith("فتش"))) {
                return AssistantIntent.SearchNotes(query)
            }
        }
        Regex("^(?:search|find)\\s+(?:my\\s+)?notes?\\s*(?:for|about)?\\s*(.+)$").matchEntire(text)?.let { match ->
            return AssistantIntent.SearchNotes(cleanEnglishTitle(match.groupValues[1]))
        }

        // --- Daily summary ---
        val summaryArabic = Regex("(?:لخص|ملخص|اخبار|ايه|إيه)\\s*(?:لي)?\\s*(?:يومي|النهارده|اليوم)|ايه\\s+عندي\\s+النهارده|ايه\\s+ورايا\\s+النهارده").containsMatchIn(text)
        val summaryEnglish = Regex("\\b(?:summarize|summary\\s+of)\\s+my\\s+day\\b|\\bwhat(?:'s|\\s+is)\\s+on\\s+(?:my\\s+plate|today)\\b|\\bwhat\\s+do\\s+i\\s+have\\s+today\\b").containsMatchIn(text)
        if (summaryArabic || summaryEnglish) return AssistantIntent.DailySummary

        // --- Help ---
        if (text in setOf("help", "مساعده", "المساعده", "الاوامر", "commands", "what can you do", "بتعمل ايه", "تقدر تعمل ايه")) {
            return AssistantIntent.Help
        }

        // --- Add task ---
        Regex("^$stage\\s+(?:لي\\s+)?$task(?:\\s+جديده|\\s+جديد)?\\s*(.*)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanArabicTitle(whenResult.remaining).ifEmpty { "مهمه جديده" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }
        Regex("^(?:فكرني|ذكرني)\\s+(?:ان|ب|على|عن)?\\s*(.+)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanArabicTitle(whenResult.remaining).ifEmpty { "مهمه جديده" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }
        Regex("^$task\\s*:\\s*(.+)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanArabicTitle(whenResult.remaining).ifEmpty { "مهمه جديده" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }
        Regex("^(?:add|create|new|make)\\s+(?:a\\s+|an\\s+)?task\\s*(?:to\\s+)?(.+)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanEnglishTitle(whenResult.remaining).ifEmpty { "New task" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }
        Regex("^remind\\s+me\\s+to\\s+(.+)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanEnglishTitle(whenResult.remaining).ifEmpty { "New task" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }
        Regex("^(?:todo|task)\\s*:\\s*(.+)$").matchEntire(text)?.let { match ->
            val rest = match.groupValues[1]
            val whenResult = resolveWhen(rest, nowMillis)
            val title = cleanEnglishTitle(whenResult.remaining).ifEmpty { "New task" }
            return AssistantIntent.AddTask(title, whenResult.dateTime)
        }

        return AssistantIntent.Unknown
    }
}
