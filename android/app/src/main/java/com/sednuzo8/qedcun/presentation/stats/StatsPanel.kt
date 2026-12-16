package com.sednuzo8.qedcun.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.BrassEdge
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceAlt
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.ui.BrassPanel
import com.sednuzo8.qedcun.core.ui.EmptyStateLine
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.SectionLabel
import com.sednuzo8.qedcun.core.ui.StatCard

@Composable
fun StatsPanel(
    onMenu: () -> Unit
) {
    val statsViewModel: StatsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by statsViewModel.state.collectAsStateWithLifecycle()

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.88f),
                PalaceSurfaceWarm.copy(alpha = 0.92f),
                PalaceBlack.copy(alpha = 0.94f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SecondaryGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel(text = stringResource(R.string.stats_subtitle))
            Spacer(modifier = Modifier.height(16.dp))

            if (state.hasRuns) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best_floor),
                        value = state.bestFloor,
                        accent = PrimaryGold,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatCard(
                        label = stringResource(R.string.stat_best_score),
                        value = state.bestScore,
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
                        .height(88.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_cards_sealed),
                        value = state.cardsSealed,
                        accent = AccentJade,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatCard(
                        label = stringResource(R.string.stat_runs),
                        value = state.runs,
                        accent = PrimaryGold,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                SectionLabel(text = stringResource(R.string.stats_history))
                Spacer(modifier = Modifier.height(10.dp))
                BrassPanel {
                    HistoryChart(
                        history = state.history,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                }
            } else {
                BrassPanel {
                    EmptyStateLine(text = stringResource(R.string.stats_empty))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                icon = R.drawable.icon_home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HistoryChart(
    history: List<Int>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val slots = 5
        val peak = maxOf(1, history.maxOrNull() ?: 1)
        val slotWidth = size.width / slots
        val barWidth = slotWidth * 0.52f
        for (position in 0 until slots) {
            val value = history.getOrNull(position) ?: 0
            val ratio = value.toFloat() / peak.toFloat()
            val barHeight = maxOf(4f, size.height * ratio)
            val left = position * slotWidth + (slotWidth - barWidth) / 2f
            drawRect(
                color = PalaceSurfaceAlt,
                topLeft = Offset(left, 0f),
                size = Size(barWidth, size.height)
            )
            drawRect(
                color = if (value > 0) PrimaryGold else BrassEdge,
                topLeft = Offset(left, size.height - barHeight),
                size = Size(barWidth, barHeight)
            )
        }
    }
}
