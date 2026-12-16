package com.sednuzo8.qedcun.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.sednuzo8.qedcun.data.local.PalacePreferences
import com.sednuzo8.qedcun.data.repository.ProgressRepositoryImpl
import com.sednuzo8.qedcun.data.repository.SettingsRepositoryImpl
import com.sednuzo8.qedcun.domain.usecase.GeneratePalaceUseCase
import com.sednuzo8.qedcun.domain.usecase.PlanRouteUseCase
import com.sednuzo8.qedcun.domain.usecase.ResolveStepUseCase
import com.sednuzo8.qedcun.domain.usecase.ScoreRunUseCase
import com.sednuzo8.qedcun.domain.usecase.ShiftPalaceUseCase
import com.sednuzo8.qedcun.domain.usecase.VerifyPalaceUseCase

object ServiceLocator {

    private var factoryRef: ViewModelProvider.Factory? = null

    fun init(context: Context) {
        if (factoryRef != null) return
        val preferences = PalacePreferences(context.applicationContext)
        val verify = VerifyPalaceUseCase()
        val shift = ShiftPalaceUseCase(verify)
        factoryRef = AppViewModelFactory(
            progress = ProgressRepositoryImpl(preferences),
            settings = SettingsRepositoryImpl(preferences),
            generate = GeneratePalaceUseCase(verify, shift),
            shift = shift,
            route = PlanRouteUseCase(),
            resolve = ResolveStepUseCase(),
            score = ScoreRunUseCase()
        )
    }

    val factory: ViewModelProvider.Factory
        get() = requireNotNull(factoryRef)
}
