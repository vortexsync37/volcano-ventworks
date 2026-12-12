package com.honxesi0.rizbag.core.di

import android.content.Context
import com.honxesi0.rizbag.data.local.VentworksPreferences
import com.honxesi0.rizbag.data.repository.SettingsRepositoryImpl
import com.honxesi0.rizbag.data.repository.StationRepositoryImpl
import com.honxesi0.rizbag.domain.repository.SettingsRepository
import com.honxesi0.rizbag.domain.repository.StationRepository

object ServiceLocator {

    private var station: StationRepository? = null
    private var settings: SettingsRepository? = null

    fun initialize(context: Context) {
        if (station != null && settings != null) return
        val preferences = VentworksPreferences(context.applicationContext)
        station = StationRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
    }

    fun stationRepository(): StationRepository {
        val current = station
        if (current != null) return current
        throw IllegalStateException(NOT_READY)
    }

    fun settingsRepository(): SettingsRepository {
        val current = settings
        if (current != null) return current
        throw IllegalStateException(NOT_READY)
    }

    private const val NOT_READY = "ServiceLocator.initialize must run before any ViewModel is created"
}
