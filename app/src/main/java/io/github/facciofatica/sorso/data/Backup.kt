package io.github.facciofatica.sorso.data

import org.json.JSONArray
import org.json.JSONObject

/** Plain JSON file the user keeps wherever they like. No cloud, no account. */
object Backup {
    private const val VERSION = 3

    fun encode(sips: List<Sip>, goals: List<GoalChange>): String = JSONObject()
        .put("app", "sorso")
        .put("version", VERSION)
        .put("sips", JSONArray().apply {
            sips.forEach { put(JSONObject().put("at", it.atMillis).put("day", it.day).put("ml", it.ml).put("drink", it.drink).put("counted", it.counted)) }
        })
        .put("goals", JSONArray().apply {
            goals.forEach { put(JSONObject().put("fromDay", it.fromDay).put("ml", it.ml)) }
        })
        .toString(2)

    /** Throws [IllegalArgumentException] if the file is not a sorso backup. */
    fun decode(text: String): Pair<List<Sip>, List<GoalChange>> {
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
            Sip(atMillis = o.getLong("at"), day = o.getLong("day"), ml = ml, drink = Drink.of(o.optString("drink", null)).key, counted = counted)
        }
        val goals = (0 until goalsJson.length()).map {
            val o = goalsJson.getJSONObject(it)
            GoalChange(fromDay = o.getLong("fromDay"), ml = o.getInt("ml"))
        }
        return sips to goals
    }
}
