/*
 * Assignment.kt
 * Describes one assignment: its code, title, due date, study hours
 * and whether it is done. It also works out if it is due soon or overdue.
 */

// LocalDate holds a date with no time, like 2026-12-05.
import java.time.LocalDate
// ChronoUnit measures the gap between two dates.
import java.time.temporal.ChronoUnit

/** An assignment that is due within this many days counts as "Due soon". */
const val DUE_SOON_DAYS = 3

/**
 * One piece of school work. A data class gives us equals, copy and
 * a readable toString for free.
 */
data class Assignment(
    val code: Int,                  // val: the app gives this number once
    val title: String,              // val: the title never changes
    val dueDate: LocalDate,         // val: the due date never changes
    var hoursLogged: Double = 0.0,  // var: goes up as the user studies
    var done: Boolean = false       // var: becomes true when finished
) {
    /** Returns how many days are left. Negative means the date has passed. */
    fun daysLeft(today: LocalDate): Long = ChronoUnit.DAYS.between(today, dueDate)

    /**
     * Returns a word that describes where this assignment stands.
     * The first line of "when" that is true is the one that is used.
     */
    fun status(today: LocalDate): String = when {
        // Finished work is always "Done", even if its date has passed.
        done -> "Done"
        // Fewer than 0 days left means the date has passed.
        daysLeft(today) < 0 -> "Overdue"
        // Only a few days left.
        daysLeft(today) <= DUE_SOON_DAYS -> "Due soon"
        // Everything else is still far away.
        else -> "Upcoming"
    }
}
