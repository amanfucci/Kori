package org.yangdai.kori.data.backup

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DailyBackupFilesTest {
    private val today = LocalDate.of(2026, 6, 8)

    @Test
    fun keepsSixPreviousBackupsAndReservesTheSeventhSlotForToday() {
        val previous = (1L..8L).map { dailyBackupName(today.minusDays(it)) }
        assertEquals(previous.takeLast(2), backupsToDelete(previous.reversed(), today) { it })
        assertEquals(previous.takeLast(2), backupsToDelete(previous + dailyBackupName(today), today) { it })
    }

    @Test
    fun removesDuplicateDocumentsForToday() {
        val documents = listOf("first", "duplicate")
        assertEquals(listOf("duplicate"), backupsToDelete(documents, today) { dailyBackupName(today) })
    }

    @Test
    fun leavesManualBackupsAndUnrelatedFilesAlone() {
        val otherFiles = listOf(
            "kori_backup_1780880400000.json",
            "kori_daily_backup_2026-02-30.json",
            "kori_daily_backup_2026-01-01 (1).json",
            PARTIAL_BACKUP_NAME,
            "notes.json"
        )
        val previous = (1L..6L).map { dailyBackupName(today.minusDays(it)) }
        assertTrue(backupsToDelete(previous + otherFiles, today) { it }.isEmpty())
    }
}
