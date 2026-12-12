package com.honxesi0.rizbag.domain.model

enum class Protocol(val riseScale: Float, val startRewinds: Int) {
    CALM(0.8f, 3),
    STANDARD(1.0f, 2),
    CRITICAL(1.25f, 1)
}

enum class ForecastDepth { ONE, TWO }

enum class HeatReadout { GAUGE, NUMBERS }

data class StationSettings(
    val protocol: Protocol,
    val forecastDepth: ForecastDepth,
    val heatReadout: HeatReadout
)
