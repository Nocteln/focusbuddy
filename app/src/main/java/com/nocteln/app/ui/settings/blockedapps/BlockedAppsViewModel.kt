package com.nocteln.app.ui.settings.blockedapps

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nocteln.app.data.apps.BlockedAppsRepository
import com.nocteln.app.data.apps.InstalledApp
import com.nocteln.app.data.apps.getLaunchableApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BlockedAppsViewModel(
    private val blockedAppsRepository: BlockedAppsRepository,
    context: Context
): ViewModel() {
    private val _apps: MutableStateFlow<List<InstalledApp>?> = MutableStateFlow(null)

    init {
        viewModelScope.launch {
            _apps.value = withContext(Dispatchers.IO) {
                getLaunchableApps(context)
            }
        }
    }

    val uiState: StateFlow<BlockedAppsUiState> = combine(_apps, blockedAppsRepository.apps) { installed, blocked ->
        BlockedAppsUiState(
            installedApps = installed ?: emptyList(),
            blockedPackages = blocked,
            isLoading = installed == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BlockedAppsUiState()
    )

    fun setAppBlocked(packageName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            if (isBlocked)
                blockedAppsRepository.addApp(packageName)
            else
                blockedAppsRepository.removeApp(packageName)
        }
    }
}