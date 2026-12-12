package com.honxesi0.rizbag.domain.model

data class NetworkState(
    val seed: Long,
    val cycle: Int,
    val chambers: List<Chamber>,
    val samplingOrder: List<Int>,
    val cores: Int,
    val rewinds: Int,
    val seals: Int,
    val quakes: Int,
    val dissipated: Int
) {
    val samplingIndex: Int
        get() = if (samplingOrder.isEmpty()) -1 else samplingOrder[(cycle - 1) % samplingOrder.size]
}

sealed interface CycleAction {
    data class Vent(val index: Int) : CycleAction
    data object Hold : CycleAction
}

data class CycleOutcome(
    val state: NetworkState,
    val ventedIndex: Int,
    val quakedIndices: List<Int>,
    val breachedIndex: Int,
    val finished: Boolean,
    val won: Boolean
)
