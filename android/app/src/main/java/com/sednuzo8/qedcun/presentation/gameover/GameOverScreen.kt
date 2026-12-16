package com.sednuzo8.qedcun.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.navigation.Screen
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SealedRed
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextMuted
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.core.ui.BrassPanel
import com.sednuzo8.qedcun.core.ui.PrimaryButton
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.StatCard

@Composable
fun GameOverScreen(
    outcome: Screen.GameOver,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(outcome) {
        gameOverViewModel.present(
            reason = outcome.reason,
            floor = outcome.floor,
            points = outcome.score,
            cards = outcome.cards,
            seed = outcome.seed,
            newBest = outcome.newBest
        )
        revealed = true
    }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.85f),
                SealedRed.copy(alpha = 0.90f),
                PalaceBlack.copy(alpha = 0.95f)
            )
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp)
        ) {
            Canvas(modifier = Modifier.size(84.dp)) {
                drawArc(
                    color = AccentCrimson,
                    startAngle = 150f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(6f, 6f),
                    size = Size(size.width - 12f, size.height - 12f),
                    style = Stroke(width = 7f)
                )
                drawLine(
                    color = SealedRed,
                    start = Offset(size.width * 0.32f, size.height * 0.18f),
                    end = Offset(size.width * 0.62f, size.height * 0.86f),
                    strokeWidth = 5f
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(state.headlineRes),
                style = MaterialTheme.typography.headlineMedium,
                color = AccentCrimson,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(state.quipRes),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = scaleIn(spring(dampingRatio = 0.6f, stiffness = 380f)) +
                    fadeIn(tween(durationMillis = 320))
            ) {
                Box {
                    BrassPanel {
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp)
                            ) {
                                StatCard(
                                    label = stringResource(R.string.stat_floor_reached),
                                    value = state.floor,
                                    accent = PrimaryGold,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                StatCard(
                                    label = stringResource(R.string.stat_score),
                                    value = state.score,
                                    accent = SecondaryGold,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp)
                            ) {
                                StatCard(
                                    label = stringResource(R.string.stat_cards_sealed),
                                    value = state.cards,
                                    accent = AccentJade,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                StatCard(
                                    label = stringResource(R.string.stat_best_floor),
                                    value = state.bestFloor,
                                    accent = PrimaryGold,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                    if (state.newBest) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = PrimaryGold,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 2.dp)
                                .rotate(12f)
                        ) {
                            Text(
                                text = stringResource(R.string.label_new_best),
                                style = MaterialTheme.typography.labelSmall,
                                color = PalaceBlack,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.label_royal_decree, state.seed),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                onClick = onPlayAgain,
                icon = R.drawable.ic_play,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                icon = R.drawable.icon_home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
