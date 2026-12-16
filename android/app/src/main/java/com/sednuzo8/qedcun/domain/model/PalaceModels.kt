package com.sednuzo8.qedcun.domain.model

import com.sednuzo8.qedcun.core.config.GameConfig
import kotlin.math.abs

enum class CorridorState {
    OPEN,
    SEALED,
    ONE_WAY_FORWARD,
    ONE_WAY_BACK
}

enum class Suit {
    CROWN,
    KEY,
    MASK
}

data class Guard(
    val path: List<Int>,
    val index: Int,
    val step: Int,
    val chamber: Int
)

data class PalaceMap(
    val floor: Int,
    val seed: Int,
    val shiftIndex: Int,
    val corridors: Map<Int, CorridorState>,
    val cards: Map<Int, Suit>,
    val guards: List<Guard>,
    val entry: Int,
    val throne: Int,
    val scheduled: List<Int>
)

object PalaceGrid {

    const val COLS = GameConfig.COLS
    const val ROWS = GameConfig.ROWS
    const val CHAMBERS = GameConfig.CHAMBERS

    fun col(chamber: Int): Int = chamber % COLS

    fun row(chamber: Int): Int = chamber / COLS

    fun at(col: Int, row: Int): Int = row * COLS + col

    fun edgeId(a: Int, b: Int): Int {
        val low = minOf(a, b)
        val high = maxOf(a, b)
        return if (high - low == 1) {
            row(low) * (COLS - 1) + col(low)
        } else {
            GameConfig.HORIZONTAL_EDGES + low
        }
    }

    fun endpoints(edge: Int): Pair<Int, Int> =
        if (edge < GameConfig.HORIZONTAL_EDGES) {
            val line = edge / (COLS - 1)
            val offset = edge % (COLS - 1)
            val low = at(offset, line)
            low to (low + 1)
        } else {
            val low = edge - GameConfig.HORIZONTAL_EDGES
            low to (low + COLS)
        }

    fun horizontal(edge: Int): Boolean = edge < GameConfig.HORIZONTAL_EDGES

    fun neighbours(chamber: Int): List<Int> {
        val result = ArrayList<Int>(4)
        val column = col(chamber)
        val line = row(chamber)
        if (column > 0) result.add(chamber - 1)
        if (column < COLS - 1) result.add(chamber + 1)
        if (line > 0) result.add(chamber - COLS)
        if (line < ROWS - 1) result.add(chamber + COLS)
        return result
    }

    fun passable(state: CorridorState?, from: Int, to: Int): Boolean = when (state) {
        null -> false
        CorridorState.OPEN -> true
        CorridorState.SEALED -> false
        CorridorState.ONE_WAY_FORWARD -> from < to
        CorridorState.ONE_WAY_BACK -> from > to
    }

    fun manhattan(a: Int, b: Int): Int = abs(col(a) - col(b)) + abs(row(a) - row(b))
}
