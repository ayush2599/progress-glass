package com.progressglass.background

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.progressglass.domain.usecase.SelectMessageUseCase
import com.progressglass.widget.WidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class MessageRotationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val selectMessage: SelectMessageUseCase,
    private val widgetUpdater: WidgetUpdater,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (selectMessage() != null) widgetUpdater.update()
        return Result.success()
    }
}
