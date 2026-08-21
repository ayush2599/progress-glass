package com.progressglass.feature.home

import androidx.lifecycle.ViewModel
import android.util.Log
import com.progressglass.BuildConfig
import androidx.lifecycle.viewModelScope
import com.progressglass.domain.model.ProgressStatus
import com.progressglass.domain.model.SheetError
import com.progressglass.domain.model.SyncState
import com.progressglass.domain.model.WidgetState
import com.progressglass.domain.repository.ProgressRepository
import com.progressglass.domain.usecase.ConnectSheetUseCase
import com.progressglass.data.settings.SheetSettings
import com.progressglass.background.WorkScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgressUiState(
    val status: ProgressStatus? = null,
    val message: WidgetState? = null,
    val sync: SyncState? = null,
    val sheetUrl: String? = null,
    val syncIntervalMinutes: Long = 30,
    val rotationIntervalMinutes: Long = 120,
    val isConnecting: Boolean = false,
    val connectionError: String? = null,
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val repository: ProgressRepository,
    private val connectSheet: ConnectSheetUseCase,
    private val sheetSettings: SheetSettings,
    private val workScheduler: WorkScheduler,
) : ViewModel() {
    private val connection = kotlinx.coroutines.flow.MutableStateFlow(ConnectionState())
    private val progressSnapshot = combine(
        repository.observeStatus(), repository.observeWidgetState(), repository.observeSyncState(),
    ) { status, message, sync -> ProgressSnapshot(status, message, sync) }
    private val preferences = combine(
        sheetSettings.configuration, sheetSettings.syncIntervalMinutes, sheetSettings.rotationIntervalMinutes,
    ) { config, syncMinutes, rotationMinutes -> Preferences(config?.originalUrl, syncMinutes, rotationMinutes) }

    val uiState: StateFlow<ProgressUiState> = combine(progressSnapshot, preferences, connection) { snapshot, preferences, connecting ->
        ProgressUiState(snapshot.status, snapshot.message, snapshot.sync, preferences.sheetUrl, preferences.syncMinutes, preferences.rotationMinutes, connecting.loading, connecting.error)
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    fun connect(url: String) = viewModelScope.launch {
        connection.value = ConnectionState(loading = true)
        runCatching { connectSheet(url) }
            .onSuccess { connection.value = ConnectionState() }
            .onFailure { failure ->
                if (BuildConfig.DEBUG) Log.e("ProgressGlass", "Sheet connection failed", failure)
                connection.value = ConnectionState(error = (failure as? SheetError)?.userMessage ?: "Something went wrong. Please try again.")
            }
    }

    fun saveSchedule(syncMinutes: Long, rotationMinutes: Long) = viewModelScope.launch {
        sheetSettings.saveIntervals(syncMinutes, rotationMinutes)
        workScheduler.schedule(syncMinutes, rotationMinutes)
    }

    fun syncNow() = workScheduler.syncNow()

    private data class ConnectionState(val loading: Boolean = false, val error: String? = null)
    private data class ProgressSnapshot(val status: ProgressStatus?, val message: WidgetState?, val sync: SyncState?)
    private data class Preferences(val sheetUrl: String?, val syncMinutes: Long, val rotationMinutes: Long)
}
