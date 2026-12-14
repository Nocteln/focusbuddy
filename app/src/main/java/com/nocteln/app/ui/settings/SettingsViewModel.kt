package com.nocteln.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nocteln.app.data.apps.BlockedAppsRepository
import com.nocteln.app.data.buddy.Buddy
import com.nocteln.app.data.buddy.BuddyRepository
import com.nocteln.app.ui.settings.blockedapps.BlockedAppsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val buddyRepository: BuddyRepository,
    private val blockedAppsRepository: BlockedAppsRepository
): ViewModel() {
    val buddy: StateFlow<Buddy> = buddyRepository.buddy.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Buddy()
    )

    val blockedAppsCount: StateFlow<Int> = blockedAppsRepository.apps.map() { apps ->
        apps.size
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun changeHealth(delta: Int) {
        viewModelScope.launch {
            buddyRepository.changeHealth(delta)
        }
    }
}