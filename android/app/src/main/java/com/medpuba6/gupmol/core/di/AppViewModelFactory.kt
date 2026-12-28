package com.medpuba6.gupmol.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.medpuba6.gupmol.presentation.app.AppViewModel
import com.medpuba6.gupmol.presentation.game.GameViewModel
import com.medpuba6.gupmol.presentation.gameover.GameOverViewModel
import com.medpuba6.gupmol.presentation.menu.MenuViewModel
import com.medpuba6.gupmol.presentation.settings.SettingsViewModel
import com.medpuba6.gupmol.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AppViewModel::class.java) ->
            AppViewModel() as T

        modelClass.isAssignableFrom(SplashViewModel::class.java) ->
            SplashViewModel() as T

        modelClass.isAssignableFrom(MenuViewModel::class.java) ->
            MenuViewModel(ServiceLocator.sprintRepository(), ServiceLocator.settingsRepository()) as T

        modelClass.isAssignableFrom(GameViewModel::class.java) ->
            GameViewModel(
                ServiceLocator.sprintRepository(),
                ServiceLocator.settingsRepository(),
                ServiceLocator.generateSprint,
                ServiceLocator.scoreRun
            ) as T

        modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
            GameOverViewModel(ServiceLocator.sprintRepository()) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(ServiceLocator.settingsRepository()) as T

        else -> throw IllegalArgumentException(modelClass.name)
    }
}
