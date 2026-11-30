import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Tests for the Planner class.
class PlannerTest {
    // A fixed "today" so the tests give the same answer on any day.
    private val today = LocalDate.of(2026, 1, 10)

    // Makes a planner with two assignments, added in the wrong date order.
    private fun samplePlanner(): Planner {
        val planner = Planner()
        planner.add("Essay", today.plusDays(9))
        planner.add("Quiz", today.plusDays(2))
        return planner
    }

    // A new planner has nothing in it.
    @Test
    fun newPlannerIsEmpty() {
        assertEquals(0, Planner().all().size)
    }

    // The list comes back with the earliest due date first.
    @Test
    fun listIsSortedByDueDate() {
        assertEquals(listOf("Quiz", "Essay"), samplePlanner().all().map { it.title })
    }

    // Spaces around a title are removed.
    @Test
    fun addTrimsTitle() {
        val planner = Planner()
        assertTrue(planner.add("  Essay  ", today))
        assertEquals("Essay", planner.all()[0].title)
    }

    // An empty or blank title is rejected.
    @Test
    fun addRejectsBlankTitle() {
        val planner = Planner()
        assertFalse(planner.add("", today))
        assertFalse(planner.add("   ", today))
        assertEquals(0, planner.all().size)
    }

    // The same title twice is rejected, even in different letter case.
    @Test
    fun addRejectsDuplicateTitle() {
        val planner = samplePlanner()
        assertFalse(planner.add("essay", today))
        assertEquals(2, planner.all().size)
    }

    // Find ignores letter case, and gives null when nothing matches.
    @Test
    fun findByTitle() {
        assertEquals("Essay", samplePlanner().find("ESSAY")?.title)
        assertNull(samplePlanner().find("Lab"))
    }

    // Hours logged more than once add up.
    @Test
    fun logHoursAddsUp() {
        val planner = samplePlanner()
        assertTrue(planner.logHours("Essay", 1.5))
        assertTrue(planner.logHours("Essay", 2.0))
        assertEquals(3.5, planner.find("Essay")?.hoursLogged)
    }

    // Zero, negative, and not-a-real-number hours are rejected.
    @Test
    fun logHoursRejectsBadHours() {
        val planner = samplePlanner()
        assertFalse(planner.logHours("Essay", 0.0))
        assertFalse(planner.logHours("Essay", -1.0))
        assertFalse(planner.logHours("Essay", Double.NaN))
        assertFalse(planner.logHours("Essay", Double.POSITIVE_INFINITY))
        assertEquals(0.0, planner.find("Essay")?.hoursLogged)
    }

    // Hours cannot be logged on an assignment that does not exist.
    @Test
    fun logHoursRejectsUnknownTitle() {
        assertFalse(samplePlanner().logHours("Lab", 1.0))
    }

    // Marking as done works once the title is found.
    @Test
    fun markDone() {
        val planner = samplePlanner()
        assertTrue(planner.markDone("Quiz"))
        assertEquals(true, planner.find("Quiz")?.done)
        assertFalse(planner.markDone("Lab"))
    }

    // Remove takes the assignment out of the list.
    @Test
    fun remove() {
        val planner = samplePlanner()
        assertTrue(planner.remove("quiz"))
        assertNull(planner.find("Quiz"))
        assertFalse(planner.remove("Quiz"))
    }

    // Next due is the earliest one that is not done.
    @Test
    fun nextDueSkipsDone() {
        val planner = samplePlanner()
        assertEquals("Quiz", planner.nextDue()?.title)
        planner.markDone("Quiz")
        assertEquals("Essay", planner.nextDue()?.title)
    }

    // Next due is null when nothing is left to do.
    @Test
    fun nextDueIsNullWhenNothingLeft() {
        assertNull(Planner().nextDue())
        val planner = samplePlanner()
        planner.markDone("Quiz")
        planner.markDone("Essay")
        assertNull(planner.nextDue())
    }

    // Total hours adds up every assignment.
    @Test
    fun totalHours() {
        val planner = samplePlanner()
        planner.logHours("Essay", 1.5)
        planner.logHours("Quiz", 1.0)
        assertEquals(2.5, planner.totalHours())
    }
}
