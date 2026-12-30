package com.muslim.app.data

data class CommunicationAnalysis(
    val summary: String,
    val priority: String,
    val draftReply: String
)

/** Lightweight, fully offline triage for messages the user explicitly shares into MUSLIM. */
object CommunicationAnalyzer {
    const val PRIORITY_HIGH = "HIGH"
    const val PRIORITY_MEDIUM = "MEDIUM"
    const val PRIORITY_LOW = "LOW"

    private val arabicRegex = Regex("[\\u0600-\\u06FF]")
    private val highKeywords = listOf(
        "عاجل", "فوري", "بسرعة", "النهارده", "النهاردة", "بكرة", "بكره", "موعد", "ميعاد",
        "دفع", "فلوس", "تحويل", "متأخر", "آخر ميعاد", "اخر ميعاد", "مهم جدا", "طوارئ",
        "urgent", "asap", "today", "tonight", "tomorrow", "deadline", "overdue", "payment", "invoice"
    )
    private val mediumKeywords = listOf(
        "ممكن", "لو سمحت", "محتاج", "محتاجة", "مطلوب", "استفسار", "سؤال", "موافقة", "تأكيد",
        "please", "can you", "could you", "need", "request", "question", "confirm", "reminder"
    )

    fun containsArabic(text: String): Boolean = arabicRegex.containsMatchIn(text)

    private fun matchesKeyword(lower: String, keyword: String): Boolean {
        if (keyword.any { it.code in 0x0600..0x06FF }) {
            // Arabic words match with or without the definite article / common suffixes.
            return lower.contains(keyword) || lower.contains("ال$keyword")
        }
        val regex = Regex("(^|[^a-z])${Regex.escape(keyword)}([^a-z]|$)")
        return regex.containsMatchIn(lower)
    }

    fun analyze(body: String, arabicHint: Boolean = false): CommunicationAnalysis {
        val clean = body.trim().replace(Regex("\\s+"), " ")
        val lower = clean.lowercase()
        val arabic = containsArabic(clean) || (clean.isBlank() && arabicHint)
        val priority = when {
            highKeywords.any { matchesKeyword(lower, it) } -> PRIORITY_HIGH
            mediumKeywords.any { matchesKeyword(lower, it) } || clean.contains('?') || clean.contains('؟') -> PRIORITY_MEDIUM
            else -> PRIORITY_LOW
        }
        val firstSentence = clean.split(Regex("(?<=[.!؟?])\\s+|\\n+")).firstOrNull()?.trim().orEmpty().ifEmpty { clean }
        val summary = firstSentence.take(140).let { if (firstSentence.length > 140) it.trimEnd() + "…" else it }
        val draftReply = when {
            arabic && priority == PRIORITY_HIGH -> "وصلتني رسالتك، وهبص عليها فورًا وهرد عليك بالتفاصيل في أقرب وقت."
            arabic && priority == PRIORITY_MEDIUM -> "شكرًا على رسالتك، هراجع الموضوع وهرد عليك قريب."
            arabic -> "شكرًا لك، تم الاطلاع على الرسالة."
            priority == PRIORITY_HIGH -> "I received your message and will look into it right away. I'll get back to you shortly."
            priority == PRIORITY_MEDIUM -> "Thank you for your message. I'll review it and reply soon."
            else -> "Thank you, I've received your message."
        }
        return CommunicationAnalysis(summary, priority, draftReply)
    }
}
