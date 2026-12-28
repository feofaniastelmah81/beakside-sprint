package com.medpuba6.gupmol.core.di

import android.content.Context
import com.medpuba6.gupmol.data.local.SprintPreferences
import com.medpuba6.gupmol.data.repository.SettingsRepositoryImpl
import com.medpuba6.gupmol.data.repository.SprintRepositoryImpl
import com.medpuba6.gupmol.domain.repository.SettingsRepository
import com.medpuba6.gupmol.domain.repository.SprintRepository
import com.medpuba6.gupmol.domain.usecase.GenerateSprintUseCase
import com.medpuba6.gupmol.domain.usecase.ScoreRunUseCase

object ServiceLocator {

    private var sprint: SprintRepository? = null
    private var settings: SettingsRepository? = null

    val generateSprint: GenerateSprintUseCase = GenerateSprintUseCase()
    val scoreRun: ScoreRunUseCase = ScoreRunUseCase()

    fun init(context: Context) {
        if (sprint != null && settings != null) return
        val preferences = SprintPreferences(context.applicationContext)
        sprint = SprintRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
    }

    fun sprintRepository(): SprintRepository = requireNotNull(sprint)

    fun settingsRepository(): SettingsRepository = requireNotNull(settings)
}
