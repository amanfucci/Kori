package org.yangdai.kori.presentation.component.setting.detail

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.yangdai.kori.R
import org.yangdai.kori.data.backup.DailyBackupSettings
import org.yangdai.kori.presentation.component.setting.DetailPaneItem

@Composable
internal actual fun DailyBackupSetting() {
    val context = LocalContext.current.applicationContext
    val state by remember(context) { DailyBackupSettings.state(context) }
        .collectAsStateWithLifecycle(DailyBackupSettings.State())
    val folderName = state.folderName
    val scope = rememberCoroutineScope()
    var configuring by rememberSaveable { mutableStateOf(false) }
    var updateFailed by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    fun updateFolder(folder: Uri?) {
        scope.launch {
            saving = true
            updateFailed = false
            try {
                DailyBackupSettings.setFolder(context, folder)
                configuring = false
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                updateFailed = true
            } finally {
                saving = false
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        if (it != null) updateFolder(it)
    }

    DetailPaneItem(
        modifier = Modifier.padding(bottom = 8.dp),
        title = stringResource(R.string.daily_backup),
        description = when {
            state.failed -> stringResource(R.string.daily_backup_failed)
            folderName != null -> stringResource(R.string.daily_backup_folder, folderName)
            else -> stringResource(R.string.daily_backup_description)
        },
        icon = Icons.Outlined.Schedule,
        onClick = { configuring = true }
    )

    if (configuring) {
        AlertDialog(
            onDismissRequest = { if (!saving) configuring = false },
            title = { Text(stringResource(R.string.daily_backup)) },
            text = {
                Text(
                    if (updateFailed) stringResource(R.string.daily_backup_update_failed)
                    else stringResource(R.string.daily_backup_description)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !saving,
                    onClick = { folderPicker.launch(null) }
                ) {
                    Text(stringResource(R.string.daily_backup_choose_folder))
                }
            },
            dismissButton = {
                if (folderName != null) {
                    TextButton(enabled = !saving, onClick = { updateFolder(null) }) {
                        Text(stringResource(R.string.daily_backup_turn_off))
                    }
                }
            }
        )
    }
}
