/*
 * Main.kt
 * Starts the app. Shows the menu, asks the user questions
 * and calls the other files to do the work.
 */

// Used to work with files on the computer.
import java.io.File
// The error raised when reading or writing a file fails.
import java.io.IOException
// LocalDate holds a date with no time.
import java.time.LocalDate

/** The file the assignments are saved in. */
val saveFile = File("planner.txt")

/**
 * Shows a question and returns what the user typed.
 * Returns null if there is no more input (for example Ctrl+D).
 */
fun ask(question: String): String? {
    // print stays on the same line, println moves to a new line.
    print(question)
    // Wait for the user to type a line and press Enter.
    return readlnOrNull()
}

/**
 * Keeps asking for a date until the user types a real one.
 * Returns null if there is no more input.
 */
fun askDate(): LocalDate? {
    // Repeat until a return line ends the function.
    while (true) {
        // Ask, and stop if there is no more input.
        val text = ask("Due date (YYYY-MM-DD): ") ?: return null
        // date is null if the text is not a real date.
        val date = parseDate(text)
        // Inside this if, Kotlin knows date is not null.
        if (date != null) {
            return date
        }
        // Only reached when the date was wrong, so the loop asks again.
        println("That is not a real date. Example: 2026-12-05")
    }
}

/**
 * Keeps asking for hours until the user types a number above 0.
 * Returns null if there is no more input.
 */
fun askHours(): Double? {
    // Repeat until a return line ends the function.
    while (true) {
        // Ask, and stop if there is no more input.
        val text = ask("Hours studied: ") ?: return null
        // hours is null if the text is not a number above 0.
        val hours = parseHours(text)
        if (hours != null) {
            return hours
        }
        // Only reached when the hours were wrong, so the loop asks again.
        println("Please type a number above 0. Example: 1.5")
    }
}

/** Returns one line of text that describes an assignment. */
fun describe(assignment: Assignment, today: LocalDate): String {
    // ${ } puts a value inside the text.
    val line = "${assignment.code}. [${assignment.status(today)}] ${assignment.title}, " +
        "due ${assignment.dueDate}, ${assignment.hoursLogged} hours"
    // Finished work does not need a countdown.
    return if (assignment.done) line else "$line (${describeDays(assignment.daysLeft(today))})"
}

/** Prints every assignment and the total hours. */
fun showAll(planner: Planner, today: LocalDate) {
    // Get the assignments, earliest due date first.
    val list = planner.all()
    // Nothing to show, so say so and leave the function.
    if (list.isEmpty()) {
        println("No assignments yet.")
        return
    }
    // Print each assignment on its own line.
    for (assignment in list) {
        println(describe(assignment, today))
    }
    // Finish with the hours of every assignment added up.
    println("Total study hours: ${planner.totalHours()}")
}

/** Prints the assignment that is due next. */
fun showNext(planner: Planner, today: LocalDate) {
    // next is null when everything is done.
    val next = planner.nextDue()
    if (next == null) {
        println("Nothing left to do.")
    } else {
        println("Next: ${describe(next, today)}")
    }
}

/** Asks for a title and a date, then adds the assignment. */
fun addAssignment(planner: Planner) {
    val title = ask("Title: ") ?: return
    // Check the title first so the user does not type a date for nothing.
    if (title.isBlank()) {
        println("The title cannot be empty.")
        return
    }
    if (planner.titleUsed(title)) {
        println("That title is already used.")
        return
    }
    // Ask for the date, and stop if there is no more input.
    val date = askDate() ?: return
    // Everything is fine, so add it.
    planner.add(title, date)
    println("Added.")
}

/**
 * Shows a list of assignments and lets the user pick one by its code.
 * Returns null if the list is empty or the user goes back.
 */
fun choose(list: List<Assignment>, today: LocalDate): Assignment? {
    // Nothing to show, so say so and leave the function.
    if (list.isEmpty()) {
        println("No assignments to choose from.")
        return null
    }
    // Print each assignment on its own line.
    for (assignment in list) {
        println(describe(assignment, today))
    }
    // Repeat until a return line ends the function.
    while (true) {
        // Ask for the code, and stop if there is no more input.
        val text = ask("Code (0 to go back): ") ?: return null
        // 0 means the user changed their mind.
        if (text.trim() == "0") {
            return null
        }
        // code is null if the text is not a whole number above 0.
        val code = parseCode(text)
        // Only accept a code that is in the list on the screen.
        val found = list.firstOrNull { it.code == code }
        if (found != null) {
            return found
        }
        println("Please type one of the codes in the list.")
    }
}

/** Asks which assignment was studied and for how long. */
fun logStudy(planner: Planner, today: LocalDate) {
    // Let the user pick one. Stop if they go back.
    val assignment = choose(planner.all(), today) ?: return
    // Ask for the hours, and stop if there is no more input.
    val hours = askHours() ?: return
    // Add the hours to the chosen assignment.
    planner.logHours(assignment.code, hours)
    println("Hours logged for ${assignment.title}.")
}

/** Asks which assignment is finished. Only shows the ones that are not done. */
fun finishAssignment(planner: Planner, today: LocalDate) {
    // Let the user pick one. Stop if they go back.
    val assignment = choose(planner.unfinished(), today) ?: return
    // Mark the chosen assignment as done.
    planner.markDone(assignment.code)
    println("${assignment.title} is marked as done.")
}

/** Asks which assignment to remove. */
fun removeAssignment(planner: Planner, today: LocalDate) {
    // Let the user pick one. Stop if they go back.
    val assignment = choose(planner.all(), today) ?: return
    // Take the chosen assignment out of the list.
    planner.remove(assignment.code)
    println("${assignment.title} is removed.")
}

/** Saves the assignments and tells the user if it did not work. */
fun save(planner: Planner) {
    try {
        // Try to write the file.
        savePlanner(planner, saveFile)
    } catch (e: IOException) {
        println("Could not save: ${e.message}")
    }
}

/** Loads the saved assignments. Returns false if the file cannot be read. */
fun load(planner: Planner): Boolean {
    try {
        // Try to read the file and count the damaged lines.
        val skipped = loadPlanner(planner, saveFile)
        if (skipped > 0) {
            println("Skipped $skipped damaged lines. The old file is in $saveFile.bak")
        }
        return true
    } catch (e: IOException) {
        println("Could not read $saveFile: ${e.message}")
        return false
    }
}

/** Prints the list of things the user can do. */
fun showMenu() {
    // An empty line to separate the menu from the text above it.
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

/** The program starts here. */
fun main() {
    // Make an empty planner.
    val planner = Planner()
    // Stop here if loading fails, so we never save over a file we could not read.
    if (!load(planner)) {
        return
    }
    // var because it changes to false when the user quits.
    var running = true
    // Show the menu again and again until the user quits.
    while (running) {
        showMenu()
        // No more input is treated the same as choosing to quit.
        val choice = ask("Choose: ")?.trim() ?: "7"
        // Get the date each time in case the app is left open past midnight.
        val today = LocalDate.now()
        // when picks the action that matches what the user typed.
        when (choice) {
            "1" -> addAssignment(planner)
            "2" -> showAll(planner, today)
            "3" -> logStudy(planner, today)
            "4" -> finishAssignment(planner, today)
            "5" -> removeAssignment(planner, today)
            "6" -> showNext(planner, today)
            "7" -> running = false
            // Anything that is not in the menu.
            else -> println("Please choose a number from 1 to 7.")
        }
        // Save after every action so closing the app does not lose anything.
        save(planner)
    }
    println("Goodbye.")
}
