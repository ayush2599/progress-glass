package com.progressglass.data.remote

import com.progressglass.domain.model.*
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface SheetCsvConnector { suspend fun fetch(configuration: SheetConfiguration, tabName: String): String }
interface SheetDataSource {
    suspend fun fetchStatus(configuration: SheetConfiguration): ProgressStatus
    suspend fun fetchMessages(configuration: SheetConfiguration): List<ProgressMessage>
}

@Singleton
class GoogleSheetCsvConnector @Inject constructor(private val client: OkHttpClient) : SheetCsvConnector {
    override suspend fun fetch(configuration: SheetConfiguration, tabName: String): String {
        val url = HttpUrl.Builder()
            .scheme("https").host("docs.google.com")
            .addPathSegments("spreadsheets/d/${configuration.spreadsheetId}/gviz/tq")
            .addQueryParameter("tqx", "out:csv")
            .addQueryParameter("sheet", tabName)
            .build()
        return withContext(Dispatchers.IO) {
            try {
                client.newCall(Request.Builder().url(url).get().build()).execute().use { response ->
                    if (!response.isSuccessful) throw SheetError.Unavailable
                    response.body?.string() ?: throw SheetError.Unavailable
                }
            } catch (error: SheetError) { throw error } catch (_: IOException) { throw SheetError.Unavailable }
        }
    }
}

@Singleton
class GoogleSheetDataSource @Inject constructor(
    private val connector: SheetCsvConnector,
    private val statusParser: CsvStatusParser,
    private val messageParser: CsvMessageParser,
    private val clock: Clock,
) : SheetDataSource {
    override suspend fun fetchStatus(configuration: SheetConfiguration) = statusParser.parse(connector.fetch(configuration, configuration.statusTabName), clock.instant())
    override suspend fun fetchMessages(configuration: SheetConfiguration) = messageParser.parse(connector.fetch(configuration, configuration.messagesTabName))
}
