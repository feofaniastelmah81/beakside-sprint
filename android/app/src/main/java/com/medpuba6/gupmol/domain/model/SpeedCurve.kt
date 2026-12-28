package com.medpuba6.gupmol.domain.model

import com.medpuba6.gupmol.core.config.GameConfig
import kotlin.math.sqrt

object SpeedCurve {

    private val SPRINT_SECONDS = GameConfig.SPRINT_DURATION_MS / 1000f

    fun speedAt(elapsedMs: Long, pace: Pace): Float {
        val start = pace.startSpeedDpS()
        val progress = (elapsedMs / GameConfig.SPRINT_DURATION_MS.toFloat()).coerceIn(0f, 1f)
        return start + (GameConfig.MAX_SPEED_DP_S - start) * progress
    }

    fun distanceAt(elapsedMs: Long, pace: Pace): Float {
        val start = pace.startSpeedDpS()
        val ramp = (GameConfig.MAX_SPEED_DP_S - start) / SPRINT_SECONDS
        val seconds = (elapsedMs / 1000f).coerceAtLeast(0f)
        val capped = seconds.coerceAtMost(SPRINT_SECONDS)
        val base = start * capped + 0.5f * ramp * capped * capped
        return base + (seconds - capped) * GameConfig.MAX_SPEED_DP_S
    }

    fun timeAtDistanceMs(distanceDp: Float, pace: Pace): Long {
        val start = pace.startSpeedDpS()
        val ramp = (GameConfig.MAX_SPEED_DP_S - start) / SPRINT_SECONDS
        val full = distanceAt(GameConfig.SPRINT_DURATION_MS, pace)
        if (distanceDp >= full) {
            val extra = (distanceDp - full) / GameConfig.MAX_SPEED_DP_S
            return GameConfig.SPRINT_DURATION_MS + (extra * 1000f).toLong()
        }
        val seconds = if (ramp <= 0f) {
            distanceDp / start
        } else {
            (-start + sqrt(start * start + 2f * ramp * distanceDp)) / ramp
        }
        return (seconds * 1000f).toLong()
    }

    fun speedAtDistance(distanceDp: Float, pace: Pace): Float =
        speedAt(timeAtDistanceMs(distanceDp, pace), pace)
}
