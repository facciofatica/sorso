package io.github.facciofatica.sorso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.facciofatica.sorso.ui.home.HomeRoute
import io.github.facciofatica.sorso.ui.home.HomeViewModel
import io.github.facciofatica.sorso.ui.home.rememberReduceMotion
import io.github.facciofatica.sorso.ui.streak.StreakScreen
import io.github.facciofatica.sorso.ui.theme.SorsoTheme

enum class Screen { Home, Streak, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SorsoTheme {
                val home: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val reduceMotion = rememberReduceMotion()
                var screen by rememberSaveable { mutableStateOf(Screen.Home) }
                BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else if (targetState != Screen.Home) {
                            slideInVertically(tween(350)) { it } togetherWith slideOutVertically(tween(350)) { -it / 4 }
                        } else {
                            slideInVertically(tween(350)) { -it / 4 } togetherWith slideOutVertically(tween(350)) { it }
                        }
                    },
                    label = "screens",
                ) { current ->
                    when (current) {
                        Screen.Home -> HomeRoute(
                            viewModel = home,
                            onOpenStreak = { screen = Screen.Streak },
                            onOpenSettings = { screen = Screen.Settings },
                        )
                        Screen.Streak -> {
                            val stats by home.streak.collectAsStateWithLifecycle()
                            StreakScreen(stats, reduceMotion) { screen = Screen.Home }
                        }
                        Screen.Settings -> {
                            // Settings come in the next step.
                            BackHandler { screen = Screen.Home }
                            screen = Screen.Home
                        }
                    }
                }
            }
        }
    }
}
