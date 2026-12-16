package com.sednuzo8.qedcun.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sednuzo8.qedcun.domain.repository.ProgressRepository
import com.sednuzo8.qedcun.domain.repository.SettingsRepository
import com.sednuzo8.qedcun.domain.usecase.GeneratePalaceUseCase
import com.sednuzo8.qedcun.domain.usecase.PlanRouteUseCase
import com.sednuzo8.qedcun.domain.usecase.ResolveStepUseCase
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import com.sednuzo8.qedcun.domain.usecase.ShiftPalaceUseCase
import com.sednuzo8.qedcun.presentation.app.AppViewModel
import com.sednuzo8.qedcun.presentation.game.GameViewModel
import com.sednuzo8.qedcun.presentation.gameover.GameOverViewModel
import com.sednuzo8.qedcun.presentation.menu.MenuViewModel
import com.sednuzo8.qedcun.presentation.settings.SettingsViewModel
import com.sednuzo8.qedcun.presentation.splash.SplashViewModel
import com.sednuzo8.qedcun.presentation.stats.StatsViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val generate: GeneratePalaceUseCase,
    private val shift: ShiftPalaceUseCase,
    private val route: PlanRouteUseCase,
    private val resolve: ResolveStepUseCase,
    private val score: ScoreRunUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progress, score)

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(progress, settings, generate, shift, route, resolve, score)

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progress, score)

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progress, settings)

            modelClass.isAssignableFrom(StatsViewModel::class.java) ->
                StatsViewModel(progress, score)

            else -> throw IllegalArgumentException(modelClass.name)
        }

        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
