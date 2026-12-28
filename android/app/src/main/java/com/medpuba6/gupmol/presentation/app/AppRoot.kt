package com.medpuba6.gupmol.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medpuba6.gupmol.core.di.AppViewModelFactory
import com.medpuba6.gupmol.core.navigation.Screen
import com.medpuba6.gupmol.presentation.game.GameScreen
import com.medpuba6.gupmol.presentation.gameover.GameOverScreen
import com.medpuba6.gupmol.presentation.menu.MenuScreen
import com.medpuba6.gupmol.presentation.rules.RulesPanel
import com.medpuba6.gupmol.presentation.settings.SettingsPanel
import com.medpuba6.gupmol.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.current.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) {
        appViewModel.back()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(260))
            },
            label = "screenHost"
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.replaceTop(Screen.Menu) }
                )

                is Screen.Menu -> MenuScreen(
                    onStartRun = { appViewModel.startRun() },
                    onRules = { appViewModel.push(Screen.Rules) },
                    onSettings = { appViewModel.push(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    runToken = target.runToken,
                    onFinished = { result -> appViewModel.finishRun(Screen.GameOver(result)) },
                    onQuit = { appViewModel.goMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = target.result,
                    onPlayAgain = { appViewModel.restartRun() },
                    onMenu = { appViewModel.goMenu() }
                )

                is Screen.Rules -> RulesPanel(
                    onBack = { appViewModel.goMenu() }
                )

                is Screen.Settings -> SettingsPanel(
                    onBack = { appViewModel.goMenu() }
                )
            }
        }
    }
}
