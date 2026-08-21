package com.progressglass.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.progressglass.domain.model.SheetConfiguration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SheetSettings @Inject constructor(private val dataStore: DataStore<Preferences>) {
    val configuration: Flow<SheetConfiguration?> = dataStore.data.map { preferences ->
        val id = preferences[SPREADSHEET_ID] ?: return@map null
        SheetConfiguration(preferences[ORIGINAL_URL] ?: return@map null, id, preferences[STATUS_TAB] ?: "STATUS", preferences[MESSAGES_TAB] ?: "MESSAGES")
    }
    suspend fun save(configuration: SheetConfiguration) = dataStore.edit { preferences ->
        preferences[ORIGINAL_URL] = configuration.originalUrl; preferences[SPREADSHEET_ID] = configuration.spreadsheetId
        preferences[STATUS_TAB] = configuration.statusTabName; preferences[MESSAGES_TAB] = configuration.messagesTabName
    }
    val syncIntervalMinutes: Flow<Long> = dataStore.data.map { it[SYNC_INTERVAL] ?: 30L }
    val rotationIntervalMinutes: Flow<Long> = dataStore.data.map { it[ROTATION_INTERVAL] ?: 120L }
    suspend fun saveIntervals(syncMinutes: Long, rotationMinutes: Long) = dataStore.edit { preferences ->
        preferences[SYNC_INTERVAL] = syncMinutes.coerceAtLeast(15L)
        preferences[ROTATION_INTERVAL] = rotationMinutes.coerceAtLeast(15L)
    }
    private companion object {
        val ORIGINAL_URL = stringPreferencesKey("sheet_original_url"); val SPREADSHEET_ID = stringPreferencesKey("sheet_spreadsheet_id")
        val STATUS_TAB = stringPreferencesKey("sheet_status_tab"); val MESSAGES_TAB = stringPreferencesKey("sheet_messages_tab")
        val SYNC_INTERVAL = longPreferencesKey("sync_interval_minutes"); val ROTATION_INTERVAL = longPreferencesKey("rotation_interval_minutes")
    }
}
