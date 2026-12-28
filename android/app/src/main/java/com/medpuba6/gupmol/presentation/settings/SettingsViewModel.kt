package com.medpuba6.gupmol.presentation.settings

import androidx.lifecycle.ViewModel
import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val settings = settingsRepository.settings()
        _state.update {
            it.copy(
                control = settings.control,
                pace = settings.pace,
                laneHints = settings.laneHints
            )
        }
    }

    fun selectControl(control: ControlScheme) {
        settingsRepository.setControl(control)
        _state.update { it.copy(control = control) }
    }

    fun selectPace(pace: Pace) {
        settingsRepository.setPace(pace)
        _state.update { it.copy(pace = pace) }
    }

    fun toggleLaneHints(enabled: Boolean) {
        settingsRepository.setLaneHints(enabled)
        _state.update { it.copy(laneHints = enabled) }
    }
}
