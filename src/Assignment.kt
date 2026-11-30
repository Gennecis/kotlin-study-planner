import java.time.LocalDate
import java.time.temporal.ChronoUnit

// An assignment that is due within this many days counts as "Due soon".
const val DUE_SOON_DAYS = 3

// One piece of school work. A data class gives us equals, copy and
// a readable toString for free.
data class Assignment(
    val title: String,              // val: the title never changes
    val dueDate: LocalDate,         // val: the due date never changes
    var hoursLogged: Double = 0.0,  // var: goes up as the user studies
    var done: Boolean = false       // var: becomes true when finished
) {
    // Returns how many days are left. Negative means the date has passed.
    fun daysLeft(today: LocalDate): Long = ChronoUnit.DAYS.between(today, dueDate)

    // Returns a word that describes where this assignment stands.
    // The first line of "when" that is true is the one that is used.
    fun status(today: LocalDate): String = when {
        done -> "Done"
        daysLeft(today) < 0 -> "Overdue"
        daysLeft(today) <= DUE_SOON_DAYS -> "Due soon"
        else -> "Upcoming"
    }
}
