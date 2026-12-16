package com.sednuzo8.qedcun.core.navigation

import com.sednuzo8.qedcun.domain.model.EndReason

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Game : Screen

    data object Rules : Screen

    data object Settings : Screen

    data object Stats : Screen

    data class GameOver(
        val reason: EndReason,
        val floor: Int,
        val score: Int,
        val cards: Int,
        val seed: Int,
        val newBest: Boolean
    ) : Screen
}
