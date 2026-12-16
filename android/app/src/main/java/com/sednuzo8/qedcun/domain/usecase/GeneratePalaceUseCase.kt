package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.core.config.GameConfig
import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.Guard
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import com.sednuzo8.qedcun.domain.model.PalaceMap
import com.sednuzo8.qedcun.domain.model.Suit
import kotlin.random.Random

class GeneratePalaceUseCase(
    private val verify: VerifyPalaceUseCase,
    private val shift: ShiftPalaceUseCase
) {

    operator fun invoke(floor: Int): PalaceMap {
        val entry = PalaceGrid.at(GameConfig.ENTRY_COL, GameConfig.ENTRY_ROW)
        val throne = PalaceGrid.at(GameConfig.THRONE_COL, GameConfig.THRONE_ROW)
        val required = GameConfig.cardsRequired(floor)
        var attempt = 0
        while (attempt < GameConfig.GENERATION_ATTEMPTS) {
            val seed = (floor * GameConfig.SEED_FLOOR_FACTOR) xor
                (attempt * GameConfig.SEED_ATTEMPT_FACTOR)
            val candidate = build(floor, seed, entry, throne)
            if (verify(candidate, entry, required)) return shift.schedule(candidate)
            attempt++
        }
        return shift.schedule(fallback(floor, entry, throne))
    }

    private fun build(floor: Int, seed: Int, entry: Int, throne: Int): PalaceMap {
        val random = Random(seed)
        val corridors = HashMap<Int, CorridorState>()
        for (edge in 0 until GameConfig.EDGES) {
            corridors[edge] = CorridorState.OPEN
        }
        val order = (0 until GameConfig.EDGES).shuffled(random)
        var cursor = 0
        var sealed = 0
        while (sealed < GameConfig.sealedCorridors(floor) && cursor < order.size) {
            corridors[order[cursor]] = CorridorState.SEALED
            cursor++
            sealed++
        }
        var oneWay = 0
        while (oneWay < GameConfig.oneWayCorridors(floor) && cursor < order.size) {
            corridors[order[cursor]] = if (random.nextBoolean()) {
                CorridorState.ONE_WAY_FORWARD
            } else {
                CorridorState.ONE_WAY_BACK
            }
            cursor++
            oneWay++
        }
        return PalaceMap(
            floor = floor,
            seed = seed,
            shiftIndex = 0,
            corridors = corridors,
            cards = placeCards(floor, random, entry, throne),
            guards = placeGuards(floor, random, entry, throne),
            entry = entry,
            throne = throne,
            scheduled = emptyList()
        )
    }

    private fun placeCards(floor: Int, random: Random, entry: Int, throne: Int): Map<Int, Suit> {
        val pool = (0 until PalaceGrid.CHAMBERS)
            .filter { it != entry && it != throne }
            .toMutableList()
        if (pool.isEmpty()) return emptyMap()
        val chosen = ArrayList<Int>()
        val target = minOf(GameConfig.cardsOnMap(floor), pool.size)
        val first = pool[random.nextInt(pool.size)]
        chosen.add(first)
        pool.remove(first)
        while (chosen.size < target && pool.isNotEmpty()) {
            var best = pool[0]
            var bestDistance = -1
            for (candidate in pool) {
                var closest = Int.MAX_VALUE
                for (placed in chosen) {
                    val distance = PalaceGrid.manhattan(placed, candidate)
                    if (distance < closest) closest = distance
                }
                if (closest > bestDistance) {
                    bestDistance = closest
                    best = candidate
                }
            }
            chosen.add(best)
            pool.remove(best)
        }
        val suits = Suit.values()
        val cards = LinkedHashMap<Int, Suit>()
        for (chamber in chosen) {
            cards[chamber] = suits[random.nextInt(suits.size)]
        }
        return cards
    }

    private fun placeGuards(floor: Int, random: Random, entry: Int, throne: Int): List<Guard> {
        val guards = ArrayList<Guard>()
        val used = HashSet<Int>()
        var tries = 0
        while (guards.size < GameConfig.guards(floor) && tries < 240) {
            tries++
            val horizontal = random.nextBoolean()
            val length = 2 + random.nextInt(3)
            val column = random.nextInt(PalaceGrid.COLS)
            val line = random.nextInt(PalaceGrid.ROWS)
            val path = ArrayList<Int>()
            var valid = true
            for (step in 0 until length) {
                val stepColumn = if (horizontal) column + step else column
                val stepRow = if (horizontal) line else line + step
                if (stepColumn >= PalaceGrid.COLS || stepRow >= PalaceGrid.ROWS) {
                    valid = false
                    break
                }
                val chamber = PalaceGrid.at(stepColumn, stepRow)
                if (chamber == entry || chamber == throne || used.contains(chamber)) {
                    valid = false
                    break
                }
                path.add(chamber)
            }
            if (!valid || path.size < 2) continue
            used.addAll(path)
            val index = random.nextInt(path.size)
            guards.add(
                Guard(
                    path = path,
                    index = index,
                    step = if (random.nextBoolean()) 1 else -1,
                    chamber = path[index]
                )
            )
        }
        return guards
    }

    private fun fallback(floor: Int, entry: Int, throne: Int): PalaceMap {
        val corridors = HashMap<Int, CorridorState>()
        for (edge in 0 until GameConfig.EDGES) {
            corridors[edge] = CorridorState.OPEN
        }
        val suits = Suit.values()
        val cards = LinkedHashMap<Int, Suit>()
        val slots = FALLBACK_CARD_SLOTS.take(GameConfig.cardsOnMap(floor))
        for (position in slots.indices) {
            cards[slots[position]] = suits[position % suits.size]
        }
        val patrol = listOf(
            PalaceGrid.at(0, 2),
            PalaceGrid.at(1, 2),
            PalaceGrid.at(2, 2)
        )
        return PalaceMap(
            floor = floor,
            seed = floor * GameConfig.SEED_FLOOR_FACTOR,
            shiftIndex = 0,
            corridors = corridors,
            cards = cards,
            guards = listOf(Guard(patrol, 0, 1, patrol[0])),
            entry = entry,
            throne = throne,
            scheduled = emptyList()
        )
    }

    private companion object {
        val FALLBACK_CARD_SLOTS = listOf(
            PalaceGrid.at(0, 4),
            PalaceGrid.at(4, 4),
            PalaceGrid.at(1, 2),
            PalaceGrid.at(3, 2),
            PalaceGrid.at(0, 1),
            PalaceGrid.at(4, 1),
            PalaceGrid.at(2, 3)
        )
    }
}
