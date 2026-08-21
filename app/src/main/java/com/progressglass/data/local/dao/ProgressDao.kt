package com.progressglass.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.progressglass.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress_status WHERE id = 0") fun observeStatus(): Flow<ProgressStatusEntity?>
    @Query("SELECT * FROM displayed_message WHERE id = 0") fun observeWidgetState(): Flow<DisplayedMessageEntity?>
    @Query("SELECT * FROM sync_metadata WHERE id = 0") fun observeSyncMetadata(): Flow<SyncMetadataEntity?>
    @Query("SELECT * FROM sync_metadata WHERE id = 0") suspend fun syncMetadata(): SyncMetadataEntity?
    @Query("SELECT * FROM progress_messages WHERE enabled = 1 AND level = :level") suspend fun enabledMessages(level: Int): List<ProgressMessageEntity>
    @Query("SELECT messageId FROM message_history WHERE level = :level ORDER BY shownAt DESC LIMIT :limit") suspend fun recentMessageIds(level: Int, limit: Int): List<String>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertStatus(status: ProgressStatusEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMessages(messages: List<ProgressMessageEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertDisplayedMessage(message: DisplayedMessageEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addHistory(history: MessageHistoryEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertSyncMetadata(metadata: SyncMetadataEntity)
    @Query("DELETE FROM message_history WHERE level = :level AND shownAt NOT IN (SELECT shownAt FROM message_history WHERE level = :level ORDER BY shownAt DESC LIMIT :keep)") suspend fun trimHistory(level: Int, keep: Int)
    @Query("DELETE FROM progress_messages") suspend fun clearMessages()
}
