package com.honxesi0.rizbag.domain.repository

import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.domain.model.StationSettings

interface SettingsRepository {
    fun load(): StationSettings
    fun setProtocol(value: Protocol)
    fun setForecastDepth(value: ForecastDepth)
    fun setHeatReadout(value: HeatReadout)
}
