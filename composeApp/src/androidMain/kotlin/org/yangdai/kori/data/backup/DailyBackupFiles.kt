package org.yangdai.kori.data.backup

import java.time.LocalDate
import java.time.format.DateTimeParseException

private const val BACKUP_PREFIX = "kori_daily_backup_"
private const val BACKUPS_TO_KEEP = 7
internal const val PARTIAL_BACKUP_NAME = "kori_daily_backup_pending.json"

internal fun dailyBackupName(date: LocalDate) = "$BACKUP_PREFIX$date.json"

internal fun <T> backupsToDelete(
    documents: Iterable<T>,
    today: LocalDate,
    nameOf: (T) -> String
): List<T> {
    val todayName = dailyBackupName(today)
    var foundToday = false
    return documents.mapNotNull { document ->
        val name = nameOf(document)
        if (!name.startsWith(BACKUP_PREFIX) || !name.endsWith(".json")) return@mapNotNull null
        val date = try {
            LocalDate.parse(name.removePrefix(BACKUP_PREFIX).removeSuffix(".json"))
        } catch (_: DateTimeParseException) {
            return@mapNotNull null
        }
        if (dailyBackupName(date) != name) return@mapNotNull null
        if (name == todayName && !foundToday) {
            foundToday = true
            return@mapNotNull null
        }
        document to date
    }.sortedByDescending { (_, date) -> if (date == today) LocalDate.MIN else date }
        // Reserve one slot for today's existing or staged backup.
        .drop(BACKUPS_TO_KEEP - 1)
        .map { it.first }
}
