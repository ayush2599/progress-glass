package com.progressglass.domain.usecase

import com.progressglass.data.remote.SheetDataSource
import com.progressglass.data.remote.SheetUrlParser
import com.progressglass.data.settings.SheetSettings
import com.progressglass.domain.model.*
import com.progressglass.domain.repository.ProgressRepository
import com.progressglass.background.WorkScheduler
import com.progressglass.widget.WidgetUpdater
import javax.inject.Inject
import kotlinx.coroutines.flow.first

data class SheetConnectionResult(val status: ProgressStatus, val enabledMessagesByLevel: Map<ProgressLevel, Int>) {
    val hasCurrentLevelFallbackWarning get() = enabledMessagesByLevel[status.level] == 0
}

class ConnectSheetUseCase @Inject constructor(
    private val urlParser: SheetUrlParser,
    private val dataSource: SheetDataSource,
    private val settings: SheetSettings,
    private val repository: ProgressRepository,
    private val selectMessage: SelectMessageUseCase,
    private val workScheduler: WorkScheduler,
    private val widgetUpdater: WidgetUpdater,
) {
    suspend operator fun invoke(url: String): SheetConnectionResult {
        val configuration = SheetConfiguration(url.trim(), urlParser.parse(url))
        val status = dataSource.fetchStatus(configuration)
        val messages = dataSource.fetchMessages(configuration)
        // Only persist after every required remote validation has succeeded.
        repository.persistSheetSnapshot(status, messages)
        settings.save(configuration)
        selectMessage()
        workScheduler.schedule(
            syncMinutes = settings.syncIntervalMinutes.first(),
            rotationMinutes = settings.rotationIntervalMinutes.first(),
        )
        widgetUpdater.update()
        return SheetConnectionResult(status, ProgressLevel.entries.associateWith { level -> messages.count { it.enabled && it.level == level } })
    }
}
