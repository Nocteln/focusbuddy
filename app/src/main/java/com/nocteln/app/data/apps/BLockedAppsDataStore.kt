package com.nocteln.app.data.apps

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.blockedAppsDataStore by preferencesDataStore("blocked_apps")