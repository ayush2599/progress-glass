package com.progressglass.data.remote

import com.progressglass.domain.model.SheetError
import java.net.URI
import javax.inject.Inject

/** Extracts a spreadsheet ID without retaining Google URL details in the domain layer. */
class SheetUrlParser @Inject constructor() {
    fun parse(url: String): String {
        val normalized = url.trim()
        val uri = runCatching { URI(normalized) }.getOrElse { throw SheetError.InvalidUrl }
        if (uri.scheme !in setOf("https", "http") || uri.host?.lowercase() !in setOf("docs.google.com", "www.docs.google.com")) {
            throw SheetError.InvalidUrl
        }
        return SPREADSHEET_PATH.find(uri.path.orEmpty())?.groupValues?.getOrNull(1)
            ?.takeIf { it.isNotBlank() }
            ?: throw SheetError.InvalidUrl
    }

    private companion object {
        val SPREADSHEET_PATH = Regex("/spreadsheets/d/([^/]+)")
    }
}
