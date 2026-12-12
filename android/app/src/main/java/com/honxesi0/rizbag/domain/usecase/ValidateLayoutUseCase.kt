package com.honxesi0.rizbag.domain.usecase

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.CycleAction
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.neighboursOf

class ValidateLayoutUseCase(private val resolve: ResolveCycleUseCase) {

    data class Report(
        val greedyCycles: Int,
        val baselineCycles: Int,
        val earliestBreach: Int
    ) {
        val solvable: Boolean
            get() = greedyCycles > GameConfig.SAMPLE_CYCLES

        val slowEnough: Boolean
            get() = baselineCycles >= GameConfig.SAFE_CYCLES_FLOOR

        val forgiving: Boolean
            get() = earliestBreach >= GameConfig.EARLIEST_BREACH_CYCLE

        val acceptable: Boolean
            get() = solvable && slowEnough && forgiving

        val score: Int
            get() = greedyCycles * 100 + baselineCycles * 10 + earliestBreach
    }

    operator fun invoke(state: NetworkState): Report {
        val greedy = simulate(state) { current -> greedyAction(current) }
        val baseline = simulate(state) { CycleAction.Hold }
        var earliest = GameConfig.SAMPLE_CYCLES + 1
        for (chamber in state.chambers) {
            if (chamber.radiator) continue
            val probe = probeFirstVent(state, chamber.index)
            if (probe < earliest) earliest = probe
        }
        return Report(greedy, baseline, earliest)
    }

    private fun probeFirstVent(start: NetworkState, index: Int): Int {
        var state = start
        var cycle = 0
        var action: CycleAction = CycleAction.Vent(index)
        while (cycle < GameConfig.EARLIEST_BREACH_CYCLE) {
            val outcome = resolve(state, action)
            cycle += 1
            if (outcome.breachedIndex >= 0) return cycle
            state = outcome.state
            action = CycleAction.Hold
        }
        return GameConfig.SAMPLE_CYCLES + 1
    }

    private fun simulate(start: NetworkState, policy: (NetworkState) -> CycleAction): Int {
        var state = start
        var cycle = 0
        while (cycle < GameConfig.SAMPLE_CYCLES) {
            val outcome = resolve(state, policy(state))
            cycle += 1
            if (outcome.breachedIndex >= 0) return cycle
            if (outcome.won) return GameConfig.SAMPLE_CYCLES + 1
            state = outcome.state
        }
        return GameConfig.SAMPLE_CYCLES + 1
    }

    fun greedyAction(state: NetworkState): CycleAction {
        var bestIndex = -1
        var bestScore = holdScore(state)
        for (chamber in state.chambers) {
            if (chamber.radiator) continue
            val score = ventScore(state, chamber.index)
            if (score > bestScore) {
                bestScore = score
                bestIndex = chamber.index
            }
        }
        return if (bestIndex < 0) CycleAction.Hold else CycleAction.Vent(bestIndex)
    }

    private fun holdScore(state: NetworkState): Float {
        var risk = 0f
        for (chamber in state.chambers) {
            if (chamber.radiator) continue
            if (chamber.pressure + chamber.pressureRise >= GameConfig.QUAKE_PRESSURE) risk += 45f
        }
        return -risk
    }

    private fun ventScore(state: NetworkState, index: Int): Float {
        val chamber = state.chambers[index]
        var score = chamber.pressure * 0.55f + chamber.heat * 0.45f
        if (chamber.pressure + chamber.pressureRise >= GameConfig.QUAKE_PRESSURE) score += 70f
        for (n in neighboursOf(index)) {
            val target = state.chambers[n]
            if (target.radiator) {
                score += 18f
                continue
            }
            val after = target.heat + target.incoming + GameConfig.VENT_NEIGHBOUR_HEAT
            val ratio = if (target.heatLimit <= 0) 0f else after.toFloat() / target.heatLimit.toFloat()
            score -= (ratio - 0.45f).coerceAtLeast(0f) * 160f
            if (ratio >= 0.95f) score -= 300f
        }
        return score
    }
}
