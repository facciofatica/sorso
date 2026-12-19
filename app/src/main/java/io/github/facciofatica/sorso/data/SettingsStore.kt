package io.github.facciofatica.sorso.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

enum class ThemeMode { Auto, Light, Dark }

/** Colour pairs (a light and a dark theme each). Classic is free; the others come with Sostenitore. */
enum class ColorTheme { Classic, Coral, Forest, Lavender, Mint, Apricot, Blueberry, Raspberry, Ink }

/** Launcher icons, switched with activity aliases. Classic is free. */
enum class AppIcon(val alias: String) {
    Classic(".IconClassic"),
    Paper(".IconPaper"),
    Lime(".IconLime"),
    /** Follows the colour palette: one alias per palette. */
    Match(""),
}

/** The alias to enable for an icon choice. Classic palette's matching icon is the classic icon. */
fun launcherAlias(icon: AppIcon, colors: ColorTheme): String = when {
    icon != AppIcon.Match -> icon.alias
    colors == ColorTheme.Classic -> AppIcon.Classic.alias
    else -> ".IconTheme" + colors.name
}

/** Every launcher alias in the manifest. */
val LAUNCHER_ALIASES: List<String> =
    AppIcon.entries.filter { it != AppIcon.Match }.map { it.alias } +
        ColorTheme.entries.filter { it != ColorTheme.Classic }.map { ".IconTheme" + it.name }

/** How often reminders come. Every 2 hours is free; the others come with Sostenitore. */
val REMINDER_INTERVALS = listOf(60, 90, 120, 180)

