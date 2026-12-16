package com.sednuzo8.qedcun.presentation.menu

import androidx.lifecycle.ViewModel
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val score: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val progress = progressRepository.progress()
        _state.update {
            it.copy(
                bestFloor = progress.bestFloor,
                bestScore = score.format(progress.bestScore),
                cardsSealed = progress.totalCards,
                hasRecord = progress.bestFloor > 0
            )
        }
    }
}
