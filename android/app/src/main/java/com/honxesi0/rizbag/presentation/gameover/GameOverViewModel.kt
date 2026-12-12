package com.honxesi0.rizbag.presentation.gameover

import androidx.lifecycle.ViewModel
import com.honxesi0.rizbag.domain.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val bestCycles: Int = 0,
    val totalCores: Int = 0
)

class GameOverViewModel(
    private val stationRepository: StationRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                bestCycles = stationRepository.bestCycles(),
                totalCores = stationRepository.totalCores()
            )
        }
    }
}
