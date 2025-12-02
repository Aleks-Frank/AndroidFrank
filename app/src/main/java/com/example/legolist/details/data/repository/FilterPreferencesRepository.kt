package com.example.legolist.details.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.legolist.details.data.filter.FilterPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class FilterPreferencesRepository(
    private val context: Context
) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_preferences")

    private val dataStore = context.dataStore

    val filterFlow: Flow<FilterPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            FilterPreferences(
                minParts = preferences[PreferencesKeys.MIN_PARTS]?.toIntOrNull(),
                searchQuery = preferences[PreferencesKeys.SEARCH_QUERY] ?: "",
                sortBy = preferences[PreferencesKeys.SORT_BY] ?: "name"
            )
        }

    suspend fun updateMinParts(minParts: Int?) {
        dataStore.edit { preferences ->
            if (minParts != null) {
                preferences[PreferencesKeys.MIN_PARTS] = minParts.toString()
            } else {
                preferences.remove(PreferencesKeys.MIN_PARTS)
            }
        }
    }

    suspend fun updateSearchQuery(query: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SEARCH_QUERY] = query
        }
    }

    suspend fun updateSortBy(sortBy: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SORT_BY] = sortBy
        }
    }

    suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    private object PreferencesKeys {
        val MIN_PARTS = stringPreferencesKey("min_parts")
        val SEARCH_QUERY = stringPreferencesKey("search_query")
        val SORT_BY = stringPreferencesKey("sort_by")
    }
}