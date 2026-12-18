package me.scriptorium

import org.json.JSONArray
import org.json.JSONObject

val SUBJECTS = listOf("Softverski inženjering", "Mašinsko učenje", "HPC")

enum class ThemeMode { LIGHT, DARK, AUTO }

data class Script(
    val title: String, val subject: String, val date: String, val summary: String,
    val sections: List<Pair<String, String>>, val terms: List<String>,
)
data class Card(val front: String, val back: String, val subject: String)
data class Question(
    val text: String, val options: List<String>, val correct: Int,
    val explanation: String, val subject: String,
)
data class ChatMsg(val fromMe: Boolean, val text: String)

private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
private fun JSONArray.strings() = (0 until length()).map { getString(it) }

fun parseScript(d: JSONObject, subject: String, date: String) = Script(
    d.getString("title"), subject, date, d.getString("summary"),
    d.getJSONArray("sections").objects().map { it.getString("heading") to it.getString("text") },
    d.getJSONArray("key_terms").strings(),
)

fun parseQuiz(d: JSONObject, subject: String) = d.getJSONArray("questions").objects().map {
    Question(
        it.getString("text"), it.getJSONArray("options").strings(),
        it.getInt("correct"), it.optString("explanation"), subject,
    )
}

fun parseCards(d: JSONObject, subject: String) = d.getJSONArray("cards").objects().map {
    Card(it.getString("front"), it.getString("back"), subject)
}
