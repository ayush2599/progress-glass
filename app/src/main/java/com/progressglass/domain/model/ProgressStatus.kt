package com.progressglass.domain.model

import java.time.Instant

data class ProgressStatus(
    val level: ProgressLevel,
    val progressValue: Double? = null,
    val progressLabel: String? = null,
    val note: String? = null,
    val sourceUpdatedAt: Instant? = null,
    val syncedAt: Instant,
)
