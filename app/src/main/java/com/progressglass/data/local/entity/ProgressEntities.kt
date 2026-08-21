package com.progressglass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_status")
data class ProgressStatusEntity(@PrimaryKey val id: Int = 0, val level: Int, val progressValue: Double?, val progressLabel: String?, val note: String?, val sourceUpdatedAt: Long?, val syncedAt: Long)

@Entity(tableName = "progress_messages")
data class ProgressMessageEntity(@PrimaryKey val id: String, val level: Int, val text: String, val tone: String?, val weight: Int, val enabled: Boolean)

@Entity(tableName = "displayed_message")
data class DisplayedMessageEntity(@PrimaryKey val id: Int = 0, val messageId: String?, val text: String, val level: Int?, val progressValue: Double?, val progressLabel: String?, val generatedAt: Long)

@Entity(tableName = "message_history", primaryKeys = ["messageId", "shownAt"])
data class MessageHistoryEntity(val messageId: String, val level: Int, val shownAt: Long)

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(@PrimaryKey val id: Int = 0, val lastAttemptAt: Long?, val lastSuccessAt: Long?, val errorType: String?)
