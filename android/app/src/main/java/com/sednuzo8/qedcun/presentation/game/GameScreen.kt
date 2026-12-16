package com.sednuzo8.qedcun.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.BrassEdge
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurface
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextMuted
import com.sednuzo8.qedcun.core.theme.TextPrimary
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.core.ui.PrimaryButton
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.StatCard
import com.sednuzo8.qedcun.domain.model.RunResult
import com.sednuzo8.qedcun.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    onFinished: (RunResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    var pauseOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        gameViewModel.results.collect { result -> onFinished(result) }
    }

    DisposableEffect(Unit) {
        gameViewModel.resume()
        onDispose { gameViewModel.pause() }
    }

    BackHandler(enabled = true) {
        gameViewModel.abandonRun()
        onMenu()
    }

    if (pauseOpen) {
        PauseDialog(
            onResume = {
                pauseOpen = false
                gameViewModel.resume()
            },
            onMenu = {
                pauseOpen = false
                gameViewModel.abandonRun()
                onMenu()
            }
        )
    }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.84f),
                PalaceSurfaceWarm.copy(alpha = 0.80f),
                PalaceBlack.copy(alpha = 0.90f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                state = state,
                onPause = {
                    pauseOpen = true
                    gameViewModel.pause()
                }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatusLine(state = state)
                    Spacer(modifier = Modifier.height(6.dp))
                    PalaceBoard(
                        state = state,
                        onChamberPress = { chamber -> gameViewModel.onChamberPress(chamber) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (state.streakSuit != null) {
                        SuitRibbon(
                            activeSuit = state.streakSuit,
                            streak = state.streakCount
                        )
                    }
                }
                ShiftBanner(
                    visible = state.banner,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 12.dp)
                )
            }
            StatStrip(state = state)
            Spacer(modifier = Modifier.height(8.dp))
            Controls(
                state = state,
                onClear = { gameViewModel.onClear() },
                onGo = { gameViewModel.onGo() },
                onBell = { gameViewModel.onBell() }
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit
) {
    Surface(
        color = PalaceSurface.copy(alpha = 0.82f),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPause() }
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_pause),
                        contentDescription = stringResource(R.string.cd_pause),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(state.chamberNameRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = stringResource(R.string.label_floor_value, state.floor),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_torch),
                        contentDescription = stringResource(R.string.cd_torches),
                        tint = if (state.torchWarning) AccentCrimson else PrimaryGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = state.torches.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (state.torchWarning) AccentCrimson else PrimaryGold
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawLine(
                    color = Brass,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height
                )
            }
        }
    }
}

@Composable
private fun StatusLine(state: GameUiState) {
    val tint = when (state.tone) {
        StatusTone.DANGER -> AccentCrimson
        StatusTone.CLAIM -> AccentJade
        StatusTone.NEUTRAL -> TextSecondary
    }
    Text(
        text = stringResource(state.statusRes),
        style = MaterialTheme.typography.labelSmall,
        color = tint,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .padding(top = 6.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun StatStrip(state: GameUiState) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PalaceSurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, BrassEdge),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(74.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            StatCard(
                label = stringResource(R.string.stat_torches),
                value = state.torches.toString(),
                accent = if (state.torchWarning) AccentCrimson else PrimaryGold,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            StatCard(
                label = stringResource(R.string.stat_cards),
                value = state.cardsLabel,
                accent = AccentJade,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            StatCard(
                label = stringResource(R.string.stat_floor),
                value = state.floor.toString(),
                accent = SecondaryGold,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun Controls(
    state: GameUiState,
    onClear: () -> Unit,
    onGo: () -> Unit,
    onBell: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .background(PalaceSurface.copy(alpha = 0.55f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.game_hint),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SecondaryButton(
                text = stringResource(R.string.cta_clear),
                onClick = onClear,
                enabled = state.interactive && state.plan.isNotEmpty(),
                height = 56.dp,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = stringResource(R.string.cta_go),
                onClick = onGo,
                enabled = state.interactive,
                height = 64.dp,
                modifier = Modifier.weight(1.6f)
            )
            val bellState = stringResource(
                if (state.bells > 0) R.string.state_bells_ready else R.string.state_bells_empty
            )
            SecondaryButton(
                text = stringResource(R.string.cta_bell),
                onClick = onBell,
                icon = R.drawable.ic_bell,
                enabled = state.interactive && state.bells > 0,
                height = 56.dp,
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = bellState }
            )
        }
    }
}
