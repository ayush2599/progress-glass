package com.progressglass.domain.model

import java.time.Instant

data class WidgetState(
    val messageId: String?,
    val text: String,
    val level: ProgressLevel?,
    val progressValue: Double? = null,
    val progressLabel: String? = null,
    val generatedAt: Instant,
)
