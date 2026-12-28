package com.medpuba6.gupmol.domain.usecase

import com.medpuba6.gupmol.core.config.GameConfig

class ScoreRunUseCase {

    fun multiplierFor(streak: Int): Int =
        minOf(GameConfig.MAX_MULTIPLIER, 1 + streak / GameConfig.STREAK_PER_STEP)

    fun flagValue(streak: Int): Int = GameConfig.FLAG_POINTS * multiplierFor(streak)

    fun perfectDashValue(streak: Int): Int = GameConfig.PERFECT_DASH_POINTS * multiplierFor(streak)

    fun plainDashValue(): Int = GameConfig.PLAIN_DASH_POINTS

    fun metres(distanceDp: Float): Int = (distanceDp / GameConfig.DISTANCE_DP_PER_POINT).toInt()

    fun finalScore(eventScore: Int, distanceDp: Float, bankedCharges: Int): Int =
        eventScore + metres(distanceDp) + bankedCharges * GameConfig.BANKED_DASH_POINTS
}
