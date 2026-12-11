package com.nocteln.app.ui.friction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nocteln.app.data.apps.GraceRepository
import com.nocteln.app.data.buddy.BuddyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val FRICTION_CONTINUE_PENALTY = 1

class FrictionViewModel(
    private val buddyRepository: BuddyRepository,
    private val graceRepository: GraceRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(FrictionUiState())
    val uiState: StateFlow<FrictionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val buddy = buddyRepository.buddy.first()
            val timeBlocked = buddy.getFrictionTimeFromHealth()
            _uiState.update { cur ->
                cur.copy(
                    totalSeconds = timeBlocked,
                    remainingSeconds = timeBlocked,
                    buddyHealth = buddy.health
                )
            }

            while (uiState.value.remainingSeconds > 0) {
                delay(1000)

                _uiState.update { cur ->
                    cur.copy(
                        remainingSeconds = cur.remainingSeconds - 1
                    )
                }
            }

            _uiState.update { cur ->
                cur.copy(
                    canContinue = true
                )
            }
        }
    }

    suspend fun applyContinuePenalty() {
        buddyRepository.changeHealth(-FRICTION_CONTINUE_PENALTY)
        graceRepository.startGracePeriod()
    }

}