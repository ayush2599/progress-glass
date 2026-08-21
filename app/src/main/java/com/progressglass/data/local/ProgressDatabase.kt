package com.progressglass.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.progressglass.data.local.dao.ProgressDao
import com.progressglass.data.local.entity.*

@Database(entities = [ProgressStatusEntity::class, ProgressMessageEntity::class, DisplayedMessageEntity::class, MessageHistoryEntity::class, SyncMetadataEntity::class], version = 1, exportSchema = true)
abstract class ProgressDatabase : RoomDatabase() { abstract fun progressDao(): ProgressDao }
