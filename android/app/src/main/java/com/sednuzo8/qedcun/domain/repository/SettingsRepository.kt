package com.sednuzo8.qedcun.domain.repository

import com.sednuzo8.qedcun.domain.model.GameSettings

interface SettingsRepository {

    fun settings(): GameSettings

    fun updateRumour(enabled: Boolean)

    fun updateGuardPaths(enabled: Boolean)

    fun updateEntryFloor(floor: Int)
}
