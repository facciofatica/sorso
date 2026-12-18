package io.github.facciofatica.sorso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.facciofatica.sorso.data.ThemeMode
import io.github.facciofatica.sorso.ui.home.HomeRoute
import io.github.facciofatica.sorso.ui.home.HomeViewModel
import io.github.facciofatica.sorso.ui.home.rememberReduceMotion
import io.github.facciofatica.sorso.ui.onboarding.OnboardingScreen
import io.github.facciofatica.sorso.ui.settings.SettingsScreen
import io.github.facciofatica.sorso.ui.streak.StreakScreen
import io.github.facciofatica.sorso.ui.theme.LocalPalette
import io.github.facciofatica.sorso.ui.theme.SorsoTheme

enum class Screen { Home, Streak, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
            val settings by vm.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings?.theme) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                else -> systemDark
            }
            // Status and navigation bar icons follow the app theme, not only the system one.
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            SorsoTheme(dark = dark) {
                val current = settings
                Box(Modifier.fillMaxSize().background(LocalPalette.current.background)) {
                    when {
                        current == null -> Unit // Reading settings: a blank frame for a few milliseconds.
                        !current.onboarded -> OnboardingScreen(onStart = vm::finishOnboarding)
                        else -> Screens(vm)
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun Screens(vm: HomeViewModel) {
    val reduceMotion = rememberReduceMotion()
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }
    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else if (targetState != Screen.Home) {
                slideInVertically(tween(350)) { it } togetherWith (slideOutVertically(tween(350)) { -it / 4 } + fadeOut(tween(350)))
            } else {
                (slideInVertically(tween(350)) { -it / 4 } + fadeIn(tween(350))) togetherWith slideOutVertically(tween(350)) { it }
            }
        },
        label = "screens",
    ) { current ->
        when (current) {
            Screen.Home -> HomeRoute(
                viewModel = vm,
                onOpenStreak = { screen = Screen.Streak },
                onOpenSettings = { screen = Screen.Settings },
            )
            Screen.Streak -> {
                val stats by vm.streak.collectAsStateWithLifecycle()
                StreakScreen(stats, reduceMotion) { screen = Screen.Home }
            }
            Screen.Settings -> {
                val settings by vm.settings.collectAsStateWithLifecycle()
                val home by vm.state.collectAsStateWithLifecycle()
                settings?.let {
                    SettingsScreen(
                        settings = it,
                        goalMl = home.goalMl,
                        onBack = { screen = Screen.Home },
                        onUpdate = vm::updateSettings,
                        onSetGoal = vm::setGoal,
                        onExport = vm::export,
                        onImport = vm::import,
                    )
                }
            }
        }
    }
}
