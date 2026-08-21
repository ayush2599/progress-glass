package com.progressglass.data.local

import com.progressglass.data.local.entity.*
import com.progressglass.domain.model.*
import java.time.Instant

fun ProgressStatusEntity.toDomain() = ProgressStatus(ProgressLevel.fromValue(level)!!, progressValue, progressLabel, note, sourceUpdatedAt?.let(Instant::ofEpochMilli), Instant.ofEpochMilli(syncedAt))
fun ProgressStatus.toEntity() = ProgressStatusEntity(level = level.value, progressValue = progressValue, progressLabel = progressLabel, note = note, sourceUpdatedAt = sourceUpdatedAt?.toEpochMilli(), syncedAt = syncedAt.toEpochMilli())
fun ProgressMessage.toEntity() = ProgressMessageEntity(id, level.value, text, tone, weight, enabled)
fun ProgressMessageEntity.toDomain() = ProgressMessage(id, ProgressLevel.fromValue(level)!!, text, tone, weight, enabled)
fun WidgetState.toEntity() = DisplayedMessageEntity(messageId = messageId, text = text, level = level?.value, progressValue = progressValue, progressLabel = progressLabel, generatedAt = generatedAt.toEpochMilli())
fun DisplayedMessageEntity.toDomain() = WidgetState(messageId, text, level?.let { ProgressLevel.fromValue(it) }, progressValue, progressLabel, Instant.ofEpochMilli(generatedAt))
