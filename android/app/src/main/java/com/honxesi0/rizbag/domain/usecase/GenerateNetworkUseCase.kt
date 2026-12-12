package com.honxesi0.rizbag.domain.usecase

import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.Instrument
import com.honxesi0.rizbag.domain.model.NetworkState
import com.honxesi0.rizbag.domain.model.Protocol
import kotlin.math.roundToInt
import kotlin.random.Random

class GenerateNetworkUseCase(private val validate: ValidateLayoutUseCase) {

    private val radiatorSlots = listOf(4, 1, 3, 5, 7)

    operator fun invoke(
        runIndex: Int,
        protocol: Protocol,
        roster: List<Instrument>,
        radiator: Instrument,
        fallback: (Long) -> NetworkState
    ): NetworkState {
        val seed = runIndex.toLong() * GameConfig.SEED_PRIME xor (runIndex + 1).toLong() * GameConfig.SEED_MIX
        var best: NetworkState? = null
        var bestScore = -1
        var attempt = 0
        while (attempt < GameConfig.GENERATION_ATTEMPTS) {
            val attemptSeed = seed + attempt * GameConfig.SEED_MIX
            val candidate = build(attemptSeed, protocol, roster, radiator)
            val report = validate(candidate)
            if (report.acceptable) return candidate
            if (report.slowEnough && report.score > bestScore) {
                bestScore = report.score
                best = candidate
            }
            attempt += 1
        }
        return best ?: fallback(seed)
    }

    private fun build(
        seed: Long,
        protocol: Protocol,
        roster: List<Instrument>,
        radiator: Instrument
    ): NetworkState {
        val random = Random(seed)
        val radiatorCell = radiatorSlots[random.nextInt(radiatorSlots.size)]
        val order = roster.shuffled(random)
        val chambers = ArrayList<Chamber>(GameConfig.CHAMBER_COUNT)
        var cursor = 0
        for (index in 0 until GameConfig.CHAMBER_COUNT) {
            if (index == radiatorCell) {
                chambers.add(
                    Chamber(
                        index = index,
                        code = radiator.code,
                        name = radiator.name,
                        radiator = true,
                        heat = 0,
                        heatLimit = 0,
                        pressure = 0,
                        pressureRise = 0,
                        incoming = 0,
                        sealActive = false
                    )
                )
                continue
            }
            val instrument = order[cursor % order.size]
            cursor += 1
            val spread = random.nextInt(-GameConfig.HEAT_LIMIT_SPREAD, GameConfig.HEAT_LIMIT_SPREAD + 1)
            val limit = (instrument.baseLimit + spread)
                .coerceIn(GameConfig.HEAT_LIMIT_MIN, GameConfig.HEAT_LIMIT_MAX)
            val rawRise = random.nextInt(GameConfig.PRESSURE_RISE_MIN, GameConfig.PRESSURE_RISE_MAX + 1)
            chambers.add(
                Chamber(
                    index = index,
                    code = instrument.code,
                    name = instrument.name,
                    radiator = false,
                    heat = random.nextInt(GameConfig.START_HEAT_MIN, GameConfig.START_HEAT_MAX + 1),
                    heatLimit = limit,
                    pressure = random.nextInt(GameConfig.START_PRESSURE_MIN, GameConfig.START_PRESSURE_MAX + 1),
                    pressureRise = (rawRise * protocol.riseScale).roundToInt().coerceAtLeast(1),
                    incoming = 0,
                    sealActive = false
                )
            )
        }
        return NetworkState(
            seed = seed,
            cycle = 1,
            chambers = chambers.toList(),
            samplingOrder = samplingOrder(chambers, random),
            cores = 0,
            rewinds = protocol.startRewinds,
            seals = GameConfig.SEAL_CHARGES,
            quakes = 0,
            dissipated = 0
        )
    }

    private fun samplingOrder(chambers: List<Chamber>, random: Random): List<Int> {
        val instruments = chambers.filter { !it.radiator }.map { it.index }
        val order = ArrayList<Int>(GameConfig.SAMPLE_CYCLES)
        order.addAll(instruments.shuffled(random))
        while (order.size < GameConfig.SAMPLE_CYCLES) {
            order.addAll(instruments.shuffled(random))
        }
        return order.take(GameConfig.SAMPLE_CYCLES)
    }
}
