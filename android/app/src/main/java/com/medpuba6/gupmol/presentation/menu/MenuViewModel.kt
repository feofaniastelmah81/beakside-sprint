package com.medpuba6.gupmol.presentation.menu

import androidx.lifecycle.ViewModel
import com.medpuba6.gupmol.domain.repository.SettingsRepository
import com.medpuba6.gupmol.domain.repository.SprintRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val sprintRepository: SprintRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val record = sprintRepository.record()
        val settings = settingsRepository.settings()
        _state.update {
            it.copy(
                bestScore = record.bestScore,
                topCombo = record.topCombo,
                totalFlags = record.totalFlags,
                runCount = record.runCount,
                pace = settings.pace
            )
        }
    }
}
