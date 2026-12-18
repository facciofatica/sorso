package io.github.facciofatica.sorso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

/** In page order, left to right. */
enum class Screen { Settings, Home, Streak }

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

/**
 * Settings, Home and Streak sit side by side: swipe between them, or use the buttons.
 * Home is in the middle; in its header the settings icon sits left of the streak pill, like the pages.
 */
@androidx.compose.runtime.Composable
private fun Screens(vm: HomeViewModel) {
    val reduceMotion = rememberReduceMotion()
    val pager = rememberPagerState(initialPage = Screen.Home.ordinal) { Screen.entries.size }
    val scope = rememberCoroutineScope()
    val go: (Screen) -> Unit = { target ->
        scope.launch {
            if (reduceMotion) pager.scrollToPage(target.ordinal)
            else pager.animateScrollToPage(target.ordinal, animationSpec = tween(350))
        }
    }
    // Each time you settle back on Home the side pages start fresh, from the top with the Home pill in view.
    var visit by remember { mutableIntStateOf(0) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { if (it == Screen.Home.ordinal) visit++ }
    }
    BackHandler(enabled = pager.currentPage != Screen.Home.ordinal) { go(Screen.Home) }
    HorizontalPager(
        state = pager,
        modifier = Modifier.fillMaxSize(),
        key = { Screen.entries[it].name },
    ) { page ->
        when (Screen.entries[page]) {
            Screen.Home -> HomeRoute(
                viewModel = vm,
                onOpenStreak = { go(Screen.Streak) },
                onOpenSettings = { go(Screen.Settings) },
            )
            Screen.Streak -> key(visit) {
                val stats by vm.streak.collectAsStateWithLifecycle()
                StreakScreen(stats, reduceMotion) { go(Screen.Home) }
            }
            Screen.Settings -> key(visit) {
                val settings by vm.settings.collectAsStateWithLifecycle()
                val home by vm.state.collectAsStateWithLifecycle()
                settings?.let {
                    SettingsScreen(
                        settings = it,
                        goalMl = home.goalMl,
                        onBack = { go(Screen.Home) },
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
