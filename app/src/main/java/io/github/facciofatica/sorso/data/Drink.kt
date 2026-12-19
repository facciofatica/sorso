package io.github.facciofatica.sorso.data

/**
 * What was drunk. Water is free; the others come with Sostenitore.
 *
 * [hydration] is how much of the amount counts with "Idratazione reale" on (percent). Without it every
 * drink counts in full. The values are rounded from the beverage hydration index (Maughan et al. 2016,
 * Am J Clin Nutr) and similar studies: indicative, not medical advice.
 * [sizes] are the quick amounts offered for the drink, in ml. [color] is fixed: it must sit well on
 * every palette, so it never follows the theme (water does).
 */
enum class Drink(val key: String, val hydration: Int, val sizes: List<Int>, val color: Long, val alcohol: Boolean = false) {
    Water("water", 100, listOf(150, 250, 500), 0),
    Sparkling("sparkling", 100, listOf(200, 330, 500), 0xFF7DB9E8),
    Tea("tea", 90, listOf(150, 250, 350), 0xFFC8893B),
    Herbal("herbal", 100, listOf(150, 250, 350), 0xFF8DB255),
    Coffee("coffee", 80, listOf(40, 150, 300), 0xFF6B4128),
    Milk("milk", 90, listOf(125, 200, 250), 0xFFCDBFA6),
    Juice("juice", 85, listOf(125, 200, 330), 0xFFF0A830),
    Sport("sport", 95, listOf(330, 500, 750), 0xFF2FB8B0),
    Soda("soda", 90, listOf(200, 330, 500), 0xFFD64550),

    // Alcohol is logged, never counted towards the goal (user's choice, 19 dec): a beer must not keep a streak alive.
    Beer("beer", 0, listOf(200, 400, 500), 0xFFE6CF7A, alcohol = true),
    Wine("wine", 0, listOf(100, 150, 250), 0xFF8E2448, alcohol = true),
    Spritz("spritz", 0, listOf(150, 200, 300), 0xFFFF8A3D, alcohol = true);

    /** What [ml] of this drink adds to the day. Alcohol adds nothing, with or without "Idratazione reale". */
    fun counted(ml: Int, real: Boolean): Int = when {
        alcohol -> 0
        real -> (ml * hydration + 50) / 100
        else -> ml
    }

    companion object {
        fun of(key: String?): Drink = entries.firstOrNull { it.key == key } ?: Water
    }
}
