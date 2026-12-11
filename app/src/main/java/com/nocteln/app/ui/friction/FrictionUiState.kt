package com.nocteln.app.ui.friction

import com.nocteln.app.data.buddy.MAX_BUDDY_HEALTH
import com.nocteln.app.data.buddy.MAX_FRICTION_SECONDS

data class FrictionUiState(
    val remainingSeconds: Int = MAX_FRICTION_SECONDS,
    val totalSeconds: Int = MAX_FRICTION_SECONDS,
    val canContinue: Boolean = false,
    val buddyHealth: Int = MAX_BUDDY_HEALTH
)
