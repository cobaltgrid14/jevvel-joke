package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.PalaceGrid

class PlanRouteUseCase {

    operator fun invoke(
        corridors: Map<Int, CorridorState>,
        from: Int,
        to: Int
    ): List<Int>? {
        if (from == to) return null
        val previous = HashMap<Int, Int>()
        val seen = HashSet<Int>()
        val queue = ArrayDeque<Int>()
        seen.add(from)
        queue.add(from)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == to) break
            for (next in PalaceGrid.neighbours(current)) {
                if (seen.contains(next)) continue
                val state = corridors[PalaceGrid.edgeId(current, next)]
                if (!PalaceGrid.passable(state, current, next)) continue
                seen.add(next)
                previous[next] = current
                queue.add(next)
            }
        }
        if (!seen.contains(to)) return null
        val leg = ArrayList<Int>()
        var node = to
        while (node != from) {
            leg.add(node)
            node = previous[node] ?: return null
        }
        leg.reverse()
        return leg
    }
}
