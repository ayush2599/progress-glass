package com.progressglass.domain.model

data class ProgressMessage(
    val id: String,
    val level: ProgressLevel,
    val text: String,
    val tone: String? = null,
    val weight: Int = 1,
    val enabled: Boolean = true,
)
