package com.honxesi0.rizbag.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val GRID_COLS = 3
    const val GRID_ROWS = 3
    const val CHAMBER_COUNT = 9

    const val SAMPLE_CYCLES = 12
    const val CYCLE_AUTO_MS = 9000L
    const val CYCLE_TICK_MS = 1000L
    const val CYCLE_SECONDS = 9

    const val PRESSURE_MAX = 100
    const val PRESSURE_SAFE = 70
    const val QUAKE_PRESSURE = 100
    const val QUAKE_PRESSURE_RESET = 30

    const val VENT_PRESSURE_RELIEF = 42
    const val VENT_SELF_COOL = 12
    const val VENT_NEIGHBOUR_HEAT = 14
    const val QUAKE_NEIGHBOUR_HEAT = 22
    const val OVERHEAT_DIVISOR = 3
    const val PASSIVE_COOL = 3

    const val START_PRESSURE_MIN = 42
    const val START_PRESSURE_MAX = 62
    const val PRESSURE_RISE_MIN = 5
    const val PRESSURE_RISE_MAX = 9
    const val START_HEAT_MIN = 10
    const val START_HEAT_MAX = 22
    const val HEAT_LIMIT_MIN = 68
    const val HEAT_LIMIT_MAX = 98
    const val HEAT_LIMIT_SPREAD = 6

    const val REWIND_CHARGES_MAX = 3
    const val SEAL_CHARGES = 2
    const val PRECISION_RATIO = 0.6f
    const val CORES_PER_REWIND = 3

    const val GENERATION_ATTEMPTS = 20
    const val SAFE_CYCLES_FLOOR = 7
    const val EARLIEST_BREACH_CYCLE = 3

    const val BOARD_MAX_DP = 380
    const val BOARD_FRAME_DP = 8
    const val CELL_GAP_DP = 8

    const val SEED_PRIME = 7919L
    const val SEED_MIX = 104729L
}
