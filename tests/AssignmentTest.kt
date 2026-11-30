/*
 * AssignmentTest.kt
 * Checks that Assignment.kt works: days left, status and starting values.
 */

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tests for the Assignment data class. */
class AssignmentTest {
    /** A fixed "today" so the tests give the same answer on any day. */
    private val today = LocalDate.of(2026, 1, 10)

    /** Makes an assignment that is due a number of days from today. */
    private fun dueIn(days: Long) = Assignment(1, "Essay", today.plusDays(days))

    /** A new assignment has no hours and is not done. */
    @Test
    fun newAssignmentStartsEmpty() {
        val essay = dueIn(5)
        assertEquals(0.0, essay.hoursLogged)
        assertEquals(false, essay.done)
    }

    /** Days left counts forward, and goes negative after the due date. */
    @Test
    fun daysLeftCountsDays() {
        assertEquals(5, dueIn(5).daysLeft(today))
        assertEquals(0, dueIn(0).daysLeft(today))
        assertEquals(-2, dueIn(-2).daysLeft(today))
    }

    /** A past due date means overdue. */
    @Test
    fun pastDateIsOverdue() {
        assertEquals("Overdue", dueIn(-1).status(today))
    }

    /** Today up to 3 days away means due soon. */
    @Test
    fun closeDateIsDueSoon() {
        assertEquals("Due soon", dueIn(0).status(today))
        assertEquals("Due soon", dueIn(3).status(today))
    }

    /** More than 3 days away means upcoming. */
    @Test
    fun farDateIsUpcoming() {
        assertEquals("Upcoming", dueIn(4).status(today))
    }

    /** Done wins over overdue. */
    @Test
    fun doneIsDoneEvenIfLate() {
        val essay = dueIn(-1)
        essay.done = true
        assertEquals("Done", essay.status(today))
    }

    /** Data classes with the same values are equal. */
    @Test
    fun sameValuesAreEqual() {
        assertEquals(dueIn(5), dueIn(5))
    }
}
