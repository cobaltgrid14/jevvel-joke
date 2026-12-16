package com.sednuzo8.qedcun.data.repository

import com.sednuzo8.qedcun.data.local.PalacePreferences
import com.sednuzo8.qedcun.domain.model.GameSettings
import com.sednuzo8.qedcun.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferences: PalacePreferences
) : SettingsRepository {

    override fun settings(): GameSettings = GameSettings(
        rumourEnabled = preferences.readBoolean(PalacePreferences.KEY_RUMOUR, true),
        guardPathsEnabled = preferences.readBoolean(PalacePreferences.KEY_GUARD_PATHS, true),
        entryFloor = maxOf(1, preferences.readInt(PalacePreferences.KEY_ENTRY_FLOOR, 1))
    )

    override fun updateRumour(enabled: Boolean) {
        preferences.writeBoolean(PalacePreferences.KEY_RUMOUR, enabled)
    }

    override fun updateGuardPaths(enabled: Boolean) {
        preferences.writeBoolean(PalacePreferences.KEY_GUARD_PATHS, enabled)
    }

    override fun updateEntryFloor(floor: Int) {
        preferences.writeInt(PalacePreferences.KEY_ENTRY_FLOOR, maxOf(1, floor))
    }
}
