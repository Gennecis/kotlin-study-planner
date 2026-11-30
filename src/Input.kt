/*
 * Input.kt
 * Checks what the user types and turns it into codes, hours and dates.
 * Bad input gives null instead of crashing the app.
 */

// LocalDate holds a date with no time.
import java.time.LocalDate
// The error Java raises when text is not a real date.
import java.time.format.DateTimeParseException

/** Turns typed text into hours. Returns null if it is not a number above 0. */
fun parseHours(text: String): Double? {
    // toDoubleOrNull gives null instead of crashing on bad text.
    val hours = text.trim().toDoubleOrNull() ?: return null
    // isFinite rejects odd values like NaN (not a number) and Infinity.
    return if (hours.isFinite() && hours > 0) hours else null
}

/**
 * Turns typed text into an assignment code. Returns null if it is not a
 * whole number above 0.
 */
fun parseCode(text: String): Int? {
    // trim removes spaces. toIntOrNull gives null if it is not a whole number.
    // ?: return null means "if it is null, stop here and return null".
    val code = text.trim().toIntOrNull() ?: return null
    // In Kotlin, if can give back a value.
    return if (code > 0) code else null
}

/** Turns typed text like 2026-12-05 into a date. Returns null if it is not real. */
fun parseDate(text: String): LocalDate? {
    // try is an expression in Kotlin, so it gives back a value.
    return try {
        // Try to read the text as a date.
        LocalDate.parse(text.trim())
    } catch (e: DateTimeParseException) {
        // Not a real date, so return null instead of crashing.
        null
    }
}

/** Turns a number of days into words. */
fun describeDays(days: Long): String = when (days) {
    // The L means the number is a Long, a whole number that can be very big.
    0L -> "due today"
    1L -> "1 day left"
    // A negative number means the date has passed.
    -1L -> "1 day late"
    // $days puts the value of days inside the text.
    else -> if (days > 0) "$days days left" else "${-days} days late"
}
