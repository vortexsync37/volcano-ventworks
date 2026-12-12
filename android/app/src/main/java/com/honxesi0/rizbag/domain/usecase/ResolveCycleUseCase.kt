package com.honxesi0.rizbag.domain.usecase

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.CycleAction
import com.honxesi0.rizbag.domain.model.CycleOutcome
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.neighboursOf

class ResolveCycleUseCase {

    operator fun invoke(state: NetworkState, action: CycleAction): CycleOutcome {
        val chambers = state.chambers.toMutableList()
        val pending = chambers.map { it.incoming }
        var dissipated = state.dissipated
        var quakes = state.quakes
        val quaked = ArrayList<Int>()
        var ventedIndex = -1

        if (action is CycleAction.Vent) {
            ventedIndex = action.index
            val source = chambers[action.index]
            chambers[action.index] = source.copy(
                pressure = (source.pressure - GameConfig.VENT_PRESSURE_RELIEF).coerceAtLeast(0),
                heat = if (source.radiator) 0 else (source.heat - GameConfig.VENT_SELF_COOL).coerceAtLeast(0)
            )
            for (n in neighboursOf(action.index)) {
                val target = chambers[n]
                chambers[n] = target.copy(incoming = target.incoming + GameConfig.VENT_NEIGHBOUR_HEAT)
            }
        }

        for (i in chambers.indices) {
            val chamber = chambers[i]
            val delivered = pending[i]
            val remaining = chamber.incoming - delivered
            if (chamber.radiator) {
                dissipated += delivered
                chambers[i] = chamber.copy(incoming = remaining, sealActive = false)
                continue
            }
            if (chamber.sealActive) {
                chambers[i] = chamber.copy(incoming = remaining, sealActive = false)
                continue
            }
            chambers[i] = chamber.copy(heat = chamber.heat + delivered, incoming = remaining)
        }

        for (i in chambers.indices) {
            val chamber = chambers[i]
            if (chamber.radiator) continue
            chambers[i] = chamber.copy(pressure = chamber.pressure + chamber.pressureRise)
        }

        for (i in chambers.indices) {
            val chamber = chambers[i]
            if (chamber.radiator) continue
            if (chamber.pressure <= GameConfig.PRESSURE_SAFE) continue
            val capped = chamber.pressure.coerceAtMost(GameConfig.PRESSURE_MAX)
            val extra = (capped - GameConfig.PRESSURE_SAFE) / GameConfig.OVERHEAT_DIVISOR
            chambers[i] = chamber.copy(heat = chamber.heat + extra)
        }

        for (i in chambers.indices) {
            val chamber = chambers[i]
            if (chamber.radiator) continue
            if (chamber.pressure < GameConfig.QUAKE_PRESSURE) continue
            quakes += 1
            quaked.add(i)
            chambers[i] = chambers[i].copy(pressure = GameConfig.QUAKE_PRESSURE_RESET)
            for (n in neighboursOf(i)) {
                val target = chambers[n]
                if (target.radiator) {
                    dissipated += GameConfig.QUAKE_NEIGHBOUR_HEAT
                } else {
                    chambers[n] = target.copy(heat = target.heat + GameConfig.QUAKE_NEIGHBOUR_HEAT)
                }
            }
        }

        for (i in chambers.indices) {
            val chamber = chambers[i]
            if (chamber.radiator) continue
            chambers[i] = chamber.copy(heat = (chamber.heat - GameConfig.PASSIVE_COOL).coerceAtLeast(0))
        }

        val breachedIndex = chambers.indexOfFirst { !it.radiator && it.heat >= it.heatLimit }

        var cores = state.cores
        var rewinds = state.rewinds
        if (breachedIndex < 0) {
            val sampler = state.samplingIndex
            val sampled = chambers.getOrNull(sampler)
            if (sampled != null && !sampled.radiator) {
                val threshold = sampled.heatLimit * GameConfig.PRECISION_RATIO
                if (sampled.heat < threshold) {
                    cores += 1
                    if (cores % GameConfig.CORES_PER_REWIND == 0 && rewinds < GameConfig.REWIND_CHARGES_MAX) {
                        rewinds += 1
                    }
                }
            }
        }

        val nextCycle = state.cycle + 1
        val won = breachedIndex < 0 && state.cycle >= GameConfig.SAMPLE_CYCLES
        val next = state.copy(
            cycle = nextCycle,
            chambers = chambers.toList(),
            cores = cores,
            rewinds = rewinds,
            quakes = quakes,
            dissipated = dissipated
        )
        return CycleOutcome(
            state = next,
            ventedIndex = ventedIndex,
            quakedIndices = quaked.toList(),
            breachedIndex = breachedIndex,
            finished = breachedIndex >= 0 || won,
            won = won
        )
    }

    fun applySeal(state: NetworkState, index: Int): NetworkState {
        val chamber = state.chambers.getOrNull(index)
        if (chamber == null || chamber.radiator || chamber.sealActive || state.seals <= 0) return state
        val chambers = state.chambers.toMutableList()
        chambers[index] = chamber.copy(sealActive = true)
        return state.copy(chambers = chambers.toList(), seals = state.seals - 1)
    }
}
