/*
 * Storage.kt
 * Saves the assignments to a text file and loads them back,
 * so they are still there when the app is opened again.
 */

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Turns an assignment into one line of text with tabs between the values. */
fun toLine(assignment: Assignment): String =
    // \t is a tab. It separates one value from the next.
    "${assignment.code}\t${assignment.dueDate}\t${assignment.hoursLogged}\t" +
        "${assignment.done}\t${assignment.title}"

/**
 * Turns one line of text back into an assignment.
 * Returns null if the line is damaged.
 */
fun fromLine(line: String): Assignment? {
    // The title is last, so limit = 5 keeps it whole even if it has a tab.
    // Cut the line into pieces at each tab.
    val parts = line.split("\t", limit = 5)
    // A good line has exactly 5 pieces.
    if (parts.size != 5) {
        return null
    }
    // Read each piece. Stop and return null if any piece is wrong.
    val code = parseCode(parts[0]) ?: return null
    val dueDate = parseDate(parts[1]) ?: return null
    val hours = parts[2].toDoubleOrNull() ?: return null
    val done = parts[3].toBooleanStrictOrNull() ?: return null
    // Every piece was fine, so build the assignment.
    return Assignment(code, parts[4], dueDate, hours, done)
}

/** Saves every assignment to the file. */
fun savePlanner(planner: Planner, file: File) {
    // Write a temporary file first, then swap it in. If the power goes out
    // in the middle of writing, the old file is still there.
    val temp = File(file.path + ".tmp")
    // Turn each assignment into a line and join the lines into one text.
    temp.writeText(planner.all().joinToString("") { toLine(it) + "\n" })
    // Replace the old file with the new one.
    Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
}

/** Loads the file into the planner. Returns how many damaged lines were skipped. */
fun loadPlanner(planner: Planner, file: File): Int {
    // The first time the app runs there is no file yet.
    if (!file.exists()) {
        return 0
    }
    var skipped = 0
    // Read the file one line at a time.
    for (line in file.readLines()) {
        val assignment = fromLine(line)
        // Count the line as skipped if it is damaged or not allowed.
        if (assignment == null || !planner.restore(assignment)) {
            // ++ adds 1.
            skipped++
        }
    }
    // Keep a copy of the damaged file so nothing is lost for good.
    if (skipped > 0) {
        file.copyTo(File(file.path + ".bak"), overwrite = true)
    }
    return skipped
}
