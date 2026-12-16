package com.sednuzo8.qedcun.presentation.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.config.GameConfig
import com.sednuzo8.qedcun.data.sample.SampleData
import com.sednuzo8.qedcun.domain.model.EndReason
import com.sednuzo8.qedcun.domain.model.Guard
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import com.sednuzo8.qedcun.domain.model.PalaceMap
import com.sednuzo8.qedcun.domain.model.RunResult
import com.sednuzo8.qedcun.domain.model.Suit
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.repository.SettingsRepository
import com.sednuzo8.qedcun.domain.usecase.GeneratePalaceUseCase
import com.sednuzo8.qedcun.domain.usecase.PlanRouteUseCase
import com.sednuzo8.qedcun.domain.usecase.ResolveStepUseCase
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import com.sednuzo8.qedcun.domain.usecase.ShiftPalaceUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generate: GeneratePalaceUseCase,
    private val shift: ShiftPalaceUseCase,
    private val route: PlanRouteUseCase,
    private val resolve: ResolveStepUseCase,
    private val score: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _results = Channel<RunResult>(Channel.BUFFERED)
    val results: Flow<RunResult> = _results.receiveAsFlow()

    private var palace: PalaceMap? = null
    private var guards: List<Guard> = emptyList()
    private var jester = 0
    private var plan: List<Int> = emptyList()
    private var legSizes: List<Int> = emptyList()
    private var torches = GameConfig.TORCHES_START
    private var bells = GameConfig.BELLS_START
    private var points = 0
    private var cardsClaimed = 0
    private var cardsTotal = 0
    private var streakSuit: Suit? = null
    private var streakCount = 0
    private var bell: Int? = null
    private var floor = 1
    private var rumour = true
    private var showPatrols = true
    private var facingLeft = false
    private var ended = false
    private var halted = false
    private var mountedAt = 0L

    private var runJob: Job? = null
    private var backstopJob: Job? = null
    private var refusalJob: Job? = null

    init {
        beginRun()
    }

    fun resume() {
        halted = false
        if (ended) {
            beginRun()
            return
        }
        armBackstop()
    }

    fun pause() {
        halted = true
        backstopJob?.cancel()
        backstopJob = null
    }

    fun abandonRun() {
        if (ended) return
        ended = true
        pause()
        runJob?.cancel()
        runJob = null
        progressRepository.record(
            RunResult(
                reason = EndReason.ABANDONED,
                floor = floor,
                score = points,
                cards = cardsTotal,
                seed = palace?.seed ?: 0,
                newBest = false
            )
        )
    }

    fun onChamberPress(chamber: Int) {
        if (ended) return
        val current = palace ?: return
        val phase = _state.value.phase
        if (phase == GamePhase.CHOOSING_BELL) {
            if (bells <= 0) return
            bells--
            bell = chamber
            engage()
            publish(
                status = R.string.status_bell_set,
                tone = StatusTone.NEUTRAL,
                phase = GamePhase.PLANNING
            )
            return
        }
        if (phase != GamePhase.PLANNING) return
        engage()
        if (plan.isNotEmpty() && plan.last() == chamber) {
            val lastLeg = legSizes.last()
            plan = plan.dropLast(lastLeg)
            legSizes = legSizes.dropLast(1)
            publish(
                status = if (plan.isEmpty()) R.string.status_plan else R.string.status_ready,
                tone = StatusTone.NEUTRAL
            )
            return
        }
        val from = plan.lastOrNull() ?: jester
        val leg = route(current.corridors, from, chamber)
        if (leg == null || plan.size + leg.size > GameConfig.planLimit(floor)) {
            refuse(chamber)
            return
        }
        plan = plan + leg
        legSizes = legSizes + leg.size
        publish(status = R.string.status_ready, tone = StatusTone.NEUTRAL)
    }

    fun onClear() {
        if (ended || _state.value.phase != GamePhase.PLANNING) return
        engage()
        plan = emptyList()
        legSizes = emptyList()
        publish(status = R.string.status_plan, tone = StatusTone.NEUTRAL)
    }

    fun onBell() {
        if (ended || bells <= 0) return
        if (_state.value.phase != GamePhase.PLANNING) return
        engage()
        publish(
            status = R.string.status_bell_pick,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.CHOOSING_BELL
        )
    }

    fun onGo() {
        if (ended) return
        if (!_state.value.interactive) return
        engage()
        if (plan.isEmpty()) {
            publish(
                status = R.string.status_plan,
                tone = StatusTone.DANGER,
                phase = GamePhase.PLANNING
            )
            return
        }
        runJob?.cancel()
        runJob = viewModelScope.launch { execute() }
    }

    private fun beginRun() {
        runJob?.cancel()
        refusalJob?.cancel()
        backstopJob?.cancel()
        val settings = settingsRepository.settings()
        rumour = settings.rumourEnabled
        showPatrols = settings.guardPathsEnabled
        floor = maxOf(1, settings.entryFloor)
        torches = GameConfig.TORCHES_START
        bells = GameConfig.BELLS_START
        points = 0
        cardsTotal = 0
        ended = false
        halted = false
        mountedAt = SystemClock.elapsedRealtime()
        enterFloor(floor)
        armBackstop()
    }

    private fun enterFloor(target: Int) {
        val generated = generate(target)
        palace = generated
        guards = generated.guards
        jester = generated.entry
        plan = emptyList()
        legSizes = emptyList()
        cardsClaimed = 0
        streakSuit = null
        streakCount = 0
        bell = null
        facingLeft = false
        publish(
            status = R.string.status_plan,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.PLANNING,
            refused = null,
            flash = false,
            banner = false
        )
    }

    private suspend fun execute() {
        backstopJob?.cancel()
        torches -= GameConfig.TORCH_PER_RUN
        publish(
            status = R.string.status_moves,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.RUNNING,
            refused = null
        )
        var lure = if (bell == null) 0 else GameConfig.BELL_LURE_STEPS
        val steps = plan
        for (next in steps) {
            delay(GameConfig.STEP_MS)
            val current = palace ?: return
            val outcome = resolve(current, jester, next, guards, bell, lure)
            if (lure > 0) lure--
            guards = outcome.guards
            facingLeft = PalaceGrid.col(next) < PalaceGrid.col(jester)
            jester = next
            if (outcome.caught) {
                handleCatch()
                return
            }
            val claimed = outcome.claimed
            if (claimed == null) {
                publish(phase = GamePhase.RUNNING)
            } else {
                palace = current.copy(cards = current.cards - next)
                cardsClaimed++
                cardsTotal++
                streakCount = score.nextStreak(streakCount, streakSuit == claimed)
                streakSuit = claimed
                points += score.cardPoints(streakCount)
                publish(
                    status = R.string.status_claim,
                    tone = StatusTone.CLAIM,
                    phase = GamePhase.RUNNING
                )
            }
            val board = palace ?: return
            if (jester == board.throne && cardsClaimed >= GameConfig.cardsRequired(floor)) {
                clearFloor()
                return
            }
        }
        plan = emptyList()
        legSizes = emptyList()
        bell = null
        shiftPalace()
    }

    private suspend fun handleCatch() {
        val current = palace ?: return
        torches = maxOf(0, torches - GameConfig.TORCH_PER_CATCH)
        plan = emptyList()
        legSizes = emptyList()
        bell = null
        publish(
            status = R.string.status_caught,
            tone = StatusTone.DANGER,
            phase = GamePhase.CAUGHT,
            flash = true
        )
        delay(GameConfig.FLASH_MS)
        jester = current.entry
        facingLeft = false
        if (torches <= 0) {
            publish(
                status = R.string.status_caught,
                tone = StatusTone.DANGER,
                phase = GamePhase.CAUGHT,
                flash = false
            )
            finish(EndReason.OUT_OF_TORCHES)
            return
        }
        publish(
            status = R.string.status_plan,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.PLANNING,
            flash = false
        )
        armBackstop()
    }

    private suspend fun shiftPalace() {
        publish(
            status = R.string.status_shift,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.SHIFTING,
            banner = true
        )
        delay(GameConfig.BANNER_MS)
        val current = palace ?: return
        val needed = maxOf(0, GameConfig.cardsRequired(floor) - cardsClaimed)
        palace = shift(current, jester, needed)
        if (torches <= 0) {
            publish(phase = GamePhase.SHIFTING, banner = false)
            finish(EndReason.OUT_OF_TORCHES)
            return
        }
        publish(
            status = R.string.status_plan,
            tone = StatusTone.NEUTRAL,
            phase = GamePhase.PLANNING,
            banner = false
        )
        armBackstop()
    }

    private suspend fun clearFloor() {
        points += score.floorPoints(floor, torches)
        publish(
            status = R.string.status_throne,
            tone = StatusTone.CLAIM,
            phase = GamePhase.CLEARED
        )
        delay(GameConfig.CLEAR_MS)
        floor++
        torches = minOf(torches + GameConfig.TORCH_PER_FLOOR, GameConfig.TORCH_CAP)
        bells = minOf(bells + 1, GameConfig.BELL_CAP)
        enterFloor(floor)
        if (torches <= 0) {
            finish(EndReason.OUT_OF_TORCHES)
            return
        }
        armBackstop()
    }

    private fun refuse(chamber: Int) {
        refusalJob?.cancel()
        publish(
            status = R.string.status_no_corridor,
            tone = StatusTone.DANGER,
            refused = chamber
        )
        refusalJob = viewModelScope.launch {
            delay(GameConfig.REFUSAL_MS)
            if (_state.value.phase == GamePhase.PLANNING) {
                publish(
                    status = if (plan.isEmpty()) R.string.status_plan else R.string.status_ready,
                    tone = StatusTone.NEUTRAL,
                    refused = null
                )
            }
        }
    }

    private fun finish(reason: EndReason) {
        if (ended) return
        ended = true
        backstopJob?.cancel()
        backstopJob = null
        val best = progressRepository.progress().bestScore
        val result = RunResult(
            reason = reason,
            floor = floor,
            score = points,
            cards = cardsTotal,
            seed = palace?.seed ?: 0,
            newBest = points > best
        )
        progressRepository.record(result)
        publish(phase = GamePhase.ENDED)
        _results.trySend(result)
    }

    private fun engage() {
        armBackstop()
    }

    private fun armBackstop() {
        if (ended || halted) return
        backstopJob?.cancel()
        val elapsed = SystemClock.elapsedRealtime() - mountedAt
        val wait = maxOf(
            GameConfig.IDLE_ENGAGED_MS,
            GameConfig.IDLE_MOUNT_FLOOR_MS - elapsed
        )
        backstopJob = viewModelScope.launch {
            delay(wait)
            if (!ended) finish(EndReason.GUARDS_CLOSED_IN)
        }
    }

    private fun publish(
        status: Int = _state.value.statusRes,
        tone: StatusTone = _state.value.tone,
        phase: GamePhase = _state.value.phase,
        refused: Int? = _state.value.refused,
        flash: Boolean = _state.value.flash,
        banner: Boolean = _state.value.banner
    ) {
        val current = palace ?: return
        val required = GameConfig.cardsRequired(floor)
        val guardSpots = guards.map { guard -> guard.chamber }
        val patrolPaths = if (showPatrols) guards.map { guard -> guard.path } else emptyList()
        _state.update { previous ->
            previous.copy(
                floor = floor,
                chamberNameRes = SampleData.chamberNameFor(floor),
                torches = torches,
                bells = bells,
                score = score.format(points),
                cardsClaimed = cardsClaimed,
                cardsRequired = required,
                cardsLabel = cardsClaimed.toString() + FRACTION + required.toString(),
                phase = phase,
                statusRes = status,
                tone = tone,
                corridors = current.corridors,
                pips = if (rumour) current.scheduled else emptyList(),
                cards = current.cards,
                guardChambers = guardSpots,
                patrols = patrolPaths,
                jester = jester,
                facingLeft = facingLeft,
                throne = current.throne,
                entry = current.entry,
                plan = plan,
                bell = bell,
                streakSuit = streakSuit,
                streakCount = streakCount,
                refused = refused,
                flash = flash,
                banner = banner,
                planLimit = GameConfig.planLimit(floor),
                torchWarning = torches <= GameConfig.TORCH_WARNING,
                ready = true
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        runJob?.cancel()
        refusalJob?.cancel()
        backstopJob?.cancel()
    }

    private companion object {
        const val FRACTION = "/"
    }
}
