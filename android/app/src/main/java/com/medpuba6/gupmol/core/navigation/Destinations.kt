package com.medpuba6.gupmol.core.navigation

import com.medpuba6.gupmol.domain.model.RunResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val runToken: Int) : Screen

    data class GameOver(val result: RunResult) : Screen

    data object Rules : Screen

    data object Settings : Screen
}
