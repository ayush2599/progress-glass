package com.progressglass.data.remote

import com.progressglass.domain.model.SheetError

/** Small RFC-4180-compatible reader; it deliberately has no Android or HTTP dependency. */
internal object CsvReader {
    fun read(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var index = 0
        while (index < input.length) {
            when (val char = input[index]) {
                '"' -> if (inQuotes && input.getOrNull(index + 1) == '"') { field.append('"'); index++ } else inQuotes = !inQuotes
                ',' -> if (inQuotes) field.append(char) else { row += field.toString(); field.clear() }
                '\n' -> if (inQuotes) field.append(char) else { row += field.toString(); field.clear(); rows += row.toList(); row.clear() }
                '\r' -> if (inQuotes) field.append(char)
                else -> field.append(char)
            }
            index++
        }
        if (inQuotes) throw SheetError.InvalidCsv
        if (field.isNotEmpty() || row.isNotEmpty()) { row += field.toString(); rows += row.toList() }
        return rows.filter { values -> values.any { it.isNotBlank() } }
    }

    fun records(input: String): List<Map<String, String>> {
        val rows = read(input)
        if (rows.isEmpty()) return emptyList()
        val headers = rows.first().map { it.trim().lowercase() }
        if (headers.any { it.isEmpty() } || headers.distinct().size != headers.size) throw SheetError.InvalidCsv
        return rows.drop(1).map { row -> headers.mapIndexed { index, header -> header to row.getOrElse(index) { "" }.trim() }.toMap() }
    }
}
