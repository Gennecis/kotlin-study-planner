/*
 * PlannerTest.kt
 * Checks that Planner.kt works: every action, with good and bad values.
 */

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the Planner class. */
class PlannerTest {
    /** A fixed "today" so the tests give the same answer on any day. */
    private val today = LocalDate.of(2026, 1, 10)

    /** Makes a planner with two assignments, added in the wrong date order. */
    private fun samplePlanner(): Planner {
        val planner = Planner()
        planner.add("Essay", today.plusDays(9))
        planner.add("Quiz", today.plusDays(2))
        return planner
    }

    /** A new planner has nothing in it. */
    @Test
    fun newPlannerIsEmpty() {
        assertEquals(0, Planner().all().size)
    }

    /** The list comes back with the earliest due date first. */
    @Test
    fun listIsSortedByDueDate() {
        assertEquals(listOf("Quiz", "Essay"), samplePlanner().all().map { it.title })
    }

    /** Spaces around a title are removed. */
    @Test
    fun addTrimsTitle() {
        val planner = Planner()
        assertTrue(planner.add("  Essay  ", today))
        assertEquals("Essay", planner.all()[0].title)
    }

    /** An empty or blank title is rejected. */
    @Test
    fun addRejectsBlankTitle() {
        val planner = Planner()
        assertFalse(planner.add("", today))
        assertFalse(planner.add("   ", today))
        assertEquals(0, planner.all().size)
    }

    /** The same title twice is rejected, even in different letter case. */
    @Test
    fun addRejectsDuplicateTitle() {
        val planner = samplePlanner()
        assertFalse(planner.add("essay", today))
        assertEquals(2, planner.all().size)
    }

    /** Each new assignment gets the next code, starting at 1. */
    @Test
    fun codesAreGivenAutomatically() {
        val planner = samplePlanner()
        assertEquals("Essay", planner.find(1)?.title)
        assertEquals("Quiz", planner.find(2)?.title)
        assertNull(planner.find(9))
    }

    /** A removed code is not given to the next assignment. */
    @Test
    fun removedCodeIsNotUsedAgain() {
        val planner = samplePlanner()
        planner.remove(2)
        planner.add("Lab", today)
        assertNull(planner.find(2))
        assertEquals("Lab", planner.find(3)?.title)
    }

    /** Titles are compared without caring about letter case. */
    @Test
    fun titleUsedIgnoresCase() {
        assertTrue(samplePlanner().titleUsed(" ESSAY "))
        assertFalse(samplePlanner().titleUsed("Lab"))
    }

    /** The unfinished list leaves out work that is done. */
    @Test
    fun unfinishedLeavesOutDone() {
        val planner = samplePlanner()
        planner.markDone(2)
        assertEquals(listOf("Essay"), planner.unfinished().map { it.title })
    }

    /** A saved assignment keeps its code, and new codes start after it. */
    @Test
    fun restoreKeepsCode() {
        val planner = Planner()
        assertTrue(planner.restore(Assignment(7, "Essay", today)))
        planner.add("Quiz", today)
        assertEquals("Quiz", planner.find(8)?.title)
    }

    /** Saved assignments with a bad code or a repeated code or title are rejected. */
    @Test
    fun restoreRejectsBadData() {
        val planner = samplePlanner()
        assertFalse(planner.restore(Assignment(0, "Lab", today)))
        assertFalse(planner.restore(Assignment(1, "Lab", today)))
        assertFalse(planner.restore(Assignment(5, "quiz", today)))
        assertFalse(planner.restore(Assignment(5, " ", today)))
        assertFalse(planner.restore(Assignment(5, "Lab", today, hoursLogged = -1.0)))
    }

    /** Hours logged more than once add up. */
    @Test
    fun logHoursAddsUp() {
        val planner = samplePlanner()
        assertTrue(planner.logHours(1, 1.5))
        assertTrue(planner.logHours(1, 2.0))
        assertEquals(3.5, planner.find(1)?.hoursLogged)
    }

    /** Zero, negative, and not-a-real-number hours are rejected. */
    @Test
    fun logHoursRejectsBadHours() {
        val planner = samplePlanner()
        assertFalse(planner.logHours(1, 0.0))
        assertFalse(planner.logHours(1, -1.0))
        assertFalse(planner.logHours(1, Double.NaN))
        assertFalse(planner.logHours(1, Double.POSITIVE_INFINITY))
        assertEquals(0.0, planner.find(1)?.hoursLogged)
    }

    /** Hours cannot be logged on an assignment that does not exist. */
    @Test
    fun logHoursRejectsUnknownCode() {
        assertFalse(samplePlanner().logHours(9, 1.0))
    }

    /** Marking as done works once the code is found. */
    @Test
    fun markDone() {
        val planner = samplePlanner()
        assertTrue(planner.markDone(2))
        assertEquals(true, planner.find(2)?.done)
        assertFalse(planner.markDone(9))
    }

    /** Remove takes the assignment out of the list. */
    @Test
    fun remove() {
        val planner = samplePlanner()
        assertTrue(planner.remove(2))
        assertNull(planner.find(2))
        assertFalse(planner.remove(2))
    }

    /** Next due is the earliest one that is not done. */
    @Test
    fun nextDueSkipsDone() {
        val planner = samplePlanner()
        assertEquals("Quiz", planner.nextDue()?.title)
        planner.markDone(2)
        assertEquals("Essay", planner.nextDue()?.title)
    }

    /** Next due is null when nothing is left to do. */
    @Test
    fun nextDueIsNullWhenNothingLeft() {
        assertNull(Planner().nextDue())
        val planner = samplePlanner()
        planner.markDone(2)
        planner.markDone(1)
        assertNull(planner.nextDue())
    }

    /** Total hours adds up every assignment. */
    @Test
    fun totalHours() {
        val planner = samplePlanner()
        planner.logHours(1, 1.5)
        planner.logHours(2, 1.0)
        assertEquals(2.5, planner.totalHours())
    }
}
