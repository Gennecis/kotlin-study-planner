/*
 * StorageTest.kt
 * Checks that Storage.kt saves and loads correctly, even with a damaged file.
 */

import java.io.File
import java.time.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for saving to a file and loading it back. */
class StorageTest {
    private val date = LocalDate.of(2026, 1, 10)

    /** A temporary folder so the tests never touch the real saved file. */
    private val folder: File = kotlin.io.path.createTempDirectory().toFile()
    private val file = File(folder, "planner.txt")

    /** Deletes the temporary folder after each test. */
    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    /** Everything comes back the same after saving and loading. */
    @Test
    fun saveThenLoad() {
        val planner = Planner()
        planner.add("Essay, part 1", date)
        planner.add("Quiz", date.plusDays(1))
        planner.logHours(1, 1.5)
        planner.markDone(2)
        savePlanner(planner, file)
        val loaded = Planner()
        assertEquals(0, loadPlanner(loaded, file))
        assertEquals(planner.all(), loaded.all())
    }

    /** Saving twice replaces the old file. */
    @Test
    fun saveReplacesOldFile() {
        val planner = Planner()
        planner.add("Essay", date)
        savePlanner(planner, file)
        planner.remove(1)
        savePlanner(planner, file)
        assertEquals("", file.readText())
    }

    /** No file yet is fine. The planner just starts empty. */
    @Test
    fun missingFileLoadsNothing() {
        val planner = Planner()
        assertEquals(0, loadPlanner(planner, file))
        assertEquals(0, planner.all().size)
    }

    /** Damaged lines are skipped and counted, and a backup copy is kept. */
    @Test
    fun badLinesAreSkippedAndBackedUp() {
        val text = "1\t2026-01-10\t2.0\tfalse\tEssay\nrubbish\n1\t2026-01-10\t2.0\tfalse\tCopy\n"
        file.writeText(text)
        val planner = Planner()
        assertEquals(2, loadPlanner(planner, file))
        assertEquals(listOf("Essay"), planner.all().map { it.title })
        assertEquals(text, File(folder, "planner.txt.bak").readText())
    }

    /** No backup is made when the file is healthy. */
    @Test
    fun goodFileMakesNoBackup() {
        file.writeText("1\t2026-01-10\t2.0\ttrue\tEssay\n")
        assertEquals(0, loadPlanner(Planner(), file))
        assertFalse(File(folder, "planner.txt.bak").exists())
    }

    /** Each kind of wrong value makes the line unreadable. */
    @Test
    fun fromLineRejectsBadValues() {
        assertNull(fromLine(""))
        assertNull(fromLine("x\t2026-01-10\t0.0\tfalse\tEssay"))
        assertNull(fromLine("1\t2026-02-30\t0.0\tfalse\tEssay"))
        assertNull(fromLine("1\t2026-01-10\tlots\tfalse\tEssay"))
        assertNull(fromLine("1\t2026-01-10\t0.0\tmaybe\tEssay"))
        assertTrue(fromLine("1\t2026-01-10\t0.0\tfalse\tEssay") != null)
    }
}
