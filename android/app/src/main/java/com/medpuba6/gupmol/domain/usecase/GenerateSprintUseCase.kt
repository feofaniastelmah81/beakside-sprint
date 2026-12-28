package com.medpuba6.gupmol.domain.usecase

import com.medpuba6.gupmol.core.config.GameConfig
import com.medpuba6.gupmol.domain.model.Lane
import com.medpuba6.gupmol.domain.model.ObjectKind
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.model.SpeedCurve
import com.medpuba6.gupmol.domain.model.SprintSchedule
import com.medpuba6.gupmol.domain.model.TrackObject
import kotlin.random.Random

class GenerateSprintUseCase(
    private val verify: VerifySprintUseCase = VerifySprintUseCase()
) {

    operator fun invoke(runIndex: Int, pace: Pace): SprintSchedule {
        var attempt = 0
        while (attempt < GameConfig.GENERATION_ATTEMPTS) {
            val seed = runIndex.toLong() * 7919L xor (attempt.toLong() + 1L) * 104729L
            val candidate = build(seed, pace)
            if (verify(candidate, pace)) {
                return SprintSchedule(seed, candidate, fromFallback = false)
            }
            attempt++
        }
        return SprintSchedule(0L, fallback(pace), fromFallback = true)
    }

    private fun build(seed: Long, pace: Pace): List<TrackObject> {
        val random = Random(seed)
        val total = SpeedCurve.distanceAt(GameConfig.SPRINT_DURATION_MS, pace)
        val objects = ArrayList<TrackObject>()
        var id = 0

        val gateTimes = listOf(
            GameConfig.GATE_ONE_MS,
            GameConfig.GATE_TWO_MS,
            GameConfig.GATE_THREE_MS
        )
        val gateDistances = gateTimes.map { base ->
            val jitter = random.nextLong(-GameConfig.GATE_JITTER_MS, GameConfig.GATE_JITTER_MS)
            SpeedCurve.distanceAt(base + jitter, pace)
        }

        var forkDistance = GameConfig.FORK_SPACING_DP
        val forkDistances = ArrayList<Float>()
        while (forkDistance < total - GameConfig.FORK_SPACING_DP * 0.4f) {
            forkDistances.add(forkDistance)
            forkDistance += GameConfig.FORK_SPACING_DP
        }

        var lane = if (random.nextBoolean()) Lane.LEFT else Lane.RIGHT
        var flagCursor = GameConfig.FLAG_SPACING_DP * (0.70f + random.nextFloat() * 0.30f)
        val flagDistances = ArrayList<Float>()
        while (flagCursor < total) {
            val flagDistance = flagCursor + random.nextInt(-90, 90)
            val nearFork = forkDistances.any { kotlin.math.abs(it - flagDistance) < GameConfig.FORK_SPACING_DP * 0.22f }
            val nearGate = gateDistances.any { kotlin.math.abs(it - flagDistance) < GameConfig.HIT_LENGTH_DP * 3f }
            if (!nearFork && !nearGate) {
                objects.add(TrackObject(id++, ObjectKind.FLAG, flagDistance, lane))
                flagDistances.add(flagDistance)
                lane = lane.opposite()
            }
            flagCursor += GameConfig.FLAG_SPACING_DP
        }

        forkDistances.forEach { fork ->
            val rich = if (random.nextBoolean()) Lane.LEFT else Lane.RIGHT
            objects.add(TrackObject(id++, ObjectKind.BEACON, fork - richLead(pace, fork), rich, clusterSize = 3))
            for (step in 0 until 3) {
                val at = fork + step * GameConfig.FORK_CLUSTER_GAP_DP
                objects.add(TrackObject(id++, ObjectKind.FLAG, at, rich, clusterSize = 3))
            }
            objects.add(TrackObject(id++, ObjectKind.FLAG, fork, rich.opposite()))
        }

        var barrierDistance = GameConfig.BARRIER_SPACING_DP * 1.7f
        while (barrierDistance < total) {
            val clash = gateDistances.any { kotlin.math.abs(it - barrierDistance) < GameConfig.HIT_LENGTH_DP * 4f } ||
                flagDistances.any { kotlin.math.abs(it - barrierDistance) < GameConfig.HIT_LENGTH_DP * 1.2f }
            if (!clash) {
                objects.add(TrackObject(id++, ObjectKind.BARRIER, barrierDistance, null))
            }
            barrierDistance += GameConfig.BARRIER_SPACING_DP + random.nextInt(-80, 120)
        }

        gateDistances.forEachIndexed { index, at ->
            if (index > 0) {
                val cellLane = if (random.nextBoolean()) Lane.LEFT else Lane.RIGHT
                objects.add(TrackObject(id++, ObjectKind.DASH_CELL, at - 720f, cellLane))
            }
            objects.add(TrackObject(id++, ObjectKind.GATE, at, null))
        }

        return objects.sortedBy { it.distanceDp }
    }

    private fun richLead(pace: Pace, fork: Float): Float =
        SpeedCurve.speedAtDistance(fork, pace)

    private fun fallback(pace: Pace): List<TrackObject> {
        val objects = ArrayList<TrackObject>()
        var id = 0
        var lane = Lane.LEFT
        var at = 700f
        val total = SpeedCurve.distanceAt(GameConfig.SPRINT_DURATION_MS, pace)
        while (at < total) {
            objects.add(TrackObject(id++, ObjectKind.FLAG, at, lane))
            lane = lane.opposite()
            at += GameConfig.FLAG_SPACING_DP
        }
        var barrier = 1400f
        while (barrier < total) {
            objects.add(TrackObject(id++, ObjectKind.BARRIER, barrier, null))
            barrier += GameConfig.BARRIER_SPACING_DP * 1.5f
        }
        listOf(GameConfig.GATE_ONE_MS, GameConfig.GATE_TWO_MS, GameConfig.GATE_THREE_MS)
            .forEachIndexed { index, time ->
                val distance = SpeedCurve.distanceAt(time, pace)
                if (index > 0) {
                    objects.add(TrackObject(id++, ObjectKind.DASH_CELL, distance - 720f, Lane.LEFT))
                }
                objects.add(TrackObject(id++, ObjectKind.GATE, distance, null))
            }
        return objects.sortedBy { it.distanceDp }
    }
}
