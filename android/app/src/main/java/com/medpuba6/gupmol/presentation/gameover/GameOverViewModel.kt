package com.medpuba6.gupmol.presentation.gameover

import androidx.lifecycle.ViewModel
import com.medpuba6.gupmol.domain.repository.SprintRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val bestScore: Int = 0,
    val runCount: Int = 0
)

class GameOverViewModel(
    private val sprintRepository: SprintRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val record = sprintRepository.record()
        _state.update { it.copy(bestScore = record.bestScore, runCount = record.runCount) }
    }
}
