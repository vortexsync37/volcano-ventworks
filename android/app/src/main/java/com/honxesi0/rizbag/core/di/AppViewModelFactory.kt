package com.honxesi0.rizbag.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.honxesi0.rizbag.presentation.app.AppViewModel
import com.honxesi0.rizbag.presentation.game.GameViewModel
import com.honxesi0.rizbag.presentation.gameover.GameOverViewModel
import com.honxesi0.rizbag.presentation.menu.MenuViewModel
import com.honxesi0.rizbag.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val model: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                ServiceLocator.stationRepository(),
                ServiceLocator.settingsRepository()
            )
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                ServiceLocator.stationRepository(),
                ServiceLocator.settingsRepository()
            )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(
                ServiceLocator.stationRepository()
            )
            else -> throw IllegalArgumentException(UNKNOWN + modelClass.name)
        }
        return model as T
    }

    private const val UNKNOWN = "Unknown ViewModel class: "
}
