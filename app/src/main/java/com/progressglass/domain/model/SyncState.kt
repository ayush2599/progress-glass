package com.progressglass.domain.model

import java.time.Instant

data class SyncState(val lastAttemptAt: Instant?, val lastSuccessAt: Instant?, val error: SyncError?)
sealed interface SyncError { data object SheetUnavailable : SyncError; data object InvalidData : SyncError; data object Unknown : SyncError }
