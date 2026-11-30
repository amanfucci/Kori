package org.yangdai.kori.presentation.screen.settings

import kotlinx.serialization.json.Json
import org.yangdai.kori.data.local.entity.FolderEntity
import org.yangdai.kori.data.local.entity.NoteEntity
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BackupDataTest {
    @Test
    fun dailyJsonUsesExistingRestoreFormat() {
        val folder = FolderEntity(id = "folder", name = "Caffè")
        val note = NoteEntity(
            id = "note",
            title = "Résumé",
            content = "こんにちは",
            folderId = folder.id,
            isDeleted = true,
            isTemplate = true
        )
        val backup = Json.decodeFromString<BackupData>(
            encodeBackupJson(listOf(note), listOf(folder))
        )

        val savedNote = backup.notes.single()
        assertEquals(note.title, Base64.decode(savedNote.title).decodeToString())
        assertEquals(note.content, Base64.decode(savedNote.content).decodeToString())
        assertEquals(folder.name, Base64.decode(backup.folders.single().name).decodeToString())
        assertEquals(folder.id, savedNote.folderId)
        assertTrue(savedNote.isDeleted)
        assertTrue(savedNote.isTemplate)
    }
}
