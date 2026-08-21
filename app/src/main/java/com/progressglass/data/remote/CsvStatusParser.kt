package com.progressglass.data.remote

import com.progressglass.domain.model.ProgressLevel
import com.progressglass.domain.model.ProgressStatus
import com.progressglass.domain.model.SheetError
import java.time.Instant
import javax.inject.Inject

class CsvStatusParser @Inject constructor() {
    fun parse(csv: String, syncedAt: Instant): ProgressStatus {
        val records = CsvReader.records(csv)
        if (records.isNotEmpty() && ("key" !in records.first() || "value" !in records.first())) throw SheetError.StatusColumnsMissing
        val values = records.associate { record -> record.getValue("key").trim().lowercase() to record.getValue("value").trim() }
        val levelValue = values["current_level"]?.toIntOrNull() ?: throw if (values.containsKey("current_level")) SheetError.CurrentLevelInvalid else SheetError.CurrentLevelMissing
        val level = ProgressLevel.fromValue(levelValue) ?: throw SheetError.CurrentLevelInvalid
        return ProgressStatus(
            level = level,
            progressValue = values["progress_value"]?.takeIf(String::isNotBlank)?.toDoubleOrNull(),
            progressLabel = values["progress_label"].orEmpty().ifBlank { null },
            note = values["note"].orEmpty().ifBlank { null },
            sourceUpdatedAt = values["updated_at"]?.takeIf(String::isNotBlank)?.let { runCatching { Instant.parse(it) }.getOrNull() },
            syncedAt = syncedAt,
        )
    }
}
