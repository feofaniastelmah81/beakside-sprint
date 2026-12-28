package com.medpuba6.gupmol.domain.repository

import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.model.SprintSettings

interface SettingsRepository {
    fun settings(): SprintSettings
    fun setControl(control: ControlScheme)
    fun setPace(pace: Pace)
    fun setLaneHints(enabled: Boolean)
}
