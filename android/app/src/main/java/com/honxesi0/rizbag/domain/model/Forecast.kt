package com.honxesi0.rizbag.domain.model

enum class ForecastStatus { STABLE, RISING, BREACH }

data class ChamberForecast(
    val index: Int,
    val code: String,
    val radiator: Boolean,
    val current: Int,
    val projected: Int,
    val deepProjected: Int,
    val limit: Int,
    val status: ForecastStatus
) {
    val delta: Int
        get() = projected - current

    val risk: Float
        get() = if (limit <= 0) 0f else projected.toFloat() / limit.toFloat()
}
