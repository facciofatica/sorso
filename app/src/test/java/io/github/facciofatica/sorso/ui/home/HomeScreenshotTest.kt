package io.github.facciofatica.sorso.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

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
                    onAdd = { _, _, _ -> },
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

    /** A morning of water, a coffee, a tea and water again (newest first, like the database). */
    private val drinkSips = listOf(
        io.github.facciofatica.sorso.data.Sip(6, 1_766_068_800_000, 0, 250),
        io.github.facciofatica.sorso.data.Sip(5, 1_766_064_000_000, 0, 300, "tea", 270),
        io.github.facciofatica.sorso.data.Sip(4, 1_766_059_500_000, 0, 150, "coffee", 120),
        io.github.facciofatica.sorso.data.Sip(3, 1_766_055_000_000, 0, 200, "juice", 170),
        io.github.facciofatica.sorso.data.Sip(2, 1_766_050_500_000, 0, 500),
        io.github.facciofatica.sorso.data.Sip(1, 1_766_041_800_000, 0, 150, "coffee", 120),
    )

    private fun shootDrinks(name: String, dark: Boolean, colors: io.github.facciofatica.sorso.data.ColorTheme, sipsShown: List<io.github.facciofatica.sorso.data.Sip> = drinkSips) {
        val drinkSips = sipsShown
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = dark, colors = colors) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), drinkSips.sumOf { it.counted }, 2000, loaded = true),
                    onAdd = { _, _, _ -> }, onUndo = {}, streakDays = 12,
                    drinks = supporterSettings.formatDrinks, supporter = true, sips = drinkSips,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun drinksLight() = shootDrinks("drinks_home_light", false, io.github.facciofatica.sorso.data.ColorTheme.Classic)
    /** The last drink is a tea: the surface turns tea, the water below stays water. */
    @Test fun drinksTeaOnTop() = shootDrinks("drinks_home_tea_top", false, io.github.facciofatica.sorso.data.ColorTheme.Classic, drinkSips.drop(1))
    @Test fun drinksDark() = shootDrinks("drinks_home_dark", true, io.github.facciofatica.sorso.data.ColorTheme.Classic)
    @Test fun drinksLavender() = shootDrinks("drinks_home_lavender", false, io.github.facciofatica.sorso.data.ColorTheme.Lavender)

    @Test fun drinksSips() = shootSheet("drinks_sips", dark = false) {
        TodaySipsSheet(io.github.facciofatica.sorso.ui.theme.CartaCobalto, drinkSips, "1.430", onDismiss = {}, onDelete = {})
    }

    @Test fun drinksAlcohol() = shootSheet("drinks_alcohol", dark = false) {
        TodaySipsSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto,
            listOf(io.github.facciofatica.sorso.data.Sip(9, 1_766_080_000_000, 0, 400, "beer", 0), io.github.facciofatica.sorso.data.Sip(8, 1_766_076_000_000, 0, 200, "spritz", 0)) + drinkSips,
            "1.430", onDismiss = {}, onDelete = {},
        )
    }

    @Test fun drinksPickerBeer() = shootSheet("drinks_picker_beer", dark = false) {
        OtherAmountSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto, 400, {}, { _, _ -> },
            title = "Cosa hai bevuto?", showDrinks = true, initialDrink = io.github.facciofatica.sorso.data.Drink.Beer,
        )
    }

    private val ownDrinks = listOf(
        io.github.facciofatica.sorso.data.CustomDrink(1, "Kombucha", 0xFF8AB17D, 100, 330),
        io.github.facciofatica.sorso.data.CustomDrink(2, "Brodo di miso", 0xFFE9C46A, 50, 250),
    )

    @Test fun drinksCustom() {
        io.github.facciofatica.sorso.data.DrinkRegistry.update(ownDrinks)
        try {
            shootSheet("drinks_custom", dark = false) {
                OtherAmountSheet(
                    io.github.facciofatica.sorso.ui.theme.CartaCobalto, 250, {}, { _, _ -> },
                    title = "Cosa hai bevuto?", showDrinks = true,
                    initialDrink = io.github.facciofatica.sorso.data.Drink.custom(ownDrinks[1]),
                )
            }
        } finally {
            io.github.facciofatica.sorso.data.DrinkRegistry.update(emptyList())
        }
    }

    @Test fun drinksCustomForm() = shootSheet("drinks_custom_form", dark = false) {
        OtherAmountSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto, 250, {}, { _, _ -> },
            title = "Cosa hai bevuto?", showDrinks = true,
            initialEditing = ownDrinks[0].copy(id = 0, color = 0xFF457B9D),
        )
    }

    @Test fun drinksCustomFormDark() = shootSheet("drinks_custom_form_dark", dark = true) {
        OtherAmountSheet(
            io.github.facciofatica.sorso.ui.theme.NotteTurchese, 250, {}, { _, _ -> },
            title = "Cosa hai bevuto?", showDrinks = true,
            initialEditing = ownDrinks[1],
        )
    }

    @Test fun drinksCustomFormEmpty() = shootSheet("drinks_custom_form_empty", dark = false) {
        OtherAmountSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto, 250, {}, { _, _ -> },
            title = "Cosa hai bevuto?", showDrinks = true,
            initialEditing = io.github.facciofatica.sorso.data.CustomDrink(name = "", color = 0xFFE76F51, hydration = 100, sizeMl = 250),
        )
    }

    @Test fun drinksPicker() = shootSheet("drinks_picker", dark = false) {
        OtherAmountSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto, 150, {}, { _, _ -> },
            title = "Cosa hai bevuto?", showDrinks = true, initialDrink = io.github.facciofatica.sorso.data.Drink.Coffee, realHydration = true,
        )
    }

    @Test fun otherAmountLight() = shootSheet("other_light", dark = false) {
        OtherAmountSheet(io.github.facciofatica.sorso.ui.theme.CartaCobalto, 330, {}, { _, _ -> })
    }

    @Test fun otherAmountDark() = shootSheet("other_dark", dark = true) {
        OtherAmountSheet(io.github.facciofatica.sorso.ui.theme.NotteTurchese, 330, {}, { _, _ -> }, showDrinks = true, initialDrink = io.github.facciofatica.sorso.data.Drink.Tea)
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
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true, onBack = {})
    }

    @Test fun streakDark() = shootPage("streak_dark", dark = true) {
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true, onBack = {})
    }

    @Test fun streakFirstDay() = shootPage("streak_first", dark = false) {
        val today = LocalDate.of(2026, 12, 18).toEpochDay()
        io.github.facciofatica.sorso.ui.streak.StreakScreen(
            io.github.facciofatica.sorso.data.computeStreak(listOf(io.github.facciofatica.sorso.data.DayTotal(today, 750)), emptyList(), today),
            reduceMotion = true,
            onBack = {},
        )
    }

    private val sampleSettings = io.github.facciofatica.sorso.data.Settings(onboarded = true, remindersOn = true)

    @Test fun settingsLight() = shootPage("settings_light", dark = false) {
        io.github.facciofatica.sorso.ui.settings.SettingsScreen(sampleSettings, 2000, {}, {}, {}, { _, _ -> }, { _, _ -> })
    }

    @Test fun settingsDark() = shootPage("settings_dark", dark = true) {
        io.github.facciofatica.sorso.ui.settings.SettingsScreen(sampleSettings, 2000, {}, {}, {}, { _, _ -> }, { _, _ -> })
    }

    private val supporterSettings = sampleSettings.copy(
        supporter = true,
        colors = io.github.facciofatica.sorso.data.ColorTheme.Coral,
        formatDrinks = listOf(io.github.facciofatica.sorso.data.Drink.Coffee, io.github.facciofatica.sorso.data.Drink.Water, io.github.facciofatica.sorso.data.Drink.Tea),
        reminderEveryMin = 90,
    )

    @Test fun settingsSupporter() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = false, colors = io.github.facciofatica.sorso.data.ColorTheme.Coral) {
                io.github.facciofatica.sorso.ui.settings.SettingsScreen(supporterSettings, 2000, {}, {}, {}, { _, _ -> }, { _, _ -> })
            }
        }
        compose.mainClock.advanceTimeBy(2000)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "settings_supporter.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun streakStatsLight() = shootPage("streak_stats_light", dark = false) {
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true, onBack = {}, supporter = true)
    }

    @Test fun streakStatsDark() = shootPage("streak_stats_dark", dark = true) {
        io.github.facciofatica.sorso.ui.streak.StreakScreen(sampleStreak(), reduceMotion = true, onBack = {}, supporter = true)
    }

    /** About 60 days of made-up sips: water mostly in the afternoon, a coffee most mornings, tea some days. */
    private fun statsSample(days: Int): Pair<io.github.facciofatica.sorso.data.StreakStats, List<io.github.facciofatica.sorso.data.Sip>> {
        val today = LocalDate.of(2026, 12, 18)
        val zone = java.time.ZoneId.systemDefault()
        val rnd = java.util.Random(7)
        var id = 1L
        val sips = mutableListOf<io.github.facciofatica.sorso.data.Sip>()
        for (back in days - 1 downTo 0) {
            val date = today.minusDays(back.toLong())
            val day = date.toEpochDay()
            fun at(h: Int, m: Int) = date.atTime(h, m).atZone(zone).toInstant().toEpochMilli()
            val plan = mutableListOf(
                Triple(8, "coffee", 150), Triple(10, "water", 250), Triple(13, "water", 500),
                Triple(15, "water", 330), Triple(17, "water", 250), Triple(19, "water", 500),
            )
            if (date.dayOfWeek == java.time.DayOfWeek.TUESDAY) plan += Triple(21, "water", 500)
            if (rnd.nextInt(3) == 0) plan += Triple(16, "tea", 300)
            if (rnd.nextInt(4) == 0) plan.removeAt(rnd.nextInt(plan.size))
            if (back == 0) plan.retainAll { it.first <= 15 }
            plan.forEach { (h, d, ml) ->
                val counted = io.github.facciofatica.sorso.data.Drink.of(d).counted(ml, false)
                sips += io.github.facciofatica.sorso.data.Sip(id++, at(h, rnd.nextInt(50)), day, ml, d, counted)
            }
        }
        val totals = sips.groupBy { it.day }.map { (d, l) -> io.github.facciofatica.sorso.data.DayTotal(d, l.sumOf { it.counted }) }
        return io.github.facciofatica.sorso.data.computeStreak(totals, emptyList(), today.toEpochDay()) to sips
    }

    private fun shootStats(name: String, dark: Boolean, days: Int, period: io.github.facciofatica.sorso.data.StatsPeriod) {
        val (stats, sips) = statsSample(days)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = dark) {
                io.github.facciofatica.sorso.ui.stats.StatsScreen(stats, sips, 3, onBack = {}, initialPeriod = period)
            }
        }
        compose.mainClock.advanceTimeBy(1000)
        // The whole page, not only the screen: render it tall.
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Config(sdk = [36], qualifiers = "it-w390dp-h2300dp-xxhdpi")
    @Test fun statsMonthLight() = shootStats("stats_month_light", false, 60, io.github.facciofatica.sorso.data.StatsPeriod.Month)
    @Config(sdk = [36], qualifiers = "it-w390dp-h2300dp-xxhdpi")
    @Test fun statsWeekDark() = shootStats("stats_week_dark", true, 60, io.github.facciofatica.sorso.data.StatsPeriod.Week)
    @Config(sdk = [36], qualifiers = "it-w390dp-h2300dp-xxhdpi")
    @Test fun statsYearLight() = shootStats("stats_year_light", false, 200, io.github.facciofatica.sorso.data.StatsPeriod.Year)
    @Config(sdk = [36], qualifiers = "it-w390dp-h2300dp-xxhdpi")
    @Test fun statsNewUser() = shootStats("stats_new_light", false, 5, io.github.facciofatica.sorso.data.StatsPeriod.Month)

    @Test fun supporterSheet() = shootSheet("supporter_light", dark = false) {
        io.github.facciofatica.sorso.ui.supporter.SupporterSheet(
            io.github.facciofatica.sorso.ui.theme.CartaCobalto, supporter = false,
            offer = io.github.facciofatica.sorso.supporter.SupporterOffer(price = "2,99 €", available = true),
            onBuy = {}, onPreview = {}, onDismiss = {},
        )
    }

    @Test fun supporterSheetDark() = shootSheet("supporter_dark", dark = true) {
        io.github.facciofatica.sorso.ui.supporter.SupporterSheet(
            io.github.facciofatica.sorso.ui.theme.NotteTurchese, supporter = false,
            offer = io.github.facciofatica.sorso.supporter.SupporterOffer(),
            onBuy = {}, onPreview = {}, onDismiss = {},
        )
    }

    @Test fun homeCoralDark() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = true, colors = io.github.facciofatica.sorso.data.ColorTheme.Coral) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), 1250, 2000, loaded = true),
                    onAdd = { _, _, _ -> }, onUndo = {}, streakDays = 12,
                    drinks = supporterSettings.formatDrinks, supporter = true, sips = sampleSips,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "home_coral_dark.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun homeForestLight() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = false, colors = io.github.facciofatica.sorso.data.ColorTheme.Forest) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), 1250, 2000, loaded = true),
                    onAdd = { _, _, _ -> }, onUndo = {}, streakDays = 12, sips = sampleSips,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "home_forest_light.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Every palette, light and dark, with drinks on the tiles: home_palette_<name>_<light|dark>.png. */
    @Test fun allPalettes() {
        compose.mainClock.autoAdvance = false
        var current by androidx.compose.runtime.mutableStateOf(io.github.facciofatica.sorso.data.ColorTheme.Classic to false)
        compose.setContent {
            SorsoTheme(dark = current.second, colors = current.first) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), 1250, 2000, loaded = true),
                    onAdd = { _, _, _ -> }, onUndo = {}, streakDays = 12,
                    drinks = supporterSettings.formatDrinks, supporter = true, sips = sampleSips,
                )
            }
        }
        io.github.facciofatica.sorso.data.ColorTheme.entries.forEach { c ->
            listOf(false, true).forEach { dark ->
                current = c to dark
                compose.mainClock.advanceTimeBy(4000)
                compose.waitForIdle()
                val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
                val name = "home_palette_${c.name.lowercase()}_${if (dark) "dark" else "light"}.png"
                File(File("build/screenshots").apply { mkdirs() }, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }

    @Test fun homeCoralLight() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = false, colors = io.github.facciofatica.sorso.data.ColorTheme.Coral) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), 1250, 2000, loaded = true),
                    onAdd = { _, _, _ -> }, onUndo = {}, streakDays = 12, sips = sampleSips,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "home_coral_light.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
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
