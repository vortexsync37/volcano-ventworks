package com.honxesi0.rizbag.data.repository

import com.honxesi0.rizbag.data.local.VentworksPreferences
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.domain.model.StationSettings
import com.honxesi0.rizbag.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: VentworksPreferences
) : SettingsRepository {

    override fun load(): StationSettings = StationSettings(
        protocol = readEnum(
            VentworksPreferences.KEY_PROTOCOL,
            Protocol.STANDARD
        ) { name -> Protocol.entries.firstOrNull { it.name == name } },
        forecastDepth = readEnum(
            VentworksPreferences.KEY_FORECAST_DEPTH,
            ForecastDepth.ONE
        ) { name -> ForecastDepth.entries.firstOrNull { it.name == name } },
        heatReadout = readEnum(
            VentworksPreferences.KEY_HEAT_READOUT,
            HeatReadout.GAUGE
        ) { name -> HeatReadout.entries.firstOrNull { it.name == name } }
    )

    override fun setProtocol(value: Protocol) {
        preferences.writeString(VentworksPreferences.KEY_PROTOCOL, value.name)
    }

    override fun setForecastDepth(value: ForecastDepth) {
        preferences.writeString(VentworksPreferences.KEY_FORECAST_DEPTH, value.name)
    }

    override fun setHeatReadout(value: HeatReadout) {
        preferences.writeString(VentworksPreferences.KEY_HEAT_READOUT, value.name)
    }

    private fun <T> readEnum(key: String, fallback: T, parse: (String) -> T?): T {
        val stored = preferences.readString(key, fallback.toString())
        return parse(stored) ?: fallback
    }
}
