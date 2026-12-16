package com.sednuzo8.qedcun.presentation.settings

data class SettingsUiState(
    val rumourEnabled: Boolean = true,
    val guardPathsEnabled: Boolean = true,
    val entryFloor: Int = 1,
    val maxEntryFloor: Int = 1
) {
    val canLower: Boolean
        get() = entryFloor > 1

    val canRaise: Boolean
        get() = entryFloor < maxEntryFloor
}
