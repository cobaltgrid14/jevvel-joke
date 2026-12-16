package com.sednuzo8.qedcun.data.local

import android.content.Context
import android.content.SharedPreferences

class PalacePreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun readText(key: String, fallback: String): String =
        store.getString(key, fallback) ?: fallback

    fun writeText(key: String, value: String) {
        store.edit().putString(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "jevvel_joke_store"
        const val KEY_BEST_FLOOR = "best_floor"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOTAL_CARDS = "total_cards"
        const val KEY_RUNS = "runs_played"
        const val KEY_HISTORY = "floor_history"
        const val KEY_RUMOUR = "court_rumour"
        const val KEY_GUARD_PATHS = "guard_paths"
        const val KEY_ENTRY_FLOOR = "entry_floor"
    }
}
