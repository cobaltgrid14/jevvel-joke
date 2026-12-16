package com.sednuzo8.qedcun.domain.model

enum class EndReason {
    OUT_OF_TORCHES,
    GUARDS_CLOSED_IN,
    ABANDONED
}

data class RunResult(
    val reason: EndReason,
    val floor: Int,
    val score: Int,
    val cards: Int,
    val seed: Int,
    val newBest: Boolean
)

data class Progress(
    val bestFloor: Int,
    val bestScore: Int,
    val totalCards: Int,
    val runs: Int,
    val lastFloors: List<Int>
)

data class GameSettings(
    val rumourEnabled: Boolean,
    val guardPathsEnabled: Boolean,
    val entryFloor: Int
)

data class StepOutcome(
    val jester: Int,
    val guards: List<Guard>,
    val caught: Boolean,
    val claimed: Suit?
)
