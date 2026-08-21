package com.progressglass.domain.repository

import com.progressglass.domain.model.ProgressMessage
import com.progressglass.domain.model.ProgressStatus
import com.progressglass.domain.model.SyncState
import com.progressglass.domain.model.SyncError
import com.progressglass.domain.model.WidgetState
import com.progressglass.domain.model.ProgressLevel
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observeStatus(): Flow<ProgressStatus?>
    fun observeWidgetState(): Flow<WidgetState?>
    fun observeSyncState(): Flow<SyncState>
    suspend fun saveStatus(status: ProgressStatus)
    suspend fun replaceMessages(messages: List<ProgressMessage>)
    suspend fun persistSheetSnapshot(status: ProgressStatus, messages: List<ProgressMessage>)
    suspend fun enabledMessages(level: ProgressLevel): List<ProgressMessage>
    suspend fun recentMessageIds(level: ProgressLevel, limit: Int = 5): List<String>
    suspend fun saveDisplayedMessage(state: WidgetState)
    suspend fun recordSyncAttempt(success: Boolean, error: SyncError? = null)
}
