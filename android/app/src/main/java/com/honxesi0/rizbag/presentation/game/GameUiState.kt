package com.honxesi0.rizbag.presentation.game

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.ChamberForecast
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.RunResult

data class GameUiState(
    val ready: Boolean = false,
    val cycle: Int = 1,
    val totalCycles: Int = GameConfig.SAMPLE_CYCLES,
    val secondsLeft: Int = GameConfig.CYCLE_SECONDS,
    val chambers: List<Chamber> = emptyList(),
    val forecasts: List<ChamberForecast> = emptyList(),
    val topRisks: List<ChamberForecast> = emptyList(),
    val samplingIndex: Int = -1,
    val cores: Int = 0,
    val rewinds: Int = 0,
    val seals: Int = 0,
    val quakes: Int = 0,
    val dissipated: Int = 0,
    val sealArmed: Boolean = false,
    val canRewind: Boolean = false,
    val ventedIndex: Int = -1,
    val quakeIndices: List<Int> = emptyList(),
    val paused: Boolean = false,
    val manualOpen: Boolean = false,
    val readout: HeatReadout = HeatReadout.GAUGE,
    val depth: ForecastDepth = ForecastDepth.ONE
)

sealed interface GameEvent {
    data class Finished(val result: RunResult) : GameEvent
}
