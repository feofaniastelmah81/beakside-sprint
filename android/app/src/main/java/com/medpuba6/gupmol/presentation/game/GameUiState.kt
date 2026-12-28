package com.medpuba6.gupmol.presentation.game

import com.medpuba6.gupmol.core.config.GameConfig
import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.ObjectKind

enum class GamePhase {
    READY,
    RUNNING,
    ENDING
}

enum class Banner {
    NONE,
    READY,
    DASH,
    PERFECT,
    SHIELD_HOLD
}

data class TrackItem(
    val id: Int,
    val kind: ObjectKind,
    val laneIndex: Int,
    val aheadDp: Float,
    val clusterSize: Int
)

data class GameUiState(
    val phase: GamePhase = GamePhase.READY,
    val score: Int = 0,
    val multiplier: Int = 1,
    val streakProgress: Float = 0f,
    val feathers: Int = GameConfig.START_FEATHERS,
    val maxFeathers: Int = GameConfig.START_FEATHERS,
    val dashCharges: Int = GameConfig.START_DASH_CHARGES,
    val dashEnabled: Boolean = false,
    val birdLane: Float = 0f,
    val stunned: Boolean = false,
    val dashing: Boolean = false,
    val paused: Boolean = false,
    val hintVisible: Boolean = true,
    val banner: Banner = Banner.READY,
    val items: List<TrackItem> = emptyList(),
    val parallaxDp: Float = 0f,
    val control: ControlScheme = ControlScheme.TRACK_TOUCH,
    val laneHints: Boolean = true,
    val comboPulse: Int = 0
)
