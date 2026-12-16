package com.sednuzo8.qedcun.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurface
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.core.ui.EmptyStateLine
import com.sednuzo8.qedcun.core.ui.PrimaryButton
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.SectionLabel
import com.sednuzo8.qedcun.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    var sheetVisible by remember { mutableStateOf(false) }

    LaunchedEffect(state.bestFloor) {
        sheetVisible = true
    }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.25f),
                PalaceBlack.copy(alpha = 0.06f),
                PalaceSurface.copy(alpha = 0.94f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            MenuHero(modifier = Modifier.weight(1f))
            AnimatedVisibility(
                visible = sheetVisible,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f)
                ) { full -> full / 3 } + fadeIn(tween(durationMillis = 260))
            ) {
                MenuSheet(
                    state = state,
                    onPlay = onPlay,
                    onRules = onRules,
                    onSettings = onSettings,
                    onStats = onStats
                )
            }
        }
    }
}

@Composable
private fun MenuHero(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.cd_emblem),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(20.dp)
                .size(92.dp)
                .align(Alignment.TopStart)
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .align(Alignment.BottomCenter)
        ) {
            drawLine(
                color = Brass,
                start = Offset(0f, 3f),
                end = Offset(size.width, 3f),
                strokeWidth = 3f
            )
            drawLine(
                color = PrimaryGold,
                start = Offset(0f, 9f),
                end = Offset(size.width, 9f),
                strokeWidth = 2f
            )
            val gap = size.width / 8f
            for (rivet in 1..7) {
                drawCircle(
                    color = SecondaryGold,
                    radius = 3f,
                    center = Offset(gap * rivet, 6f)
                )
            }
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = PalaceSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, Brass),
        shadowElevation = 22.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SecondaryGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (state.hasRecord) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best_floor),
                        value = state.bestFloor.toString(),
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
                    StatCard(
                        label = stringResource(R.string.stat_cards_sealed),
                        value = state.cardsSealed.toString(),
                        accent = AccentJade,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                EmptyStateLine(text = stringResource(R.string.menu_no_record))
            }
            Spacer(modifier = Modifier.height(18.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = onPlay,
                icon = R.drawable.ic_play,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            SectionLabel(text = stringResource(R.string.menu_section_throne))
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.cta_rules),
                    onClick = onRules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_stats),
                    onClick = onStats,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
