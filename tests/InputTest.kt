/*
 * InputTest.kt
 * Checks that Input.kt accepts good input and rejects bad input.
 */

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Tests for the functions that turn typed text into values. */
class InputTest {
    /** Normal numbers work, with or without spaces around them. */
    @Test
    fun parseHoursAcceptsNumbers() {
        assertEquals(2.0, parseHours("2"))
        assertEquals(1.5, parseHours(" 1.5 "))
    }

    /** Empty text, letters, zero, negatives and odd numbers give null. */
    @Test
    fun parseHoursRejectsBadText() {
        for (text in listOf("", "   ", "two", "0", "-1", "NaN", "Infinity")) {
            assertNull(parseHours(text), "should reject '$text'")
        }
    }

    /** A whole number works as a code, with or without spaces. */
    @Test
    fun parseCodeAcceptsWholeNumbers() {
        assertEquals(2, parseCode(" 2 "))
    }

    /** Anything that is not a whole number above 0 gives null. */
    @Test
    fun parseCodeRejectsBadText() {
        for (text in listOf("", "two", "1.5", "0", "-1", "99999999999")) {
            assertNull(parseCode(text), "should reject '$text'")
        }
    }

    /** A real date in year-month-day order works. */
    @Test
    fun parseDateAcceptsRealDate() {
        assertEquals(LocalDate.of(2026, 12, 5), parseDate(" 2026-12-05 "))
    }

    /** Empty text, other formats and dates that do not exist give null. */
    @Test
    fun parseDateRejectsBadText() {
        for (text in listOf("", "soon", "5/12/26", "2026-02-30", "2026-13-01")) {
            assertNull(parseDate(text), "should reject '$text'")
        }
    }

    /** Days left is written the way a person would say it. */
    @Test
    fun describeDaysReadsWell() {
        assertEquals("due today", describeDays(0))
        assertEquals("1 day left", describeDays(1))
        assertEquals("5 days left", describeDays(5))
        assertEquals("1 day late", describeDays(-1))
        assertEquals("3 days late", describeDays(-3))
    }
}
