package com.honxesi0.rizbag.domain.model

data class RunResult(
    val won: Boolean,
    val cyclesHeld: Int,
    val cores: Int,
    val dissipated: Int,
    val quakes: Int,
    val failedCode: String,
    val failedName: String,
    val failedLimit: Int,
    val newBest: Boolean
)
