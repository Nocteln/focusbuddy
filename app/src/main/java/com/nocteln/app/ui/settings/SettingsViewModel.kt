package com.nocteln.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nocteln.app.data.buddy.Buddy
import com.nocteln.app.data.buddy.BuddyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val buddyRepository: BuddyRepository
): ViewModel() {
    val buddy: StateFlow<Buddy> = buddyRepository.buddy.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Buddy()
    )

    fun changeHealth(delta: Int) {
        viewModelScope.launch {
            buddyRepository.changeHealth(delta)
        }
    }
}