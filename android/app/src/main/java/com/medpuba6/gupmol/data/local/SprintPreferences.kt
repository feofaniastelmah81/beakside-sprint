package com.medpuba6.gupmol.data.local

import android.content.Context
import android.content.SharedPreferences

class SprintPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun text(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun putText(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun flag(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun putFlag(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE = "beakside_sprint"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOP_COMBO = "top_combo"
        const val KEY_TOTAL_FLAGS = "total_flags"
        const val KEY_RUN_COUNT = "run_count"
        const val KEY_CONTROL = "control_scheme"
        const val KEY_PACE = "pace"
        const val KEY_LANE_HINTS = "lane_hints"
    }
}
