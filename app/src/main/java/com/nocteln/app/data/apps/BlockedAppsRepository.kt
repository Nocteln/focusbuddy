package com.nocteln.app.data.apps

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val DEFAULT_BLOCKED_APPS = setOf<String>("com.google.android.youtube", "com.instagram.android", "com.zhiliaoapp.musically")

class BlockedAppsRepository(private val dataStore: DataStore<Preferences>) {

    val apps: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[APPS_LIST] ?: DEFAULT_BLOCKED_APPS
    }

    suspend fun addApp(packageName: String) {
        dataStore.edit { pref ->
            val current = pref[APPS_LIST] ?: DEFAULT_BLOCKED_APPS
            pref[APPS_LIST] = current + packageName
        }
    }

    suspend fun removeApp(packageName: String) {
        dataStore.edit { pref ->
            pref[APPS_LIST] = (pref[APPS_LIST] ?: DEFAULT_BLOCKED_APPS) - packageName
        }
    }

    companion object {
        private val APPS_LIST = stringSetPreferencesKey("appsList")
    }
}