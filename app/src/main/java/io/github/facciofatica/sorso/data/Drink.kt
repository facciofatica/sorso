package io.github.facciofatica.sorso.data

/**
 * What was drunk. Water is free; the others come with Sostenitore.
 * Every drink counts in full towards the goal: sorso keeps it simple and does not weigh caffeine or sugar.
 */
enum class Drink(val key: String) {
    Water("water"),
    Tea("tea"),
    Coffee("coffee"),
    Milk("milk"),
    Juice("juice");

    companion object {
        fun of(key: String?): Drink = entries.firstOrNull { it.key == key } ?: Water
    }
}
