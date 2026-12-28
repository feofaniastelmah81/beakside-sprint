package com.medpuba6.gupmol.domain.model

enum class RunEnding {
    FEATHERS_SPENT,
    TIMER_EXPIRED,
    ABORTED
}

data class RunResult(
    val score: Int,
    val topCombo: Int,
    val flags: Int,
    val distanceMetres: Int,
    val dashBanked: Int,
    val ending: RunEnding,
    val pace: Pace,
    val newBest: Boolean
)

data class RunRecord(
    val bestScore: Int,
    val topCombo: Int,
    val totalFlags: Int,
    val runCount: Int
)
