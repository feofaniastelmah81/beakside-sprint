package com.medpuba6.gupmol.presentation.menu

import com.medpuba6.gupmol.domain.model.Pace

data class MenuUiState(
    val bestScore: Int = 0,
    val topCombo: Int = 0,
    val totalFlags: Int = 0,
    val runCount: Int = 0,
    val pace: Pace = Pace.STEADY
)
