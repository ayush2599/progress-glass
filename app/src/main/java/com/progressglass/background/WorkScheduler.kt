package com.progressglass.background

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkScheduler @Inject constructor(@dagger.hilt.android.qualifiers.ApplicationContext private val context: Context) {
    private val workManager get() = WorkManager.getInstance(context)
    fun schedule(syncMinutes: Long = 30, rotationMinutes: Long = 120) {
        val sync = PeriodicWorkRequestBuilder<ProgressSyncWorker>(syncMinutes.coerceAtLeast(15), TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
        val rotation = PeriodicWorkRequestBuilder<MessageRotationWorker>(rotationMinutes.coerceAtLeast(15), TimeUnit.MINUTES).build()
        workManager.enqueueUniquePeriodicWork(SOURCE_SYNC_WORK, ExistingPeriodicWorkPolicy.UPDATE, sync)
        workManager.enqueueUniquePeriodicWork(MESSAGE_ROTATION_WORK, ExistingPeriodicWorkPolicy.UPDATE, rotation)
    }
    fun syncNow() = workManager.enqueueUniqueWork(
        "progress_source_sync_now",
        ExistingWorkPolicy.REPLACE,
        OneTimeWorkRequestBuilder<ProgressSyncWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build(),
    )
    companion object { const val SOURCE_SYNC_WORK = "progress_source_sync"; const val MESSAGE_ROTATION_WORK = "progress_message_rotation" }
}
