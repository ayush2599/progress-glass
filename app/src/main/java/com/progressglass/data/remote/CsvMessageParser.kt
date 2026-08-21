package com.progressglass.data.remote

import com.progressglass.domain.model.ProgressLevel
import com.progressglass.domain.model.ProgressMessage
import com.progressglass.domain.model.SheetError
import javax.inject.Inject

class CsvMessageParser @Inject constructor() {
    fun parse(csv: String): List<ProgressMessage> {
        val records = CsvReader.records(csv)
        val headers = records.firstOrNull()?.keys.orEmpty()
        REQUIRED_COLUMNS.firstOrNull { it !in headers }?.let { throw SheetError.MessagesColumnMissing(it) }
        val messages = records.mapIndexed { index, row ->
            val id = row.getValue("id")
            val text = row.getValue("text")
            val level = ProgressLevel.fromValue(row.getValue("level").toIntOrNull() ?: -1)
            if (id.isBlank()) throw SheetError.InvalidMessage("row ${index + 2} has no id")
            if (text.isBlank()) throw SheetError.InvalidMessage("row ${index + 2} has no text")
            if (level == null) throw SheetError.InvalidMessage("row ${index + 2} has an invalid level")
            val weight = row["weight"].orEmpty().ifBlank { "1" }.toIntOrNull()
                ?: throw SheetError.InvalidMessage("row ${index + 2} has an invalid weight")
            if (weight < 1) throw SheetError.InvalidMessage("row ${index + 2} has an invalid weight")
            ProgressMessage(id, level, text, row["tone"].orEmpty().ifBlank { null }, weight, parseEnabled(row["enabled"], index))
        }
        if (messages.map(ProgressMessage::id).distinct().size != messages.size) throw SheetError.DuplicateMessageIds
        if (messages.none(ProgressMessage::enabled)) throw SheetError.NoEnabledMessages
        return messages
    }

    private fun parseEnabled(value: String?, index: Int): Boolean = when (value.orEmpty().trim().uppercase()) {
        "", "TRUE" -> true
        "FALSE" -> false
        else -> throw SheetError.InvalidMessage("row ${index + 2} has an invalid enabled value")
    }

    private companion object { val REQUIRED_COLUMNS = setOf("id", "level", "text") }
}
