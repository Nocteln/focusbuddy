package com.nocteln.app.data.buddy


const val MAX_BUDDY_HEALTH: Int = 100
const val DEFAULT_BUDDY_NAME = "no name"

const val GIVE_UP_PENALTY = 15
const val END_SESSION_HEALTH_BONUS = 10

const val MIN_FRICTION_SECONDS = 5
const val MAX_FRICTION_SECONDS = 30

data class Buddy(
    val name: String = DEFAULT_BUDDY_NAME,
    val health: Int = MAX_BUDDY_HEALTH,
    val skin: String = "plant",
) {
    val mood: BuddyMood
        get() = BuddyMood.getMoodFromHealth(health)

    fun getFrictionTimeFromHealth(): Int {
        return MIN_FRICTION_SECONDS + (MAX_BUDDY_HEALTH - health) * (MAX_FRICTION_SECONDS - MIN_FRICTION_SECONDS) / MAX_BUDDY_HEALTH
    }
}