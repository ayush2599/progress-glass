package com.progressglass.domain.model

/** Configuration for a public Google Sheet. Tab names remain configurable for future data sources. */
data class SheetConfiguration(
    val originalUrl: String,
    val spreadsheetId: String,
    val statusTabName: String = "STATUS",
    val messagesTabName: String = "MESSAGES",
)
