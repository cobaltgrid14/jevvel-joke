package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import com.sednuzo8.qedcun.domain.model.PalaceMap

class VerifyPalaceUseCase {

    fun reachable(corridors: Map<Int, CorridorState>, from: Int): Set<Int> {
        val seen = HashSet<Int>()
        val queue = ArrayDeque<Int>()
        seen.add(from)
        queue.add(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in PalaceGrid.neighbours(current)) {
                if (seen.contains(next)) continue
                val state = corridors[PalaceGrid.edgeId(current, next)]
                if (!PalaceGrid.passable(state, current, next)) continue
                seen.add(next)
                queue.add(next)
            }
        }
        return seen
    }

    operator fun invoke(map: PalaceMap, from: Int, cardsNeeded: Int): Boolean {
        val seen = reachable(map.corridors, from)
        if (!seen.contains(map.throne)) return false
        val available = map.cards.keys.count { seen.contains(it) }
        return available >= cardsNeeded
    }
}
