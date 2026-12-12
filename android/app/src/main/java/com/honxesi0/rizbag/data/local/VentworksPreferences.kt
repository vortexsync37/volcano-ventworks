package com.honxesi0.rizbag.data.local

import android.content.Context
import android.content.SharedPreferences

class VentworksPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readString(key: String, fallback: String): String =
        prefs.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    companion object {
        private const val STORE = "ventworks_station"
        const val KEY_BEST_CYCLES = "best_cycles"
        const val KEY_TOTAL_CORES = "total_cores"
        const val KEY_RUNS_PLAYED = "runs_played"
        const val KEY_RUN_INDEX = "run_index"
        const val KEY_PROTOCOL = "protocol"
        const val KEY_FORECAST_DEPTH = "forecast_depth"
        const val KEY_HEAT_READOUT = "heat_readout"
    }
}
