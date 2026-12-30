package com.muslim.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunicationAnalyzerTest {
    @Test fun urgentArabicMessageGetsHighPriorityAndArabicDraft() {
        val result = CommunicationAnalyzer.analyze("عاجل: محتاج تحويل الفلوس النهاردة قبل آخر ميعاد")
        assertEquals(CommunicationAnalyzer.PRIORITY_HIGH, result.priority)
        assertTrue(result.draftReply.any { it.code in 0x0600..0x06FF })
        assertTrue(result.summary.startsWith("عاجل"))
    }

    @Test fun englishDeadlineKeywordsAreHighPriority() {
        assertEquals(
            CommunicationAnalyzer.PRIORITY_HIGH,
            CommunicationAnalyzer.analyze("Invoice payment is overdue — urgent").priority
        )
        assertEquals(
            CommunicationAnalyzer.PRIORITY_HIGH,
            CommunicationAnalyzer.analyze("Can we meet tomorrow? Deadline is tight").priority
        )
    }

    @Test fun questionsAndPoliteRequestsAreMediumPriority() {
        assertEquals(
            CommunicationAnalyzer.PRIORITY_MEDIUM,
            CommunicationAnalyzer.analyze("Could you please send the report?").priority
        )
        assertEquals(
            CommunicationAnalyzer.PRIORITY_MEDIUM,
            CommunicationAnalyzer.analyze("ممكن تأكدلي الموافقة؟").priority
        )
        assertTrue(CommunicationAnalyzer.analyze("Hello there").draftReply.startsWith("Thank you"))
    }

    @Test fun neutralMessagesAreLowPriority() {
        val result = CommunicationAnalyzer.analyze("Thanks, received with appreciation.")
        assertEquals(CommunicationAnalyzer.PRIORITY_LOW, result.priority)
        assertEquals("Thanks, received with appreciation.", result.summary)
    }

    @Test fun summaryTakesFirstSentenceAndTruncatesLongText() {
        val result = CommunicationAnalyzer.analyze("First sentence here. Second sentence that should be ignored in the summary.")
        assertEquals("First sentence here.", result.summary)

        val long = "a".repeat(200)
        val truncated = CommunicationAnalyzer.analyze(long).summary
        assertEquals(141, truncated.length)
        assertTrue(truncated.endsWith("…"))
    }

    @Test fun detectsArabicScript() {
        assertTrue(CommunicationAnalyzer.containsArabic("مرحبا"))
        assertFalse(CommunicationAnalyzer.containsArabic("Hello 123"))
        // Blank body with arabicHint still produces an Arabic draft.
        assertTrue(CommunicationAnalyzer.analyze("   ", arabicHint = true).draftReply.any { it.code in 0x0600..0x06FF })
    }
}
