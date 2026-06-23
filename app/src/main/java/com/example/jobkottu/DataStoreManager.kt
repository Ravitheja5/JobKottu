package com.example.jobkottu

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saved_jobs")

class DataStoreManager(private val context: Context) {
    companion object {
        val SAVED_JOBS_KEY = stringSetPreferencesKey("saved_job_ids")
        val ALERT_ENABLED_KEY = stringSetPreferencesKey("alert_categories")
    }

    val savedJobIds: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[SAVED_JOBS_KEY] ?: emptySet()
        }

    suspend fun toggleSaveJob(jobId: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[SAVED_JOBS_KEY] ?: emptySet()
            if (current.contains(jobId)) {
                preferences[SAVED_JOBS_KEY] = current - jobId
            } else {
                preferences[SAVED_JOBS_KEY] = current + jobId
            }
        }
    }

    val alertCategories: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[ALERT_ENABLED_KEY] ?: emptySet()
        }

    suspend fun toggleAlertCategory(category: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[ALERT_ENABLED_KEY] ?: emptySet()
            if (current.contains(category)) {
                preferences[ALERT_ENABLED_KEY] = current - category
            } else {
                preferences[ALERT_ENABLED_KEY] = current + category
            }
        }
    }
}
