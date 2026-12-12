package com.honxesi0.rizbag.domain.usecase

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.ChamberForecast
import com.honxesi0.rizbag.domain.model.ForecastStatus
import com.honxesi0.rizbag.domain.model.NetworkState

class ForecastUseCase {

    operator fun invoke(state: NetworkState): List<ChamberForecast> =
        state.chambers.map { chamber -> forecastFor(chamber) }

    fun topRisks(forecasts: List<ChamberForecast>, count: Int): List<ChamberForecast> =
        forecasts.filter { !it.radiator }
            .sortedByDescending { it.risk }
            .take(count)

    private fun forecastFor(chamber: Chamber): ChamberForecast {
        if (chamber.radiator) {
            return ChamberForecast(
                index = chamber.index,
                code = chamber.code,
                radiator = true,
                current = 0,
                projected = 0,
                deepProjected = 0,
                limit = 0,
                status = ForecastStatus.STABLE
            )
        }
        val incoming = if (chamber.sealActive) 0 else chamber.incoming
        val firstPressure = chamber.pressure + chamber.pressureRise
        val first = step(chamber.heat, incoming, firstPressure)
        val secondPressure = firstPressure + chamber.pressureRise
        val second = step(first, 0, secondPressure)
        val status = when {
            first >= chamber.heatLimit -> ForecastStatus.BREACH
            first > chamber.heat -> ForecastStatus.RISING
            else -> ForecastStatus.STABLE
        }
        return ChamberForecast(
            index = chamber.index,
            code = chamber.code,
            radiator = false,
            current = chamber.heat,
            projected = first,
            deepProjected = second,
            limit = chamber.heatLimit,
            status = status
        )
    }

    private fun step(heat: Int, incoming: Int, pressure: Int): Int {
        val overheat = if (pressure > GameConfig.PRESSURE_SAFE) {
            (pressure.coerceAtMost(GameConfig.PRESSURE_MAX) - GameConfig.PRESSURE_SAFE) / GameConfig.OVERHEAT_DIVISOR
        } else {
            0
        }
        val next = heat + incoming + overheat - GameConfig.PASSIVE_COOL
        return if (next < 0) 0 else next
    }
}
