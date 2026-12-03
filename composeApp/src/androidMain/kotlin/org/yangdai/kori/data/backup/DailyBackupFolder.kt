package org.yangdai.kori.data.backup

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException
import java.time.LocalDate

internal class DailyBackupFolder(
    private val resolver: ContentResolver,
    private val tree: Uri
) {
    private val root = DocumentsContract.buildDocumentUriUsingTree(
        tree, DocumentsContract.getTreeDocumentId(tree)
    )

    fun writableFolderName(): String {
        val columns = arrayOf(Document.COLUMN_DISPLAY_NAME, Document.COLUMN_FLAGS)
        resolver.query(root, columns, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() &&
                cursor.getInt(1) and Document.FLAG_DIR_SUPPORTS_CREATE != 0
            ) {
                return cursor.getString(0)
            }
        }
        throw IOException("The backup folder is unavailable or read-only")
    }

    suspend fun save(date: LocalDate, createJson: suspend () -> String) {
        val files = listFiles()
        val name = dailyBackupName(date)
        val expired = backupsToDelete(files, date) { it.name }
        if (expired.any { it.flags and Document.FLAG_SUPPORTS_DELETE == 0 }) {
            throw IOException("The folder does not allow old backups to be removed")
        }

        // A previous run may have stopped before publishing its completed JSON.
        files.filter { it.name == PARTIAL_BACKUP_NAME }.forEach { delete(it.uri) }
        if (files.any { it.name == name }) {
            expired.forEach { delete(it.uri) }
            return
        }
        val json = createJson()
        val partial = DocumentsContract.createDocument(
            resolver, root, "application/json", PARTIAL_BACKUP_NAME
        ) ?: throw IOException("Could not create a temporary backup")
        try {
            val output = resolver.openOutputStream(partial, "wt")
                ?: throw IOException("Could not open the temporary backup")
            output.bufferedWriter().use { it.write(json) }

            val columns = arrayOf(Document.COLUMN_FLAGS)
            val canRename = resolver.query(partial, columns, null, null, null)?.use {
                it.moveToFirst() && it.getInt(0) and Document.FLAG_SUPPORTS_RENAME != 0
            } == true
            if (!canRename) throw IOException("The folder does not support publishing backups")

            // Keep room for the completed file only after the new JSON has been written.
            expired.forEach { delete(it.uri) }
            if (DocumentsContract.renameDocument(resolver, partial, name) == null) {
                throw IOException("Could not rename the temporary backup")
            }
        } catch (error: Exception) {
            runCatching { delete(partial) }
            throw error
        }
    }

    private fun listFiles(): List<BackupDocument> {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            tree, DocumentsContract.getTreeDocumentId(tree)
        )
        val columns = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_FLAGS
        )
        val cursor = resolver.query(children, columns, null, null, null)
            ?: throw IOException("Could not list the backup folder")
        return cursor.use {
            if (it.extras.getBoolean(DocumentsContract.EXTRA_LOADING) ||
                it.extras.getString(DocumentsContract.EXTRA_ERROR) != null
            ) {
                throw IOException("The backup folder is still loading")
            }
            buildList {
                while (it.moveToNext()) {
                    if (it.getString(2) == Document.MIME_TYPE_DIR) continue
                    val uri = DocumentsContract.buildDocumentUriUsingTree(tree, it.getString(0))
                    add(BackupDocument(uri, it.getString(1), it.getInt(3)))
                }
            }
        }
    }

    private fun delete(uri: Uri) {
        if (!DocumentsContract.deleteDocument(resolver, uri)) {
            throw IOException("Could not remove an old backup file")
        }
    }

    private data class BackupDocument(val uri: Uri, val name: String, val flags: Int)
}
