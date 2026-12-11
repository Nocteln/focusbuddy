package com.nocteln.app.data.apps

import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration.Companion.minutes

val GRACE_TIME_MILISECONDS = 5.minutes.inWholeMilliseconds

class GraceRepository {
    var graceEndingTime: MutableStateFlow<Long> = MutableStateFlow(0)

    fun startGracePeriod() {
        graceEndingTime.value = System.currentTimeMillis() + GRACE_TIME_MILISECONDS
    }

    fun isInGracePeriod(): Boolean {
        return graceEndingTime.value > System.currentTimeMillis();
    }
}