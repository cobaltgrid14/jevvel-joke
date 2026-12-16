package com.sednuzo8.qedcun.presentation.settings

import androidx.lifecycle.ViewModel
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        val settings = settingsRepository.settings()
        val ceiling = maxOf(1, progressRepository.progress().bestFloor)
        val floor = settings.entryFloor.coerceIn(1, ceiling)
        if (floor != settings.entryFloor) settingsRepository.updateEntryFloor(floor)
        _state.update {
            it.copy(
                rumourEnabled = settings.rumourEnabled,
                guardPathsEnabled = settings.guardPathsEnabled,
                entryFloor = floor,
                maxEntryFloor = ceiling
            )
        }
    }

    fun toggleRumour(enabled: Boolean) {
        settingsRepository.updateRumour(enabled)
        _state.update { it.copy(rumourEnabled = enabled) }
    }

    fun toggleGuardPaths(enabled: Boolean) {
        settingsRepository.updateGuardPaths(enabled)
        _state.update { it.copy(guardPathsEnabled = enabled) }
    }

    fun lowerEntryFloor() {
        val current = _state.value
        if (!current.canLower) return
        val target = current.entryFloor - 1
        settingsRepository.updateEntryFloor(target)
        _state.update { it.copy(entryFloor = target) }
    }

    fun raiseEntryFloor() {
        val current = _state.value
        if (!current.canRaise) return
        val target = current.entryFloor + 1
        settingsRepository.updateEntryFloor(target)
        _state.update { it.copy(entryFloor = target) }
    }
}
