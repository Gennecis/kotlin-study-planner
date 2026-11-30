import java.time.LocalDate

// Holds all the assignments and the actions the user can do on them.
// The actions return true if they worked and false if they did not.
class Planner {
    // The list is private so only this class can change it.
    private val assignments = mutableListOf<Assignment>()

    // Returns a copy of the list with the earliest due date first.
    fun all(): List<Assignment> = assignments.sortedBy { it.dueDate }

    // Returns the assignment with this title, or null if there is none.
    // The ? in the return type means the answer is allowed to be null.
    fun find(title: String): Assignment? {
        // Look at each assignment one at a time.
        for (assignment in assignments) {
            // Compare titles without caring about capital letters.
            if (assignment.title.equals(title.trim(), ignoreCase = true)) {
                return assignment
            }
        }
        // We reached the end without finding it.
        return null
    }

    // Adds a new assignment. Rejects blank titles and titles already used.
    fun add(title: String, dueDate: LocalDate): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || find(cleanTitle) != null) {
            return false
        }
        assignments.add(Assignment(cleanTitle, dueDate))
        return true
    }

    // Adds study hours to an assignment. Hours must be a real number above 0.
    fun logHours(title: String, hours: Double): Boolean {
        // ?: means "if the left side is null, do the right side instead".
        val assignment = find(title) ?: return false
        if (!hours.isFinite() || hours <= 0) {
            return false
        }
        assignment.hoursLogged += hours
        return true
    }

    // Marks an assignment as done.
    fun markDone(title: String): Boolean {
        val assignment = find(title) ?: return false
        assignment.done = true
        return true
    }

    // Takes an assignment out of the list.
    fun remove(title: String): Boolean {
        val assignment = find(title) ?: return false
        return assignments.remove(assignment)
    }

    // Returns the earliest assignment that is not done, or null if none is left.
    fun nextDue(): Assignment? = all().firstOrNull { !it.done }

    // Returns the study hours of every assignment added together.
    fun totalHours(): Double = assignments.sumOf { it.hoursLogged }
}
