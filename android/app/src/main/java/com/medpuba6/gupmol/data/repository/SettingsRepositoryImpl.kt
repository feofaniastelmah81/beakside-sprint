package com.medpuba6.gupmol.data.repository

import com.medpuba6.gupmol.data.local.SprintPreferences
import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.model.SprintSettings
import com.medpuba6.gupmol.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: SprintPreferences
) : SettingsRepository {

    override fun settings(): SprintSettings {
        val control = runCatching {
            ControlScheme.valueOf(
                preferences.text(SprintPreferences.KEY_CONTROL, ControlScheme.TRACK_TOUCH.name)
            )
        }.getOrDefault(ControlScheme.TRACK_TOUCH)
        val pace = runCatching {
            Pace.valueOf(preferences.text(SprintPreferences.KEY_PACE, Pace.STEADY.name))
        }.getOrDefault(Pace.STEADY)
        return SprintSettings(
            control = control,
            pace = pace,
            laneHints = preferences.flag(SprintPreferences.KEY_LANE_HINTS, true)
        )
    }

    override fun setControl(control: ControlScheme) {
        preferences.putText(SprintPreferences.KEY_CONTROL, control.name)
    }

    override fun setPace(pace: Pace) {
        preferences.putText(SprintPreferences.KEY_PACE, pace.name)
    }

    override fun setLaneHints(enabled: Boolean) {
        preferences.putFlag(SprintPreferences.KEY_LANE_HINTS, enabled)
    }
}
