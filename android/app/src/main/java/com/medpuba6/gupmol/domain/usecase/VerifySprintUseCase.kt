package com.medpuba6.gupmol.domain.usecase

import com.medpuba6.gupmol.core.config.GameConfig
import com.medpuba6.gupmol.domain.model.Lane
import com.medpuba6.gupmol.domain.model.ObjectKind
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.model.SpeedCurve
import com.medpuba6.gupmol.domain.model.TrackObject

class VerifySprintUseCase {

    operator fun invoke(objects: List<TrackObject>, pace: Pace): Boolean {
        if (objects.isEmpty()) return false

        val reachMs = GameConfig.LANE_SWITCH_MS + GameConfig.REACTION_MARGIN_MS
        var held: Lane? = null
        var clearedAt = 0f
        var routedFlags = 0
        var steerableFlags = 0
        var charges = GameConfig.START_DASH_CHARGES
        var gates = 0

        objects.forEach { item ->
            when (item.kind) {
                ObjectKind.FLAG, ObjectKind.DASH_CELL -> {
                    val lane = item.lane ?: return@forEach
                    val speed = SpeedCurve.speedAtDistance(item.distanceDp, pace)
                    val needed = speed * reachMs / 1000f + GameConfig.HIT_LENGTH_DP
                    val reachable = held == null || held == lane || item.distanceDp - clearedAt >= needed
                    if (item.kind == ObjectKind.FLAG) steerableFlags++
                    if (!reachable) {
                        if (item.kind == ObjectKind.DASH_CELL) return false
                        return@forEach
                    }
                    held = lane
                    clearedAt = item.distanceDp + GameConfig.HIT_LENGTH_DP
                    if (item.kind == ObjectKind.DASH_CELL) {
                        charges = minOf(GameConfig.MAX_DASH_CHARGES, charges + 1)
                    } else {
                        routedFlags++
                        if (routedFlags % GameConfig.FLAGS_PER_CHARGE == 0) {
                            charges = minOf(GameConfig.MAX_DASH_CHARGES, charges + 1)
                        }
                    }
                }

                ObjectKind.GATE -> {
                    if (charges <= 0) return false
                    charges--
                    gates++
                }

                else -> Unit
            }
        }

        if (gates < 1) return false
        if (steerableFlags < 8) return false
        return routedFlags * 10 >= steerableFlags * 6
    }
}
