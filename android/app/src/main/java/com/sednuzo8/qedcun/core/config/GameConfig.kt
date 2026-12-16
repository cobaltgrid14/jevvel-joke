package com.sednuzo8.qedcun.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val COLS = 5
    const val ROWS = 6
    const val CHAMBERS = COLS * ROWS
    const val HORIZONTAL_EDGES = (COLS - 1) * ROWS
    const val VERTICAL_EDGES = COLS * (ROWS - 1)
    const val EDGES = HORIZONTAL_EDGES + VERTICAL_EDGES

    const val ENTRY_COL = 2
    const val ENTRY_ROW = 5
    const val THRONE_COL = 2
    const val THRONE_ROW = 0

    const val TORCHES_START = 5
    const val TORCH_PER_RUN = 1
    const val TORCH_PER_CATCH = 2
    const val TORCH_PER_FLOOR = 2
    const val TORCH_CAP = 9
    const val TORCH_WARNING = 1

    const val BELLS_START = 1
    const val BELL_CAP = 3
    const val BELL_LURE_STEPS = 3

    const val STEP_MS = 220L
    const val BANNER_MS = 900L
    const val FLASH_MS = 520L
    const val REFUSAL_MS = 620L
    const val CLEAR_MS = 900L

    const val IDLE_ENGAGED_MS = 15000L
    const val IDLE_MOUNT_FLOOR_MS = 90000L

    const val GENERATION_ATTEMPTS = 20
    const val REPAIR_ATTEMPTS = 40

    const val SUIT_STREAK_CAP = 3
    const val CARD_POINTS = 100
    const val FLOOR_POINTS = 500
    const val TORCH_BONUS = 50
    const val HISTORY_SIZE = 5

    const val SEED_FLOOR_FACTOR = 7919
    const val SEED_ATTEMPT_FACTOR = 104729

    fun cardsRequired(floor: Int): Int = minOf(2 + (floor - 1), 5)

    fun cardsOnMap(floor: Int): Int = minOf(cardsRequired(floor) + 2, 7)

    fun guards(floor: Int): Int = minOf(1 + floor, 5)

    fun shiftStrength(floor: Int): Int = minOf(1 + floor, 6)

    fun sealedCorridors(floor: Int): Int = minOf(8 + 2 * floor, 18)

    fun oneWayCorridors(floor: Int): Int = minOf(6 + 2 * floor, 16)

    fun planLimit(floor: Int): Int = when {
        floor <= 2 -> 6
        floor <= 4 -> 7
        else -> 8
    }
}
