package org.yangdai.kori.data.backup

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.datastore.preferences.core.edit
import androidx.room.deferredTransaction
import androidx.room.useReaderConnection
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import org.yangdai.kori.data.dataStore
import org.yangdai.kori.data.local.AppDatabase
import org.yangdai.kori.presentation.screen.settings.encodeBackupJson

class DailyBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        DailyBackupSettings.lock.withLock {
            val context = applicationContext
            try {
                val folder = context.dataStore.data.first()[DailyBackupSettings.folderUri]
                    ?: return@withLock Result.success()
                val database = GlobalContext.get().get<AppDatabase>()
                DailyBackupFolder(context.contentResolver, folder.toUri()).save(LocalDate.now()) {
                    val (notes, folders) = database.useReaderConnection { connection ->
                        connection.deferredTransaction {
                            val notes = database.noteDao().getNotesForBackup()
                            notes to database.folderDao().getFoldersForBackup()
                        }
                    }
                    encodeBackupJson(notes, folders)
                }
                context.dataStore.edit { it.remove(DailyBackupSettings.failed) }
                Result.success()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.w("DailyBackupWorker", "Daily backup could not be completed", error)
                try {
                    context.dataStore.edit { it[DailyBackupSettings.failed] = true }
                } catch (storageError: java.io.IOException) {
                    Log.w("DailyBackupWorker", "Could not save backup status", storageError)
                }
                Result.retry()
            }
        }
    }
}
