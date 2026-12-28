package com.medpuba6.gupmol.data.repository

import com.medpuba6.gupmol.data.local.SprintPreferences
import com.medpuba6.gupmol.domain.model.RunRecord
import com.medpuba6.gupmol.domain.model.RunResult
import com.medpuba6.gupmol.domain.repository.SprintRepository

class SprintRepositoryImpl(
    private val preferences: SprintPreferences
) : SprintRepository {

    override fun record(): RunRecord = RunRecord(
        bestScore = preferences.int(SprintPreferences.KEY_BEST_SCORE, 0),
        topCombo = preferences.int(SprintPreferences.KEY_TOP_COMBO, 0),
        totalFlags = preferences.int(SprintPreferences.KEY_TOTAL_FLAGS, 0),
        runCount = preferences.int(SprintPreferences.KEY_RUN_COUNT, 0)
    )

    override fun nextRunIndex(): Int = preferences.int(SprintPreferences.KEY_RUN_COUNT, 0) + 1

    override fun saveRun(result: RunResult) {
        val current = record()
        if (result.score > current.bestScore) {
            preferences.putInt(SprintPreferences.KEY_BEST_SCORE, result.score)
        }
        if (result.topCombo > current.topCombo) {
            preferences.putInt(SprintPreferences.KEY_TOP_COMBO, result.topCombo)
        }
        preferences.putInt(SprintPreferences.KEY_TOTAL_FLAGS, current.totalFlags + result.flags)
        preferences.putInt(SprintPreferences.KEY_RUN_COUNT, current.runCount + 1)
    }
}
