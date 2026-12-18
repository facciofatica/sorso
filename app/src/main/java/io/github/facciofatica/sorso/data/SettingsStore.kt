package io.github.facciofatica.sorso.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class ThemeMode { Auto, Light, Dark }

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
) {
    val mainFormat: Int get() = formats[1]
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
    }

    val settings: Flow<Settings> = context.dataStore.data.map { it.toSettings() }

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
        }
    }
}
