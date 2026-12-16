package com.sednuzo8.qedcun.presentation.menu

data class MenuUiState(
    val bestFloor: Int = 0,
    val bestScore: String = "",
    val cardsSealed: Int = 0,
    val hasRecord: Boolean = false
)
