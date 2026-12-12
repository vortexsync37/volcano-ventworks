package com.honxesi0.rizbag.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.CycleAction
import com.honxesi0.rizbag.domain.model.CycleOutcome
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.domain.model.RunResult
import com.honxesi0.rizbag.domain.model.StationSettings
import com.honxesi0.rizbag.domain.repository.SettingsRepository
import com.honxesi0.rizbag.domain.repository.StationRepository
import com.honxesi0.rizbag.domain.usecase.ForecastUseCase
import com.honxesi0.rizbag.domain.usecase.GenerateNetworkUseCase
import com.honxesi0.rizbag.domain.usecase.ResolveCycleUseCase
import com.honxesi0.rizbag.domain.usecase.ValidateLayoutUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val stationRepository: StationRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val resolveCycle = ResolveCycleUseCase()
    private val forecastUseCase = ForecastUseCase()
    private val generateNetwork = GenerateNetworkUseCase(ValidateLayoutUseCase(resolveCycle))

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var ticker: Job? = null
    private var flashJob: Job? = null
    private var network: NetworkState? = null
    private var snapshot: NetworkState? = null
    private var settings: StationSettings = StationSettings(
        protocol = Protocol.STANDARD,
        forecastDepth = ForecastDepth.ONE,
        heatReadout = HeatReadout.GAUGE
    )
    private var finished = false

    init {
        startRun()
    }

    private fun startRun() {
        settings = settingsRepository.load()
        val runIndex = stationRepository.takeRunIndex()
        val generated = generateNetwork(
            runIndex = runIndex,
            protocol = settings.protocol,
            roster = stationRepository.roster(),
            radiator = stationRepository.radiator(),
            fallback = { seed -> stationRepository.fallbackNetwork(seed, settings.protocol) }
        )
        network = generated
        snapshot = null
        finished = false
        publish(generated, ventedIndex = -1, quaked = emptyList())
        startTicker()
    }

    private fun publish(source: NetworkState, ventedIndex: Int, quaked: List<Int>) {
        val forecasts = forecastUseCase(source)
        _state.update { current ->
            current.copy(
                ready = true,
                cycle = source.cycle.coerceAtMost(GameConfig.SAMPLE_CYCLES),
                secondsLeft = GameConfig.CYCLE_SECONDS,
                chambers = source.chambers,
                forecasts = forecasts,
                topRisks = forecastUseCase.topRisks(forecasts, 3),
                samplingIndex = source.samplingIndex,
                cores = source.cores,
                rewinds = source.rewinds,
                seals = source.seals,
                quakes = source.quakes,
                dissipated = source.dissipated,
                sealArmed = false,
                canRewind = source.rewinds > 0 && snapshot != null,
                ventedIndex = ventedIndex,
                quakeIndices = quaked,
                readout = settings.heatReadout,
                depth = settings.forecastDepth
            )
        }
        if (ventedIndex >= 0 || quaked.isNotEmpty()) {
            flashJob?.cancel()
            flashJob = viewModelScope.launch {
                delay(420)
                _state.update { it.copy(ventedIndex = -1, quakeIndices = emptyList()) }
            }
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.CYCLE_TICK_MS)
                val current = _state.value
                if (finished || !current.ready || current.paused) continue
                val left = current.secondsLeft - 1
                if (left <= 0) {
                    resolve(CycleAction.Hold)
                } else {
                    _state.update { it.copy(secondsLeft = left) }
                }
            }
        }
    }

    fun onChamberTap(index: Int) {
        if (finished) return
        val current = network ?: return
        val chamber = current.chambers.getOrNull(index) ?: return
        if (_state.value.paused) return
        if (_state.value.sealArmed) {
            if (chamber.radiator) {
                _state.update { it.copy(sealArmed = false) }
                return
            }
            val sealedState = resolveCycle.applySeal(current, index)
            network = sealedState
            val forecasts = forecastUseCase(sealedState)
            _state.update {
                it.copy(
                    chambers = sealedState.chambers,
                    forecasts = forecasts,
                    topRisks = forecastUseCase.topRisks(forecasts, 3),
                    seals = sealedState.seals,
                    sealArmed = false
                )
            }
            return
        }
        resolve(CycleAction.Vent(index))
    }

    fun onArmSeal() {
        if (finished) return
        val current = _state.value
        if (current.seals <= 0 || current.paused) return
        _state.update { it.copy(sealArmed = !it.sealArmed) }
    }

    fun onHold() {
        if (finished || _state.value.paused) return
        resolve(CycleAction.Hold)
    }

    fun onRewind() {
        if (finished || _state.value.paused) return
        val saved = snapshot ?: return
        if (saved.rewinds <= 0) return
        val restored = saved.copy(rewinds = saved.rewinds - 1)
        network = restored
        snapshot = null
        publish(restored, ventedIndex = -1, quaked = emptyList())
    }

    fun onPauseToggle(open: Boolean) {
        _state.update { it.copy(paused = open, manualOpen = if (open) it.manualOpen else false) }
    }

    fun onManualToggle(open: Boolean) {
        _state.update { it.copy(manualOpen = open) }
    }

    fun pause() {
        ticker?.cancel()
        ticker = null
    }

    private fun resolve(action: CycleAction) {
        val current = network ?: return
        if (finished) return
        snapshot = current
        val outcome: CycleOutcome = resolveCycle(current, action)
        network = outcome.state
        if (outcome.finished) {
            finishRun(current, outcome)
            return
        }
        publish(outcome.state, outcome.ventedIndex, outcome.quakedIndices)
    }

    private fun finishRun(before: NetworkState, outcome: CycleOutcome) {
        finished = true
        pause()
        val cyclesHeld = if (outcome.won) GameConfig.SAMPLE_CYCLES else before.cycle - 1
        val failed = before.chambers.getOrNull(outcome.breachedIndex)
        val newBest = stationRepository.recordRun(cyclesHeld, outcome.state.cores)
        val result = RunResult(
            won = outcome.won,
            cyclesHeld = cyclesHeld,
            cores = outcome.state.cores,
            dissipated = outcome.state.dissipated,
            quakes = outcome.state.quakes,
            failedCode = failed?.code.orEmpty(),
            failedName = failed?.name.orEmpty(),
            failedLimit = failed?.heatLimit ?: 0,
            newBest = newBest
        )
        _state.update { it.copy(chambers = outcome.state.chambers, ventedIndex = -1) }
        _events.trySend(GameEvent.Finished(result))
    }

    override fun onCleared() {
        super.onCleared()
        ticker?.cancel()
        flashJob?.cancel()
    }
}
