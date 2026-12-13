package com.example.myapplication

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Jedan DataStore fajl za cijelu aplikaciju: OBAVEZNO na vrhu fajla, van klase
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class SortOrder { NAME, INDEX }

data class Settings(
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val sortKey = stringPreferencesKey("sort")
    private val lastSyncKey = longPreferencesKey("last_sync")

    val settings: Flow<Settings> = dataStore.data.map { prefs ->
        Settings(
            // nepoznata ili prazna vrijednost -> NAME
            sort = SortOrder.entries.firstOrNull { it.name == prefs[sortKey] } ?: SortOrder.NAME,
            lastSync = prefs[lastSyncKey]
        )
    }

    suspend fun setSort(sort: SortOrder) {
        dataStore.edit { it[sortKey] = sort.name }
    }

    suspend fun setLastSync(time: Long) {
        dataStore.edit { it[lastSyncKey] = time }
    }
}

