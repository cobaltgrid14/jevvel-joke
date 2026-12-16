package com.sednuzo8.qedcun.presentation.gameover

import androidx.lifecycle.ViewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.data.sample.SampleData
import com.sednuzo8.qedcun.domain.model.EndReason
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

data class GameOverUiState(
    val headlineRes: Int = R.string.end_out_of_torches,
    val quipRes: Int = R.string.quip_remember,
    val floor: String = "",
    val score: String = "",
    val cards: String = "",
    val bestFloor: String = "",
    val seed: String = "",
    val newBest: Boolean = false
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository,
    private val score: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun present(
        reason: EndReason,
        floor: Int,
        points: Int,
        cards: Int,
        seed: Int,
        newBest: Boolean
    ) {
        val progress = progressRepository.progress()
        _state.update {
            it.copy(
                headlineRes = when (reason) {
                    EndReason.OUT_OF_TORCHES -> R.string.end_out_of_torches
                    EndReason.GUARDS_CLOSED_IN -> R.string.end_guards_closed
                    EndReason.ABANDONED -> R.string.end_abandoned
                },
                quipRes = SampleData.quipFor(seed),
                floor = floor.toString(),
                score = score.format(points),
                cards = cards.toString(),
                bestFloor = progress.bestFloor.toString(),
                seed = abs(seed).toString(),
                newBest = newBest
            )
        }
    }
}
