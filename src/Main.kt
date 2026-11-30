import java.time.LocalDate

// Shows a question and returns what the user typed.
// Returns null if there is no more input (for example Ctrl+D).
fun ask(question: String): String? {
    print(question)
    return readlnOrNull()
}

// Keeps asking for a date until the user types a real one.
// Returns null if there is no more input.
fun askDate(): LocalDate? {
    while (true) {
        val text = ask("Due date (YYYY-MM-DD): ") ?: return null
        val date = parseDate(text)
        // Inside this if, Kotlin knows date is not null.
        if (date != null) {
            return date
        }
        println("That is not a real date. Example: 2026-12-05")
    }
}

// Keeps asking for hours until the user types a number above 0.
// Returns null if there is no more input.
fun askHours(): Double? {
    while (true) {
        val text = ask("Hours studied: ") ?: return null
        val hours = parseHours(text)
        if (hours != null) {
            return hours
        }
        println("Please type a number above 0. Example: 1.5")
    }
}

// Returns one line of text that describes an assignment.
fun describe(assignment: Assignment, today: LocalDate): String {
    val line = "[${assignment.status(today)}] ${assignment.title}, " +
        "due ${assignment.dueDate}, ${assignment.hoursLogged} hours"
    // Finished work does not need a countdown.
    return if (assignment.done) line else "$line (${describeDays(assignment.daysLeft(today))})"
}

// Prints every assignment and the total hours.
fun showAll(planner: Planner, today: LocalDate) {
    val list = planner.all()
    if (list.isEmpty()) {
        println("No assignments yet.")
        return
    }
    for (assignment in list) {
        println(describe(assignment, today))
    }
    println("Total study hours: ${planner.totalHours()}")
}

// Prints the assignment that is due next.
fun showNext(planner: Planner, today: LocalDate) {
    val next = planner.nextDue()
    if (next == null) {
        println("Nothing left to do.")
    } else {
        println("Next: ${describe(next, today)}")
    }
}

// Asks for a title and a date, then adds the assignment.
fun addAssignment(planner: Planner) {
    val title = ask("Title: ") ?: return
    // Check the title first so the user does not type a date for nothing.
    if (title.isBlank()) {
        println("The title cannot be empty.")
        return
    }
    if (planner.find(title) != null) {
        println("That title is already used.")
        return
    }
    val date = askDate() ?: return
    planner.add(title, date)
    println("Added.")
}

// Asks for a title and returns it if an assignment has it, or null if not.
fun askExistingTitle(planner: Planner): String? {
    val title = ask("Title: ") ?: return null
    if (planner.find(title) == null) {
        println("No assignment with that title.")
        return null
    }
    return title
}

// Asks which assignment was studied and for how long.
fun logStudy(planner: Planner) {
    val title = askExistingTitle(planner) ?: return
    val hours = askHours() ?: return
    planner.logHours(title, hours)
    println("Hours logged.")
}

// Asks which assignment is finished.
fun finishAssignment(planner: Planner) {
    val title = askExistingTitle(planner) ?: return
    planner.markDone(title)
    println("Marked as done.")
}

// Asks which assignment to remove.
fun removeAssignment(planner: Planner) {
    val title = askExistingTitle(planner) ?: return
    planner.remove(title)
    println("Removed.")
}

// Prints the list of things the user can do.
fun showMenu() {
    println()
    println("Study Planner")
    println("1. Add an assignment")
    println("2. List assignments")
    println("3. Log study hours")
    println("4. Mark as done")
    println("5. Remove an assignment")
    println("6. What is due next")
    println("7. Quit")
}

// The program starts here.
fun main() {
    val planner = Planner()
    // var because it changes to false when the user quits.
    var running = true
    while (running) {
        showMenu()
        // No more input is treated the same as choosing to quit.
        val choice = ask("Choose: ")?.trim() ?: "7"
        // Get the date each time in case the app is left open past midnight.
        val today = LocalDate.now()
        when (choice) {
            "1" -> addAssignment(planner)
            "2" -> showAll(planner, today)
            "3" -> logStudy(planner)
            "4" -> finishAssignment(planner)
            "5" -> removeAssignment(planner)
            "6" -> showNext(planner, today)
            "7" -> running = false
            else -> println("Please choose a number from 1 to 7.")
        }
    }
    println("Goodbye.")
}
