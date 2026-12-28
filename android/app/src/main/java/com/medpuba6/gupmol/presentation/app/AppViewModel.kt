package com.medpuba6.gupmol.presentation.app

import androidx.lifecycle.ViewModel
import com.medpuba6.gupmol.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _current = MutableStateFlow<Screen>(Screen.Splash)
    val current: StateFlow<Screen> = _current.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private var runToken = 0

    fun push(target: Screen) {
        val from = _current.value
        if (from !is Screen.Splash) {
            backStack.addLast(from)
        }
        _current.value = target
        syncBack()
    }

    fun replaceTop(target: Screen) {
        _current.value = target
        syncBack()
    }

    fun startRun() {
        runToken++
        push(Screen.Game(runToken))
    }

    fun restartRun() {
        runToken++
        replaceTop(Screen.Game(runToken))
    }

    fun finishRun(screen: Screen.GameOver) {
        replaceTop(screen)
    }

    fun goMenu() {
        backStack.clear()
        _current.value = Screen.Menu
        syncBack()
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _current.value = previous
        syncBack()
        return true
    }

    private fun syncBack() {
        _canGoBack.value = backStack.isNotEmpty()
    }
}
