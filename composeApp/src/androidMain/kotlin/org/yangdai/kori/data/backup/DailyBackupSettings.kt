package org.yangdai.kori.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.yangdai.kori.data.dataStore

internal object DailyBackupSettings {
    private const val WORK_NAME = "daily-kori-backup"
    private const val ACCESS_FLAGS =
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    internal val lock = Mutex()
    internal val folderUri = stringPreferencesKey("daily_backup_folder_uri")
    internal val failed = booleanPreferencesKey("daily_backup_failed")
    private val folderName = stringPreferencesKey("daily_backup_folder_name")

    fun state(context: Context) = context.dataStore.data.map {
        State(it[folderName], it[failed] == true)
    }

    suspend fun setFolder(context: Context, folder: Uri?) = withContext(Dispatchers.IO + NonCancellable) {
        lock.withLock {
            val resolver = context.contentResolver
            val oldFolder = context.dataStore.data.first()[folderUri]?.toUri()
            val work = WorkManager.getInstance(context)
            if (folder == null) {
                context.dataStore.edit {
                    it.remove(folderUri)
                    it.remove(folderName)
                    it.remove(failed)
                }
                work.cancelUniqueWork(WORK_NAME).await()
            } else {
                resolver.takePersistableUriPermission(folder, ACCESS_FLAGS)
                try {
                    val name = DailyBackupFolder(resolver, folder).writableFolderName()
                    work.enqueueUniquePeriodicWork(
                        WORK_NAME,
                        ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                        PeriodicWorkRequestBuilder<DailyBackupWorker>(1, TimeUnit.DAYS).build()
                    ).await()
                    context.dataStore.edit {
                        it[folderUri] = folder.toString()
                        it[folderName] = name
                        it.remove(failed)
                    }
                } catch (error: Exception) {
                    if (folder != oldFolder) {
                        runCatching { resolver.releasePersistableUriPermission(folder, ACCESS_FLAGS) }
                    }
                    throw error
                }
            }
            if (oldFolder != null && oldFolder != folder) {
                runCatching { resolver.releasePersistableUriPermission(oldFolder, ACCESS_FLAGS) }
            }
        }
    }

    data class State(val folderName: String? = null, val failed: Boolean = false)
}
