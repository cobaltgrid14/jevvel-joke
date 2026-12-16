package com.sednuzo8.qedcun.presentation.app

import androidx.lifecycle.ViewModel
import com.sednuzo8.qedcun.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) backStack.addLast(current)
        _screen.value = target
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun startRun() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.Game
    }

    fun finishRun(target: Screen.GameOver) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = target
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
