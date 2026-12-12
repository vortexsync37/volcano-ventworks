package com.honxesi0.rizbag.domain.repository

import com.honxesi0.rizbag.domain.model.Instrument
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.Protocol

interface StationRepository {
    fun roster(): List<Instrument>
    fun radiator(): Instrument
    fun fallbackNetwork(seed: Long, protocol: Protocol): NetworkState
    fun bestCycles(): Int
    fun totalCores(): Int
    fun runsPlayed(): Int
    fun takeRunIndex(): Int
    fun recordRun(cyclesHeld: Int, cores: Int): Boolean
}
