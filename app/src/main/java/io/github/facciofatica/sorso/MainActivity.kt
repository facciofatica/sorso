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
import androidx.compose.runtime.mutableStateOf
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
enum class Screen { Settings, Home, Streak, Stats }

class MainActivity : ComponentActivity() {
    override fun onStop() {
        super.onStop()
        // A new launcher icon is applied only once the app is in the background (see HomeViewModel).
        val app = application as SorsoApp
        kotlinx.coroutines.runBlocking {
            app.settings.current().let { s -> io.github.facciofatica.sorso.supporter.AppIcons.apply(app, s.effectiveIcon, s.effectiveColors) }
        }
    }

    override fun onResume() {
        super.onResume()
        // Price, and any purchase made or refunded while the app was closed.
        (application as SorsoApp).supporter.refresh()
    }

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
            SorsoTheme(dark = dark, colors = settings?.effectiveColors ?: io.github.facciofatica.sorso.data.ColorTheme.Classic) {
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
    val supporterNow = vm.settings.collectAsStateWithLifecycle().value?.supporter == true
    // The statistics page sits right of the streak and exists only with Sostenitore.
    val pager = rememberPagerState(initialPage = Screen.Home.ordinal) { if (supporterNow) Screen.entries.size else Screen.Stats.ordinal }
    val scope = rememberCoroutineScope()
    val go: (Screen) -> Unit = { target ->
        scope.launch {
            if (reduceMotion) pager.scrollToPage(target.ordinal)
            else pager.animateScrollToPage(target.ordinal, animationSpec = tween(350))
        }
    }
    // Each time you settle back on Home the side pages start fresh, from the top with the Home pill in view.
    var visit by remember { mutableIntStateOf(0) }
    var statsVisit by remember { mutableIntStateOf(0) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect {
            if (it == Screen.Home.ordinal) visit++
            // Statistics start from the top each time you come to them from the streak.
            if (it == Screen.Home.ordinal || it == Screen.Streak.ordinal) statsVisit++
        }
    }
    BackHandler(enabled = pager.currentPage != Screen.Home.ordinal) { go(if (pager.currentPage == Screen.Stats.ordinal) Screen.Streak else Screen.Home) }
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as SorsoApp
    val activity = androidx.activity.compose.LocalActivity.current
    val appSettings by vm.settings.collectAsStateWithLifecycle()
    val isSupporter = appSettings?.supporter == true
    var showSupporter by remember { mutableStateOf(false) }
    if (showSupporter) {
        val offer by app.supporter.offer.collectAsStateWithLifecycle()
        io.github.facciofatica.sorso.ui.supporter.SupporterSheet(
            palette = LocalPalette.current,
            supporter = isSupporter,
            offer = offer,
            onBuy = { activity?.let { app.supporter.buy(it) } },
            onPreview = { app.supporter.setPreview(it) },
            onDismiss = { showSupporter = false },
        )
    }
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
                StreakScreen(
                    stats = stats,
                    reduceMotion = reduceMotion,
                    onBack = { go(Screen.Home) },
                    supporter = isSupporter,
                    onOpenSupporter = { showSupporter = true },
                    onOpenStats = { go(Screen.Stats) },
                )
            }
            Screen.Stats -> key(statsVisit) {
                val stats by vm.streak.collectAsStateWithLifecycle()
                val sips by vm.statsSips.collectAsStateWithLifecycle()
                io.github.facciofatica.sorso.ui.stats.StatsScreen(
                    stats = stats,
                    sips = sips,
                    dayEndHour = appSettings?.dayEndHour ?: io.github.facciofatica.sorso.data.DayClock.DEFAULT_DAY_END_HOUR,
                    onBack = { go(Screen.Streak) },
                )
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
                        onOpenSupporter = { showSupporter = true },
                    )
                }
            }
        }
    }
}
