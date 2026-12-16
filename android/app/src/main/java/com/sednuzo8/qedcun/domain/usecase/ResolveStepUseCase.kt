package com.sednuzo8.qedcun.domain.usecase

import com.sednuzo8.qedcun.domain.model.Guard
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import com.sednuzo8.qedcun.domain.model.PalaceMap
import com.sednuzo8.qedcun.domain.model.StepOutcome

class ResolveStepUseCase {

    operator fun invoke(
        map: PalaceMap,
        jester: Int,
        next: Int,
        guards: List<Guard>,
        bell: Int?,
        lureLeft: Int
    ): StepOutcome {
        val moved = guards.map { moveGuard(map, it, bell, lureLeft) }
        var caught = false
        for (position in moved.indices) {
            if (moved[position].chamber == next) {
                caught = true
                break
            }
            if (moved[position].chamber == jester && guards[position].chamber == next) {
                caught = true
                break
            }
        }
        val claimed = if (caught) null else map.cards[next]
        return StepOutcome(jester = next, guards = moved, caught = caught, claimed = claimed)
    }

    private fun moveGuard(map: PalaceMap, guard: Guard, bell: Int?, lureLeft: Int): Guard {
        if (bell != null && lureLeft > 0) {
            return guard.copy(chamber = greedyStep(map, guard.chamber, bell))
        }
        val anchor = guard.path[guard.index.coerceIn(0, guard.path.lastIndex)]
        if (guard.chamber != anchor) {
            return guard.copy(chamber = greedyStep(map, guard.chamber, anchor))
        }
        var step = guard.step
        if (guard.index + step !in guard.path.indices) step = -step
        val index = (guard.index + step).coerceIn(0, guard.path.lastIndex)
        return guard.copy(index = index, step = step, chamber = guard.path[index])
    }

    private fun greedyStep(map: PalaceMap, from: Int, target: Int): Int {
        if (from == target) return from
        var best = from
        var bestDistance = PalaceGrid.manhattan(from, target)
        for (next in PalaceGrid.neighbours(from)) {
            val state = map.corridors[PalaceGrid.edgeId(from, next)]
            if (!PalaceGrid.passable(state, from, next)) continue
            val distance = PalaceGrid.manhattan(next, target)
            if (distance < bestDistance) {
                bestDistance = distance
                best = next
            }
        }
        return best
    }
}
