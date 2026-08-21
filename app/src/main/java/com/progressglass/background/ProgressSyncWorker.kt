package com.progressglass.background

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.progressglass.data.remote.SheetDataSource
import com.progressglass.data.settings.SheetSettings
import com.progressglass.domain.model.SyncError
import com.progressglass.domain.model.SheetError
import com.progressglass.domain.repository.ProgressRepository
import com.progressglass.domain.usecase.SelectMessageUseCase
import com.progressglass.widget.WidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ProgressSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val settings: SheetSettings,
    private val source: SheetDataSource,
    private val repository: ProgressRepository,
    private val selectMessage: SelectMessageUseCase,
    private val widgetUpdater: WidgetUpdater,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val configuration = settings.configuration.first() ?: return Result.success()
        return try {
            val oldStatus = repository.observeStatus().first()
            val previousWidget = repository.observeWidgetState().first()
            val status = source.fetchStatus(configuration)
            val messages = source.fetchMessages(configuration)
            repository.persistSheetSnapshot(status, messages)
            val displayedIsInvalid = previousWidget?.messageId?.let { id -> messages.none { it.id == id && it.enabled && it.level == status.level } } ?: true
            if (oldStatus?.level != status.level || displayedIsInvalid) selectMessage()
            repository.recordSyncAttempt(success = true)
            widgetUpdater.update()
            Result.success()
        } catch (error: SheetError) {
            repository.recordSyncAttempt(false, if (error == SheetError.Unavailable) SyncError.SheetUnavailable else SyncError.InvalidData)
            if (error == SheetError.Unavailable) Result.retry() else Result.success()
        } catch (_: Exception) {
            repository.recordSyncAttempt(false, SyncError.Unknown)
            Result.retry()
        }
    }
}
