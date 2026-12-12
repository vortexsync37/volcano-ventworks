package com.honxesi0.rizbag.presentation.menu

import androidx.lifecycle.ViewModel
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.domain.repository.SettingsRepository
import com.honxesi0.rizbag.domain.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val stationRepository: StationRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val settings = settingsRepository.load()
        _state.update {
            it.copy(
                loaded = true,
                bestCycles = stationRepository.bestCycles(),
                totalCores = stationRepository.totalCores(),
                runsPlayed = stationRepository.runsPlayed(),
                protocol = settings.protocol,
                depth = settings.forecastDepth,
                readout = settings.heatReadout
            )
        }
    }

    fun onManualToggle(open: Boolean) {
        _state.update { it.copy(manualOpen = open) }
    }

    fun onOptionsToggle(open: Boolean) {
        _state.update { it.copy(optionsOpen = open) }
    }

    fun onProtocol(value: Protocol) {
        settingsRepository.setProtocol(value)
        _state.update { it.copy(protocol = value) }
    }

    fun onDepth(value: ForecastDepth) {
        settingsRepository.setForecastDepth(value)
        _state.update { it.copy(depth = value) }
    }

    fun onReadout(value: HeatReadout) {
        settingsRepository.setHeatReadout(value)
        _state.update { it.copy(readout = value) }
    }
}
