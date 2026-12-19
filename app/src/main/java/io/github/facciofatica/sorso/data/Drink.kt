package io.github.facciofatica.sorso.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * What was drunk. Water is free; the others come with Sostenitore.
 *
 * Built-in drinks are the constants below; the user's own drinks ("custom:<id>") come from the database
 * through [DrinkRegistry]. Two drinks are the same when their keys are.
 *
 * [hydration] is how much of the amount counts with "Idratazione reale" on (percent). Without it every
 * drink counts in full, except alcohol (never) and custom drinks (always what the user chose). The values
 * are rounded from the beverage hydration index (Maughan et al. 2016, Am J Clin Nutr) and similar studies:
 * indicative, not medical advice. [sizes] are the quick amounts offered for the drink, in ml. [color] is
 * fixed: it must sit well on every palette, so it never follows the theme (water does).
 */
class Drink private constructor(
    val key: String,
    val hydration: Int,
    val sizes: List<Int>,
    val color: Long,
    val alcohol: Boolean = false,
    /** Custom drinks only: the name the user gave it. */
    val customName: String? = null,
    val customId: Long? = null,
) {
    val isCustom: Boolean get() = customId != null || key.startsWith(CUSTOM_PREFIX)

    /** What [ml] of this drink adds to the day. */
    fun counted(ml: Int, real: Boolean): Int = when {
        alcohol -> 0
        isCustom -> (ml * hydration + 50) / 100
        real -> (ml * hydration + 50) / 100
        else -> ml
    }

    override fun equals(other: Any?) = other is Drink && other.key == key
    override fun hashCode() = key.hashCode()
    override fun toString() = key

    companion object {
        const val CUSTOM_PREFIX = "custom:"

        val Water = Drink("water", 100, listOf(150, 250, 500), 0)
        val Sparkling = Drink("sparkling", 100, listOf(200, 330, 500), 0xFF7DB9E8)
        val Tea = Drink("tea", 90, listOf(150, 250, 350), 0xFFC8893B)
        val Herbal = Drink("herbal", 100, listOf(150, 250, 350), 0xFF8DB255)
        val Coffee = Drink("coffee", 80, listOf(40, 150, 300), 0xFF6B4128)
        val Milk = Drink("milk", 90, listOf(125, 200, 250), 0xFFCDBFA6)
        val Juice = Drink("juice", 85, listOf(125, 200, 330), 0xFFF0A830)
        val Sport = Drink("sport", 95, listOf(330, 500, 750), 0xFF2FB8B0)
        val Soda = Drink("soda", 90, listOf(200, 330, 500), 0xFFD64550)

        // Alcohol is logged, never counted towards the goal (user's choice, 19 dec): a beer must not keep a streak alive.
        val Beer = Drink("beer", 0, listOf(200, 400, 500), 0xFFE6CF7A, alcohol = true)
        val Wine = Drink("wine", 0, listOf(100, 150, 250), 0xFF8E2448, alcohol = true)
        val Spritz = Drink("spritz", 0, listOf(150, 200, 300), 0xFFFF8A3D, alcohol = true)
        val Prosecco = Drink("prosecco", 0, listOf(100, 125, 200), 0xFFD8E39A, alcohol = true)
        val Cocktail = Drink("cocktail", 0, listOf(100, 150, 250), 0xFFE0457B, alcohol = true)
        val Spirits = Drink("spirits", 0, listOf(20, 40, 60), 0xFF9B7BD1, alcohol = true)

        /** Everything but alcohol, then alcohol: the picker shows them as two groups. */
        val builtIns: List<Drink> = listOf(
            Water, Sparkling, Tea, Herbal, Coffee, Milk, Juice, Sport, Soda,
            Beer, Wine, Prosecco, Spritz, Cocktail, Spirits,
        )

        /** Built-ins, then the user's own drinks that are not deleted. */
        val entries: List<Drink> get() = builtIns + DrinkRegistry.active

        /** Colours offered for a custom drink: chosen to sit well on every palette. */
        val CustomColors: List<Long> = listOf(
            0xFFE76F51, 0xFFF4A261, 0xFFE9C46A, 0xFF8AB17D, 0xFF2A9D8F, 0xFF457B9D, 0xFF6D597A, 0xFFB5838D,
        )

        fun custom(row: CustomDrink): Drink {
            val s = row.sizeMl.coerceIn(10, 1500)
            val small = ((s / 2) / 10 * 10).coerceAtLeast(10)
            val big = (s * 2).coerceAtMost(1500)
            return Drink(CUSTOM_PREFIX + row.id, row.hydration.coerceIn(0, 100), listOf(small, s, big), row.color, customName = row.name, customId = row.id)
        }

        fun of(key: String?): Drink {
            if (key == null) return Water
            builtIns.firstOrNull { it.key == key }?.let { return it }
            if (key.startsWith(CUSTOM_PREFIX)) {
                // Deleted drinks still name their past sips; before the list is loaded, a neutral stand-in.
                return DrinkRegistry.all.firstOrNull { it.key == key }
                    ?: Drink(key, 100, listOf(150, 250, 500), 0xFF9A958C)
            }
            return Water
        }
    }
}

/** The user's own drinks, kept in memory for quick lookups by key. Filled by the app from the database. */
object DrinkRegistry {
    /**
     * The rows themselves, not only the drinks: drinks are equal by key, so a renamed or recoloured drink
     * would otherwise look unchanged and nothing would redraw.
     */
    class Snapshot(val rows: List<CustomDrink>) {
        val all: List<Drink> = rows.map { Drink.custom(it) }
        val active: List<Drink> = rows.filter { !it.archived }.map { Drink.custom(it) }
        override fun equals(other: Any?) = other is Snapshot && other.rows == rows
        override fun hashCode() = rows.hashCode()
    }

    private val flow = MutableStateFlow(Snapshot(emptyList()))
    val state: StateFlow<Snapshot> = flow
    val all: List<Drink> get() = flow.value.all
    val active: List<Drink> get() = flow.value.active

    /** A deleted drink of one's own: quick keys holding it go back to water. */
    fun isArchived(key: String): Boolean = flow.value.rows.any { Drink.CUSTOM_PREFIX + it.id == key && it.archived }

    fun update(rows: List<CustomDrink>) {
        flow.value = Snapshot(rows)
    }
}
