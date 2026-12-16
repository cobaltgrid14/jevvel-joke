package com.sednuzo8.qedcun.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.navigation.Screen
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.presentation.game.GameScreen
import com.sednuzo8.qedcun.presentation.gameover.GameOverScreen
import com.sednuzo8.qedcun.presentation.menu.MenuScreen
import com.sednuzo8.qedcun.presentation.rules.RulesPanel
import com.sednuzo8.qedcun.presentation.settings.SettingsPanel
import com.sednuzo8.qedcun.presentation.splash.SplashScreen
import com.sednuzo8.qedcun.presentation.stats.StatsPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            val activity = context as? Activity
            activity?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PalaceBlack)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (
                    fadeIn(tween(durationMillis = 320)) +
                        slideInVertically(tween(durationMillis = 320)) { full -> full / 12 }
                    ) togetherWith fadeOut(tween(durationMillis = 260))
            },
            label = "screenHost"
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.startRun() },
                    onRules = { appViewModel.navigate(Screen.Rules) },
                    onSettings = { appViewModel.navigate(Screen.Settings) },
                    onStats = { appViewModel.navigate(Screen.Stats) }
                )

                is Screen.Game -> GameScreen(
                    onFinished = { result ->
                        appViewModel.finishRun(
                            Screen.GameOver(
                                reason = result.reason,
                                floor = result.floor,
                                score = result.score,
                                cards = result.cards,
                                seed = result.seed,
                                newBest = result.newBest
                            )
                        )
                    },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    outcome = target,
                    onPlayAgain = { appViewModel.startRun() },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Rules -> RulesPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Stats -> StatsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
