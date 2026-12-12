package com.honxesi0.rizbag.data.repository

import com.honxesi0.rizbag.data.local.VentworksPreferences
import com.honxesi0.rizbag.data.sample.SampleData
import com.honxesi0.rizbag.domain.model.Instrument
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.domain.repository.StationRepository

class StationRepositoryImpl(
    private val preferences: VentworksPreferences
) : StationRepository {

    override fun roster(): List<Instrument> = SampleData.roster

    override fun radiator(): Instrument = SampleData.radiator

    override fun fallbackNetwork(seed: Long, protocol: Protocol): NetworkState =
        SampleData.fallbackNetwork(seed, protocol)

    override fun bestCycles(): Int =
        preferences.readInt(VentworksPreferences.KEY_BEST_CYCLES, 0)

    override fun totalCores(): Int =
        preferences.readInt(VentworksPreferences.KEY_TOTAL_CORES, 0)

    override fun runsPlayed(): Int =
        preferences.readInt(VentworksPreferences.KEY_RUNS_PLAYED, 0)

    override fun takeRunIndex(): Int {
        val next = preferences.readInt(VentworksPreferences.KEY_RUN_INDEX, 0) + 1
        preferences.writeInt(VentworksPreferences.KEY_RUN_INDEX, next)
        return next
    }

    override fun recordRun(cyclesHeld: Int, cores: Int): Boolean {
        preferences.writeInt(
            VentworksPreferences.KEY_RUNS_PLAYED,
            preferences.readInt(VentworksPreferences.KEY_RUNS_PLAYED, 0) + 1
        )
        preferences.writeInt(
            VentworksPreferences.KEY_TOTAL_CORES,
            preferences.readInt(VentworksPreferences.KEY_TOTAL_CORES, 0) + cores
        )
        val best = preferences.readInt(VentworksPreferences.KEY_BEST_CYCLES, 0)
        if (cyclesHeld > best) {
            preferences.writeInt(VentworksPreferences.KEY_BEST_CYCLES, cyclesHeld)
            return true
        }
        return false
    }
}
