package io.github.facciofatica.sorso.data

import org.json.JSONArray
import org.json.JSONObject

/** Plain JSON file the user keeps wherever they like. No cloud, no account. */
object Backup {
    private const val VERSION = 4

    /** Everything a backup holds. */
    data class Data(val sips: List<Sip>, val goals: List<GoalChange>, val drinks: List<CustomDrink> = emptyList())

    fun encode(data: Data): String = encode(data.sips, data.goals, data.drinks)

    fun encode(sips: List<Sip>, goals: List<GoalChange>, drinks: List<CustomDrink> = emptyList()): String = JSONObject()
        .put("app", "sorso")
        .put("version", VERSION)
        .put("sips", JSONArray().apply {
            sips.forEach { put(JSONObject().put("at", it.atMillis).put("day", it.day).put("ml", it.ml).put("drink", it.drink).put("counted", it.counted)) }
        })
        .put("goals", JSONArray().apply {
            goals.forEach { put(JSONObject().put("fromDay", it.fromDay).put("ml", it.ml)) }
        })
        .put("drinks", JSONArray().apply {
            drinks.forEach {
                put(JSONObject().put("id", it.id).put("name", it.name).put("color", it.color).put("hydration", it.hydration).put("size", it.sizeMl).put("archived", it.archived))
            }
        })
        .toString(2)

    /** Throws [IllegalArgumentException] if the file is not a sorso backup. */
    fun decode(text: String): Data {
        val root = runCatching { JSONObject(text) }.getOrElse { throw IllegalArgumentException("not json", it) }
        require(root.optString("app") == "sorso") { "not a sorso file" }
        require(root.optInt("version") in 1..VERSION) { "unsupported version" }
        val sipsJson = root.getJSONArray("sips")
        val goalsJson = root.optJSONArray("goals") ?: JSONArray()
        val sips = (0 until sipsJson.length()).map {
            val o = sipsJson.getJSONObject(it)
            val ml = o.getInt("ml")
            require(ml in 1..10_000) { "bad amount" }
            val counted = o.optInt("counted", ml).coerceIn(0, ml)
            Sip(atMillis = o.getLong("at"), day = o.getLong("day"), ml = ml, drink = o.optString("drink", "water").let { k -> if (k.startsWith(Drink.CUSTOM_PREFIX)) k else Drink.of(k).key }, counted = counted)
        }
        val goals = (0 until goalsJson.length()).map {
            val o = goalsJson.getJSONObject(it)
            GoalChange(fromDay = o.getLong("fromDay"), ml = o.getInt("ml"))
        }
        val drinksJson = root.optJSONArray("drinks") ?: JSONArray()
        val drinks = (0 until drinksJson.length()).map {
            val o = drinksJson.getJSONObject(it)
            CustomDrink(
                id = o.getLong("id"),
                name = o.getString("name").take(30),
                color = o.getLong("color"),
                hydration = o.optInt("hydration", 100).coerceIn(0, 100),
                sizeMl = o.optInt("size", 250).coerceIn(10, 1500),
                archived = o.optBoolean("archived", false),
            )
        }
        return Data(sips, goals, drinks)
    }
}
