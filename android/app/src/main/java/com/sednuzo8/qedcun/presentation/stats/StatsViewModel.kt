package com.sednuzo8.qedcun.presentation.stats

import androidx.lifecycle.ViewModel
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StatsUiState(
    val bestFloor: String = "",
    val bestScore: String = "",
    val cardsSealed: String = "",
    val runs: String = "",
    val history: List<Int> = emptyList(),
    val hasRuns: Boolean = false
)

class StatsViewModel(
    private val progressRepository: ProgressRepository,
    private val score: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val progress = progressRepository.progress()
        _state.update {
            it.copy(
                bestFloor = progress.bestFloor.toString(),
                bestScore = score.format(progress.bestScore),
                cardsSealed = progress.totalCards.toString(),
                runs = progress.runs.toString(),
                history = progress.lastFloors,
                hasRuns = progress.runs > 0
            )
        }
    }
}
