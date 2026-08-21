package com.progressglass.domain.model

enum class ProgressLevel(val value: Int, val displayName: String, val fallbackMessage: String) {
    DISASTER(1, "Disaster", "This could be going considerably better."),
    VERY_BAD(2, "Very bad", "Time to turn this around."),
    BEHIND(3, "Behind", "You can do better than this."),
    NEUTRAL(4, "Neutral", "Keep moving."),
    GOOD(5, "Good", "Nice progress. Keep going."),
    GREAT(6, "Great", "You're doing really well."),
    CRUSHING_IT(7, "Crushing it", "You're crushing it.");

    companion object {
        fun fromValue(value: Int): ProgressLevel? = entries.firstOrNull { it.value == value }
    }
}
