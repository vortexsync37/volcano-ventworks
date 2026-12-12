package com.honxesi0.rizbag.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.honxesi0.rizbag.core.di.AppViewModelFactory
import com.honxesi0.rizbag.core.navigation.Screen
import com.honxesi0.rizbag.core.theme.Obsidian
import com.honxesi0.rizbag.presentation.game.GameRoute
import com.honxesi0.rizbag.presentation.gameover.GameOverRoute
import com.honxesi0.rizbag.presentation.menu.MenuRoute
import com.honxesi0.rizbag.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen is Screen.Game || screen is Screen.GameOver) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (slideInHorizontally(animationSpec = tween(260)) { full -> full / 6 } +
                        fadeIn(animationSpec = tween(260))) togetherWith
                        fadeOut(animationSpec = tween(200))
                } else {
                    fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(220))
                }
            },
            label = "screenHost"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashRoute(onFinished = { appViewModel.showMenu() })
                Screen.Menu -> MenuRoute(onPlay = { appViewModel.showGame() })
                is Screen.Game -> GameRoute(
                    token = current.token,
                    onMenu = { appViewModel.showMenu() },
                    onGameOver = { result -> appViewModel.showGameOver(result) }
                )
                is Screen.GameOver -> GameOverRoute(
                    result = current.result,
                    onPlayAgain = { appViewModel.showGame() },
                    onMenu = { appViewModel.showMenu() }
                )
            }
        }
    }
}
