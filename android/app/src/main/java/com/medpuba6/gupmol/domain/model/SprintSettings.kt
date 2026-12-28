package com.medpuba6.gupmol.domain.model

import com.medpuba6.gupmol.core.config.GameConfig

enum class ControlScheme {
    TRACK_TOUCH,
    TWIN_PADS
}

enum class Pace {
    STEADY,
    SWIFT;

    fun startSpeedDpS(): Float = when (this) {
        STEADY -> GameConfig.START_SPEED_STEADY_DP_S
        SWIFT -> GameConfig.START_SPEED_SWIFT_DP_S
    }
}

data class SprintSettings(
    val control: ControlScheme = ControlScheme.TRACK_TOUCH,
    val pace: Pace = Pace.STEADY,
    val laneHints: Boolean = true
)
