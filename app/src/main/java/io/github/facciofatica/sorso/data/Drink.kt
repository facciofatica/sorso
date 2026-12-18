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
enum class Drink(val key: String, val hydration: Int, val sizes: List<Int>, val color: Long) {
    Water("water", 100, listOf(150, 250, 500), 0),
    Sparkling("sparkling", 100, listOf(200, 330, 500), 0xFF7DB9E8),
    Tea("tea", 90, listOf(150, 250, 350), 0xFFC8893B),
    Herbal("herbal", 100, listOf(150, 250, 350), 0xFF8DB255),
    Coffee("coffee", 80, listOf(40, 150, 300), 0xFF6B4128),
    Milk("milk", 90, listOf(125, 200, 250), 0xFFCDBFA6),
    Juice("juice", 85, listOf(125, 200, 330), 0xFFF0A830),
    Sport("sport", 95, listOf(330, 500, 750), 0xFF2FB8B0);

    /** What [ml] of this drink adds to the day. */
    fun counted(ml: Int, real: Boolean): Int = if (real) (ml * hydration + 50) / 100 else ml

    companion object {
        fun of(key: String?): Drink = entries.firstOrNull { it.key == key } ?: Water
    }
}
