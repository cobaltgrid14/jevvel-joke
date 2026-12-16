package com.sednuzo8.qedcun.presentation.game

import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.config.GameConfig
import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.Suit

enum class GamePhase {
    PLANNING,
    CHOOSING_BELL,
    RUNNING,
    SHIFTING,
    CAUGHT,
    CLEARED,
    ENDED
}

enum class StatusTone {
    NEUTRAL,
    DANGER,
    CLAIM
}

data class GameUiState(
    val floor: Int = 1,
    val chamberNameRes: Int = R.string.chamber_mirror_hall,
    val torches: Int = GameConfig.TORCHES_START,
    val bells: Int = GameConfig.BELLS_START,
    val score: String = "0",
    val cardsClaimed: Int = 0,
    val cardsRequired: Int = 2,
    val cardsLabel: String = "",
    val phase: GamePhase = GamePhase.PLANNING,
    val statusRes: Int = R.string.status_plan,
    val tone: StatusTone = StatusTone.NEUTRAL,
    val corridors: Map<Int, CorridorState> = emptyMap(),
    val pips: List<Int> = emptyList(),
    val cards: Map<Int, Suit> = emptyMap(),
    val guardChambers: List<Int> = emptyList(),
    val patrols: List<List<Int>> = emptyList(),
    val jester: Int = 0,
    val facingLeft: Boolean = false,
    val throne: Int = 0,
    val entry: Int = 0,
    val plan: List<Int> = emptyList(),
    val bell: Int? = null,
    val streakSuit: Suit? = null,
    val streakCount: Int = 0,
    val refused: Int? = null,
    val flash: Boolean = false,
    val banner: Boolean = false,
    val planLimit: Int = GameConfig.planLimit(1),
    val torchWarning: Boolean = false,
    val ready: Boolean = false
) {
    val interactive: Boolean
        get() = phase == GamePhase.PLANNING || phase == GamePhase.CHOOSING_BELL
}
