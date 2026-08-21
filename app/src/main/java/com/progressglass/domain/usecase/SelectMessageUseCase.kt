package com.progressglass.domain.usecase

import com.progressglass.domain.model.WidgetState
import com.progressglass.domain.repository.ProgressRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class SelectMessageUseCase @Inject constructor(
    private val repository: ProgressRepository,
    private val selector: MessageSelector,
    private val clock: Clock,
) {
    /** Rotates locally only. It never contacts the sheet source. */
    suspend operator fun invoke(): WidgetState? {
        val status = repository.observeStatus().first() ?: return null
        val selection = selector.select(status.level, repository.enabledMessages(status.level), repository.recentMessageIds(status.level))
        val state = WidgetState(selection.messageId, selection.text, status.level, status.progressValue, status.progressLabel, clock.instant())
        repository.saveDisplayedMessage(state)
        return state
    }
}