data class Settings(
    val onboarded: Boolean = false,
    val dayEndHour: Int = DayClock.DEFAULT_DAY_END_HOUR,
    val theme: ThemeMode = ThemeMode.Auto,
    /** The three tiles of the main screen; the middle one is highlighted and used by the notification. */
    val formats: List<Int> = listOf(150, 250, 500),
    val remindersOn: Boolean = false,
    val reminderFrom: Int = 9,
    val reminderTo: Int = 21,
    val skipIfRecent: Boolean = true,
    /** What each of the three tiles adds. */
    val formatDrinks: List<Drink> = listOf(Drink.Water, Drink.Water, Drink.Water),
    val colors: ColorTheme = ColorTheme.Classic,
    val icon: AppIcon = AppIcon.Classic,
    val reminderEveryMin: Int = 120,
    /** Sostenitore bought: a copy of what Google Play says, so the app works offline and starts fast. */
    val supporter: Boolean = false,
    /** "Idratazione reale": coffee, tea… count for less than their amount. Off by default. */
    val realHydrationOn: Boolean = false,
    /** Some people do not drink alcohol, or do not want to see it. */
    val showAlcohol: Boolean = true,
) {
    val mainFormat: Int get() = formats[1]
    val mainDrink: Drink get() = drinks[1]

    /** The choices that need Sostenitore fall back to the free ones without it (for example after a refund). */
    val drinks: List<Drink> get() = if (supporter) formatDrinks else listOf(Drink.Water, Drink.Water, Drink.Water)
    val effectiveColors: ColorTheme get() = if (supporter) colors else ColorTheme.Classic
    val effectiveIcon: AppIcon get() = if (supporter) icon else AppIcon.Classic
    val reminderEvery: Int get() = if (supporter) reminderEveryMin else 120
    val realHydration: Boolean get() = supporter && realHydrationOn
}

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val onboarded = booleanPreferencesKey("onboarded")
        val dayEndHour = intPreferencesKey("day_end_hour")
        val theme = stringPreferencesKey("theme")
        val format0 = intPreferencesKey("format_0")
        val format1 = intPreferencesKey("format_1")
        val format2 = intPreferencesKey("format_2")
        val remindersOn = booleanPreferencesKey("reminders_on")
        val reminderFrom = intPreferencesKey("reminder_from")
        val reminderTo = intPreferencesKey("reminder_to")
        val skipIfRecent = booleanPreferencesKey("skip_if_recent")
        val drinks = listOf(stringPreferencesKey("drink_0"), stringPreferencesKey("drink_1"), stringPreferencesKey("drink_2"))
        val colors = stringPreferencesKey("colors")
        val icon = stringPreferencesKey("icon")
        val reminderEvery = intPreferencesKey("reminder_every")
        val supporter = booleanPreferencesKey("supporter")
        val realHydration = booleanPreferencesKey("real_hydration")
        val showAlcohol = booleanPreferencesKey("show_alcohol")
    }

    // Again when the custom drinks load or change: quick keys may hold one of them.
    val settings: Flow<Settings> = context.dataStore.data.combine(DrinkRegistry.state) { prefs, _ -> prefs.toSettings() }

    suspend fun current(): Settings = settings.first()

    private fun Preferences.toSettings(): Settings {
        val d = Settings()
        return Settings(
            onboarded = this[Keys.onboarded] ?: d.onboarded,
            dayEndHour = this[Keys.dayEndHour] ?: d.dayEndHour,
            theme = this[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: d.theme,
            formats = listOf(
                this[Keys.format0] ?: d.formats[0],
                this[Keys.format1] ?: d.formats[1],
                this[Keys.format2] ?: d.formats[2],
            ),
            remindersOn = this[Keys.remindersOn] ?: d.remindersOn,
            reminderFrom = this[Keys.reminderFrom] ?: d.reminderFrom,
            reminderTo = this[Keys.reminderTo] ?: d.reminderTo,
            skipIfRecent = this[Keys.skipIfRecent] ?: d.skipIfRecent,
            // A deleted drink of one's own, or alcohol while it is hidden, gives the key back to water.
            formatDrinks = Keys.drinks.map { k -> this[k]?.takeUnless { DrinkRegistry.isArchived(it) }.let { Drink.of(it) }.let { if (it.alcohol && this[Keys.showAlcohol] == false) Drink.Water else it } },
            colors = this[Keys.colors]?.let { runCatching { ColorTheme.valueOf(it) }.getOrNull() } ?: d.colors,
            icon = this[Keys.icon]?.let { runCatching { AppIcon.valueOf(it) }.getOrNull() } ?: d.icon,
            reminderEveryMin = this[Keys.reminderEvery]?.takeIf { it in REMINDER_INTERVALS } ?: d.reminderEveryMin,
            supporter = this[Keys.supporter] ?: d.supporter,
            realHydrationOn = this[Keys.realHydration] ?: d.realHydrationOn,
            showAlcohol = this[Keys.showAlcohol] ?: d.showAlcohol,
        )
    }

    suspend fun update(transform: (Settings) -> Settings) {
        context.dataStore.edit { prefs ->
            val s = transform(prefs.toSettings())
            prefs[Keys.onboarded] = s.onboarded
            prefs[Keys.dayEndHour] = s.dayEndHour
            prefs[Keys.theme] = s.theme.name
            prefs[Keys.format0] = s.formats[0]
            prefs[Keys.format1] = s.formats[1]
            prefs[Keys.format2] = s.formats[2]
            prefs[Keys.remindersOn] = s.remindersOn
            prefs[Keys.reminderFrom] = s.reminderFrom
            prefs[Keys.reminderTo] = s.reminderTo
            prefs[Keys.skipIfRecent] = s.skipIfRecent
            Keys.drinks.forEachIndexed { i, key -> prefs[key] = s.formatDrinks[i].key }
            prefs[Keys.colors] = s.colors.name
            prefs[Keys.icon] = s.icon.name
            prefs[Keys.reminderEvery] = s.reminderEveryMin
            prefs[Keys.supporter] = s.supporter
            prefs[Keys.realHydration] = s.realHydrationOn
            prefs[Keys.showAlcohol] = s.showAlcohol
        }
    }
}
