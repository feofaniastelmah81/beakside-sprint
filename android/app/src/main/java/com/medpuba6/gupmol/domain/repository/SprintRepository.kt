package com.medpuba6.gupmol.domain.repository

import com.medpuba6.gupmol.domain.model.RunRecord
import com.medpuba6.gupmol.domain.model.RunResult

interface SprintRepository {
    fun record(): RunRecord
    fun nextRunIndex(): Int
    fun saveRun(result: RunResult)
}
