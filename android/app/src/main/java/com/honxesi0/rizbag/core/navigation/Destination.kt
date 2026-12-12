package com.honxesi0.rizbag.core.navigation

import com.honxesi0.rizbag.domain.model.RunResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val token: Int) : Screen
    data class GameOver(val result: RunResult) : Screen
}
