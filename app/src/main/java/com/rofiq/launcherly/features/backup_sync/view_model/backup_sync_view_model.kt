package com.rofiq.launcherly.features.backup_sync.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.backup_sync.model.BackupUiState
import com.rofiq.launcherly.features.backup_sync.service.BackupSyncService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class BackupSyncViewModel @Inject constructor(
    private val service: BackupSyncService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    init {
        refreshStatus()
    }

    fun refreshStatus() {
        val existing = service.readLatestBackup()
        _uiState.value = BackupUiState(
            accountLabel = service.currentAccountLabel(),
            hasBackup = existing != null,
            lastBackupSummary = existing?.let { service.formatSnapshotSummary(it) },
            statusMessage = _uiState.value.statusMessage,
            backupFilePath = service.backupFile().absolutePath
        )
    }

    fun exportBackup() {
        service.exportBackup().fold(
            onSuccess = { snapshot ->
                _uiState.update {
                    it.copy(
                        hasBackup = true,
                        lastBackupSummary = service.formatSnapshotSummary(snapshot),
                        statusMessage = "Backup saved successfully"
                    )
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(statusMessage = error.message ?: "Failed to export backup")
                }
            }
        )
    }

    fun restoreBackup(onRestored: () -> Unit) {
        service.restoreBackup().fold(
            onSuccess = { snapshot ->
                onRestored()
                _uiState.update {
                    it.copy(
                        hasBackup = true,
                        lastBackupSummary = service.formatSnapshotSummary(snapshot),
                        statusMessage = "Backup restored successfully"
                    )
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(statusMessage = error.message ?: "No backup found to restore")
                }
            }
        )
    }
}
