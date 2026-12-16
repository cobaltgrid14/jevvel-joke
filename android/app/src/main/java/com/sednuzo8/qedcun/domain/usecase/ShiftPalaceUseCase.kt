package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.core.config.GameConfig
import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import com.sednuzo8.qedcun.domain.model.PalaceMap
import kotlin.random.Random

class ShiftPalaceUseCase(private val verify: VerifyPalaceUseCase) {

    fun schedule(map: PalaceMap): PalaceMap {
        val random = Random(map.seed * 31 + map.shiftIndex * GameConfig.SEED_FLOOR_FACTOR + 17)
        val edges = (0 until GameConfig.EDGES)
            .shuffled(random)
            .take(GameConfig.shiftStrength(map.floor))
            .sorted()
        return map.copy(scheduled = edges)
    }

    operator fun invoke(map: PalaceMap, from: Int, cardsNeeded: Int): PalaceMap {
        val random = Random(map.seed * 131 + map.shiftIndex * GameConfig.SEED_ATTEMPT_FACTOR + 7)
        val corridors = HashMap(map.corridors)
        for (edge in map.scheduled) {
            corridors[edge] = when (corridors[edge]) {
                CorridorState.ONE_WAY_FORWARD -> CorridorState.ONE_WAY_BACK
                CorridorState.ONE_WAY_BACK -> CorridorState.ONE_WAY_FORWARD
                CorridorState.SEALED -> CorridorState.OPEN
                else -> when (random.nextInt(3)) {
                    0 -> CorridorState.ONE_WAY_FORWARD
                    1 -> CorridorState.ONE_WAY_BACK
                    else -> CorridorState.SEALED
                }
            }
        }
        val mutated = map.copy(corridors = corridors, shiftIndex = map.shiftIndex + 1)
        val walkable = repair(mutated, from, cardsNeeded)
        return schedule(repair(walkable, mutated.entry, cardsNeeded))
    }

    private fun repair(map: PalaceMap, from: Int, cardsNeeded: Int): PalaceMap {
        var current = map
        var rounds = 0
        while (rounds < GameConfig.REPAIR_ATTEMPTS) {
            val seen = verify.reachable(current.corridors, from)
            val throneBlocked = !seen.contains(current.throne)
            val availableCards = current.cards.keys.count { seen.contains(it) }
            if (!throneBlocked && availableCards >= cardsNeeded) return current
            val target = if (throneBlocked) {
                current.throne
            } else {
                current.cards.keys
                    .filter { !seen.contains(it) }
                    .minByOrNull { PalaceGrid.manhattan(from, it) }
            }
            if (target == null) return current
            current = openTowards(current, from, target)
            rounds++
        }
        return current
    }

    private fun openTowards(map: PalaceMap, from: Int, target: Int): PalaceMap {
        val corridors = HashMap(map.corridors)
        var node = from
        var guard = 0
        while (node != target && guard < PalaceGrid.CHAMBERS) {
            val next = stepTowards(node, target)
            corridors[PalaceGrid.edgeId(node, next)] = CorridorState.OPEN
            node = next
            guard++
        }
        return map.copy(corridors = corridors)
    }

    private fun stepTowards(from: Int, target: Int): Int {
        val columnDelta = PalaceGrid.col(target) - PalaceGrid.col(from)
        val rowDelta = PalaceGrid.row(target) - PalaceGrid.row(from)
        return when {
            columnDelta > 0 -> from + 1
            columnDelta < 0 -> from - 1
            rowDelta > 0 -> from + PalaceGrid.COLS
            else -> from - PalaceGrid.COLS
        }
    }
}
