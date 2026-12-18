package io.github.facciofatica.sorso.ui.home

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import io.github.facciofatica.sorso.ui.theme.SorsoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Renders the main screen to PNG files in build/screenshots, to check the look without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "it-w390dp-h1340dp-xxhdpi")
class HomeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun shoot(name: String, dark: Boolean, total: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = dark) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), total, 2000, loaded = true),
                    onAdd = { _, _ -> },
                    onUndo = {},
                    streakDays = 12,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shootSheet(name: String, dark: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { SorsoTheme(dark = dark) { content() } }
        compose.mainClock.advanceTimeBy(1500)
        val bitmap = compose.onNode(androidx.compose.ui.test.isDialog()).captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val sampleSips = listOf(
        io.github.facciofatica.sorso.data.Sip(4, 1_766_068_800_000, 0, 250),
        io.github.facciofatica.sorso.data.Sip(3, 1_766_059_500_000, 0, 250),
        io.github.facciofatica.sorso.data.Sip(2, 1_766_050_500_000, 0, 500),
        io.github.facciofatica.sorso.data.Sip(1, 1_766_041_800_000, 0, 150),
    )

    @Test fun otherAmountLight() = shootSheet("other_light", dark = false) {
        OtherAmountSheet(io.github.facciofatica.sorso.ui.theme.CartaCobalto, 330, {}, {})
    }

    @Test fun otherAmountDark() = shootSheet("other_dark", dark = true) {
        OtherAmountSheet(io.github.facciofatica.sorso.ui.theme.NotteTurchese, 330, {}, {})
    }

    @Test fun sipsLight() = shootSheet("sips_light", dark = false) {
        TodaySipsSheet(io.github.facciofatica.sorso.ui.theme.CartaCobalto, sampleSips, "1.150", onDismiss = {}, onDelete = {})
    }

    private fun shootPage(name: String, dark: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { SorsoTheme(dark = dark) { content() } }
        compose.mainClock.advanceTimeBy(2000)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** December like the design: 1–3, 5 and 7–18 reached, today the 18th. */
    private fun sampleStreak(): io.github.facciofatica.sorso.data.StreakStats {
        val first = LocalDate.of(2026, 11, 1).toEpochDay()
        val today = LocalDate.of(2026, 12, 18).toEpochDay()
        val totals = (first..today).mapNotNull { d ->
            val date = LocalDate.ofEpochDay(d)
            val ml = when {
                date.monthValue == 11 && date.dayOfMonth in 5..25 -> 2100
                date.monthValue == 11 -> 1200
                date.dayOfMonth == 4 -> 1400
                date.dayOfMonth == 6 -> 800
                else -> 2050
            }
            io.github.facciofatica.sorso.data.DayTotal(d, ml)
        }
        return io.github.facciofatica.sorso.data.computeStreak(totals, emptyList(), today)
    }

    @Test fun streakLight() = shootPage("streak_light", dark = false) {
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true) {}
    }

    @Test fun streakDark() = shootPage("streak_dark", dark = true) {
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true) {}
    }

    @Test fun streakFirstDay() = shootPage("streak_first", dark = false) {
        val today = LocalDate.of(2026, 12, 18).toEpochDay()
        io.github.facciofatica.sorso.ui.streak.StreakScreen(
            io.github.facciofatica.sorso.data.computeStreak(listOf(io.github.facciofatica.sorso.data.DayTotal(today, 750)), emptyList(), today),
            reduceMotion = true,
        ) {}
    }

    private val sampleSettings = io.github.facciofatica.sorso.data.Settings(onboarded = true, remindersOn = true)

    @Test fun settingsLight() = shootPage("settings_light", dark = false) {
        io.github.facciofatica.sorso.ui.settings.SettingsScreen(sampleSettings, 2000, {}, {}, {}, { _, _ -> }, { _, _ -> })
    }

    @Test fun settingsDark() = shootPage("settings_dark", dark = true) {
        io.github.facciofatica.sorso.ui.settings.SettingsScreen(sampleSettings, 2000, {}, {}, {}, { _, _ -> }, { _, _ -> })
    }

    @Test fun onboardingLight() = shootPage("onboarding_light", dark = false) {
        io.github.facciofatica.sorso.ui.onboarding.OnboardingScreen {}
    }

    @Test fun onboardingDark() = shootPage("onboarding_dark", dark = true) {
        io.github.facciofatica.sorso.ui.onboarding.OnboardingScreen {}
    }

    @Test fun lightEmpty() = shoot("home_light_empty", dark = false, total = 0)

    @Test fun light() = shoot("home_light", dark = false, total = 1250)

    @Test fun dark() = shoot("home_dark", dark = true, total = 1250)

    @Test fun lightReached() = shoot("home_light_reached", dark = false, total = 2150)

    @Test fun darkEmpty() = shoot("home_dark_empty", dark = true, total = 0)
}
