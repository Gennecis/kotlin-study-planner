import java.time.LocalDate
import java.time.format.DateTimeParseException

// Turns typed text into hours. Returns null if it is not a number above 0.
fun parseHours(text: String): Double? {
    // toDoubleOrNull gives null instead of crashing on bad text.
    val hours = text.trim().toDoubleOrNull() ?: return null
    return if (hours.isFinite() && hours > 0) hours else null
}

// Turns typed text like 2026-12-05 into a date. Returns null if it is not real.
fun parseDate(text: String): LocalDate? {
    // try is an expression in Kotlin, so it gives back a value.
    return try {
        LocalDate.parse(text.trim())
    } catch (e: DateTimeParseException) {
        null
    }
}

// Turns a number of days into words.
fun describeDays(days: Long): String = when (days) {
    0L -> "due today"
    1L -> "1 day left"
    -1L -> "1 day late"
    else -> if (days > 0) "$days days left" else "${-days} days late"
}
