package com.progressglass.data.repository

import androidx.room.withTransaction
import com.progressglass.data.local.ProgressDatabase
import com.progressglass.data.local.toDomain
import com.progressglass.data.local.toEntity
import com.progressglass.domain.model.*
import com.progressglass.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProgressRepositoryImpl @Inject constructor(private val database: ProgressDatabase) : ProgressRepository {
    private val dao = database.progressDao()
    override fun observeStatus(): Flow<ProgressStatus?> = dao.observeStatus().map { it?.toDomain() }
    override fun observeWidgetState(): Flow<WidgetState?> = dao.observeWidgetState().map { it?.toDomain() }
    override fun observeSyncState(): Flow<SyncState> = dao.observeSyncMetadata().map { SyncState(it?.lastAttemptAt?.let(java.time.Instant::ofEpochMilli), it?.lastSuccessAt?.let(java.time.Instant::ofEpochMilli), when (it?.errorType) { "SHEET_UNAVAILABLE" -> SyncError.SheetUnavailable; "INVALID_DATA" -> SyncError.InvalidData; null -> null; else -> SyncError.Unknown }) }
    override suspend fun saveStatus(status: ProgressStatus) = dao.upsertStatus(status.toEntity())
    override suspend fun replaceMessages(messages: List<ProgressMessage>) = database.withTransaction { dao.clearMessages(); dao.insertMessages(messages.map { it.toEntity() }) }
    override suspend fun persistSheetSnapshot(status: ProgressStatus, messages: List<ProgressMessage>) = database.withTransaction {
        dao.upsertStatus(status.toEntity()); dao.clearMessages(); dao.insertMessages(messages.map { it.toEntity() })
    }
    override suspend fun enabledMessages(level: ProgressLevel): List<ProgressMessage> = dao.enabledMessages(level.value).map { it.toDomain() }
    override suspend fun recentMessageIds(level: ProgressLevel, limit: Int): List<String> = dao.recentMessageIds(level.value, limit)
    override suspend fun saveDisplayedMessage(state: WidgetState) = database.withTransaction {
        dao.upsertDisplayedMessage(state.toEntity())
        if (state.messageId != null && state.level != null) {
            dao.addHistory(com.progressglass.data.local.entity.MessageHistoryEntity(state.messageId, state.level.value, state.generatedAt.toEpochMilli()))
            dao.trimHistory(state.level.value, 5)
        }
    }
    override suspend fun recordSyncAttempt(success: Boolean, error: SyncError?) {
        val now = java.time.Instant.now().toEpochMilli()
        val previous = dao.syncMetadata()
        dao.upsertSyncMetadata(com.progressglass.data.local.entity.SyncMetadataEntity(
            lastAttemptAt = now,
            lastSuccessAt = if (success) now else previous?.lastSuccessAt,
            errorType = when (error) { SyncError.SheetUnavailable -> "SHEET_UNAVAILABLE"; SyncError.InvalidData -> "INVALID_DATA"; SyncError.Unknown -> "UNKNOWN"; null -> null },
        ))
    }
}
