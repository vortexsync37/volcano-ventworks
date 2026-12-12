package com.honxesi0.rizbag.domain.model

import com.honxesi0.rizbag.core.config.GameConfig

data class Instrument(
    val code: String,
    val name: String,
    val baseLimit: Int
)

data class Chamber(
    val index: Int,
    val code: String,
    val name: String,
    val radiator: Boolean,
    val heat: Int,
    val heatLimit: Int,
    val pressure: Int,
    val pressureRise: Int,
    val incoming: Int,
    val sealActive: Boolean
) {
    val heatRatio: Float
        get() = if (radiator || heatLimit <= 0) 0f else heat.toFloat() / heatLimit.toFloat()

    val pressureRatio: Float
        get() = pressure.toFloat() / GameConfig.PRESSURE_MAX.toFloat()
}

fun neighboursOf(index: Int): List<Int> {
    val row = index / GameConfig.GRID_COLS
    val col = index % GameConfig.GRID_COLS
    val result = ArrayList<Int>(4)
    if (row > 0) result.add(index - GameConfig.GRID_COLS)
    if (row < GameConfig.GRID_ROWS - 1) result.add(index + GameConfig.GRID_COLS)
    if (col > 0) result.add(index - 1)
    if (col < GameConfig.GRID_COLS - 1) result.add(index + 1)
    return result
}
