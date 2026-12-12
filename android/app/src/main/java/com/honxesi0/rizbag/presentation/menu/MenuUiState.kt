package com.honxesi0.rizbag.presentation.menu

import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol

data class MenuUiState(
    val loaded: Boolean = false,
    val bestCycles: Int = 0,
    val totalCores: Int = 0,
    val runsPlayed: Int = 0,
    val protocol: Protocol = Protocol.STANDARD,
    val depth: ForecastDepth = ForecastDepth.ONE,
    val readout: HeatReadout = HeatReadout.GAUGE,
    val manualOpen: Boolean = false,
    val optionsOpen: Boolean = false
) {
    val visibleStats: Int
        get() {
            var count = 0
            if (bestCycles > 0) count += 1
            if (totalCores > 0) count += 1
            if (runsPlayed > 0) count += 1
            return count
        }

    val showStats: Boolean
        get() = visibleStats >= 2
}
