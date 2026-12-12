package com.honxesi0.rizbag.presentation.app

import androidx.lifecycle.ViewModel
import com.honxesi0.rizbag.core.navigation.Screen
import com.honxesi0.rizbag.domain.model.RunResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var gameToken = 0

    fun showMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun showGame() {
        val current = _screen.value
        backStack.clear()
        if (current is Screen.Menu || current is Screen.GameOver) {
            backStack.addLast(Screen.Menu)
        }
        gameToken += 1
        _screen.value = Screen.Game(gameToken)
    }

    fun showGameOver(result: RunResult) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
