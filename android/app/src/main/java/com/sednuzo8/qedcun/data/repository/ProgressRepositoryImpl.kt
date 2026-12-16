package com.sednuzo8.qedcun.data.repository

import com.sednuzo8.qedcun.core.config.GameConfig
import com.sednuzo8.qedcun.data.local.PalacePreferences
import com.sednuzo8.qedcun.domain.model.Progress
import com.sednuzo8.qedcun.domain.model.RunResult
import com.sednuzo8.qedcun.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val preferences: PalacePreferences
) : ProgressRepository {

    override fun progress(): Progress = Progress(
        bestFloor = preferences.readInt(PalacePreferences.KEY_BEST_FLOOR, 0),
        bestScore = preferences.readInt(PalacePreferences.KEY_BEST_SCORE, 0),
        totalCards = preferences.readInt(PalacePreferences.KEY_TOTAL_CARDS, 0),
        runs = preferences.readInt(PalacePreferences.KEY_RUNS, 0),
        lastFloors = decodeHistory(preferences.readText(PalacePreferences.KEY_HISTORY, ""))
    )

    override fun record(result: RunResult): Progress {
        val current = progress()
        val floors = (listOf(result.floor) + current.lastFloors).take(GameConfig.HISTORY_SIZE)
        preferences.writeInt(
            PalacePreferences.KEY_BEST_FLOOR,
            maxOf(current.bestFloor, result.floor)
        )
        preferences.writeInt(
            PalacePreferences.KEY_BEST_SCORE,
            maxOf(current.bestScore, result.score)
        )
        preferences.writeInt(
            PalacePreferences.KEY_TOTAL_CARDS,
            current.totalCards + result.cards
        )
        preferences.writeInt(PalacePreferences.KEY_RUNS, current.runs + 1)
        preferences.writeText(PalacePreferences.KEY_HISTORY, encodeHistory(floors))
        return progress()
    }

    private fun decodeHistory(raw: String): List<Int> =
        raw.split(SEPARATOR).mapNotNull { it.trim().toIntOrNull() }

    private fun encodeHistory(floors: List<Int>): String =
        floors.joinToString(SEPARATOR)

    private companion object {
        const val SEPARATOR = ","
    }
}
