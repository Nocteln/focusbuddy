package com.nocteln.app.ui.settings.blockedapps

import com.nocteln.app.data.apps.InstalledApp

data class BlockedAppsUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val blockedPackages: Set<String> = emptySet(),
    val isLoading: Boolean = true
)