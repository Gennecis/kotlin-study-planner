/*
 * Planner.kt
 * Holds the list of assignments and the actions on it: add, find,
 * log hours, mark as done, remove and see what is due next.
 */

import java.time.LocalDate

/**
 * Holds all the assignments and the actions the user can do on them.
 * The actions return true if they worked and false if they did not.
 */
class Planner {
    /** The list is private so only this class can change it. */
    private val assignments = mutableListOf<Assignment>()

    /** The code the next new assignment will get. var because it goes up. */
    private var nextCode = 1

    /** Returns a copy of the list with the earliest due date first. */
    fun all(): List<Assignment> = assignments.sortedBy { it.dueDate }

    /** Returns only the assignments that are not done, earliest first. */
    fun unfinished(): List<Assignment> = all().filter { !it.done }

    /**
     * Returns the assignment with this code, or null if there is none.
     * The ? in the return type means the answer is allowed to be null.
     */
    fun find(code: Int): Assignment? {
        // Look at each assignment one at a time.
        for (assignment in assignments) {
            // Is this the one we want?
            if (assignment.code == code) {
                return assignment
            }
        }
        // We reached the end without finding it.
        return null
    }

    /** Returns true if a title is already used, ignoring capital letters. */
    fun titleUsed(title: String): Boolean =
        // any is true if at least one item in the list matches.
        // "it" is the item being looked at.
        assignments.any { it.title.equals(title.trim(), ignoreCase = true) }

    /**
     * Adds a new assignment and gives it the next code.
     * Rejects blank titles and titles already used.
     */
    fun add(title: String, dueDate: LocalDate): Boolean =
        // Build the new assignment and put it in the list.
        restore(Assignment(nextCode, title.trim(), dueDate))

    /** Puts in an assignment that already has a code, like one from a file. */
    fun restore(assignment: Assignment): Boolean {
        // The code must be above 0 and not used by another assignment.
        if (assignment.code <= 0 || find(assignment.code) != null) {
            return false
        }
        // The title must have text and must not be taken already. || means "or".
        if (assignment.title.isBlank() || titleUsed(assignment.title)) {
            return false
        }
        // Hours must be a real number and not negative.
        if (!assignment.hoursLogged.isFinite() || assignment.hoursLogged < 0) {
            return false
        }
        // All checks passed, so put it in the list.
        assignments.add(assignment)
        // Make sure the next code is higher than every code used so far.
        nextCode = maxOf(nextCode, assignment.code + 1)
        return true
    }

    /** Adds study hours to an assignment. Hours must be a real number above 0. */
    fun logHours(code: Int, hours: Double): Boolean {
        // ?: means "if the left side is null, do the right side instead".
        // Look for the assignment. Stop and return false if it is not there.
        val assignment = find(code) ?: return false
        // Reject anything that is not a normal number above 0.
        if (!hours.isFinite() || hours <= 0) {
            return false
        }
        // += adds the new hours to the hours already there.
        assignment.hoursLogged += hours
        return true
    }

    /** Marks an assignment as done. */
    fun markDone(code: Int): Boolean {
        // Look for the assignment. Stop and return false if it is not there.
        val assignment = find(code) ?: return false
        // done is a var, so it can be changed.
        assignment.done = true
        return true
    }

    /** Takes an assignment out of the list. */
    fun remove(code: Int): Boolean {
        // Look for the assignment. Stop and return false if it is not there.
        val assignment = find(code) ?: return false
        // remove gives back true when the item was taken out.
        return assignments.remove(assignment)
    }

    /** Returns the earliest assignment that is not done, or null if none is left. */
    fun nextDue(): Assignment? = unfinished().firstOrNull()

    /** Returns the study hours of every assignment added together. */
    fun totalHours(): Double = assignments.sumOf { it.hoursLogged }
}
