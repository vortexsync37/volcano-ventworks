package com.honxesi0.rizbag.data.sample

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.Instrument
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.Protocol
import kotlin.math.roundToInt

object SampleData {

    val radiator = Instrument("RAD", "Coolant Radiator", 0)

    val roster = listOf(
        Instrument("SEIS", "Seismograph Array", 88),
        Instrument("SPEC", "Gas Spectrometer", 76),
        Instrument("TILT", "Tiltmeter Ring", 92),
        Instrument("THRM", "Thermal Camera", 72),
        Instrument("MAGN", "Magnetometer", 84),
        Instrument("RADN", "Radon Sniffer", 74),
        Instrument("GRAV", "Gravimeter", 95),
        Instrument("SONC", "Infrasound Mic", 80)
    )

    private val fallbackCells = listOf(
        FallbackCell("SEIS", 44, 5, 12, 88),
        FallbackCell("SPEC", 50, 6, 14, 76),
        FallbackCell("TILT", 46, 5, 10, 92),
        FallbackCell("THRM", 48, 6, 12, 72),
        FallbackCell("RAD", 0, 0, 0, 0),
        FallbackCell("MAGN", 52, 6, 16, 84),
        FallbackCell("RADN", 42, 5, 10, 74),
        FallbackCell("GRAV", 54, 7, 14, 95),
        FallbackCell("SONC", 46, 5, 12, 80)
    )

    private val fallbackSampling = listOf(1, 3, 6, 0, 5, 8, 2, 7, 1, 3, 6, 0)

    fun fallbackNetwork(seed: Long, protocol: Protocol): NetworkState {
        val chambers = fallbackCells.mapIndexed { index, cell ->
            val instrument = instrumentFor(cell.code)
            val isRadiator = cell.code == radiator.code
            Chamber(
                index = index,
                code = instrument.code,
                name = instrument.name,
                radiator = isRadiator,
                heat = cell.heat,
                heatLimit = cell.limit,
                pressure = cell.pressure,
                pressureRise = if (isRadiator) 0 else (cell.rise * protocol.riseScale).roundToInt().coerceAtLeast(1),
                incoming = 0,
                sealActive = false
            )
        }
        return NetworkState(
            seed = seed,
            cycle = 1,
            chambers = chambers,
            samplingOrder = fallbackSampling,
            cores = 0,
            rewinds = protocol.startRewinds,
            seals = GameConfig.SEAL_CHARGES,
            quakes = 0,
            dissipated = 0
        )
    }

    private fun instrumentFor(code: String): Instrument =
        if (code == radiator.code) radiator else roster.first { it.code == code }

    private data class FallbackCell(
        val code: String,
        val pressure: Int,
        val rise: Int,
        val heat: Int,
        val limit: Int
    )
}
