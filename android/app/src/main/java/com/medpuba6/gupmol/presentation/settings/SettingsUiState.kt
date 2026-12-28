package com.medpuba6.gupmol.presentation.settings

import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.Pace

data class SettingsUiState(
    val control: ControlScheme = ControlScheme.TRACK_TOUCH,
    val pace: Pace = Pace.STEADY,
    val laneHints: Boolean = true
)
