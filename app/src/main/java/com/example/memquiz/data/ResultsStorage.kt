package com.example.memquiz.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Zapis historii wyników w SharedPreferences (jako JSON). */
class ResultsStorage(context: Context) {

    private val prefs = context.getSharedPreferences("memquiz", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<QuizResult> {
        val json = prefs.getString(KEY_RESULTS, null) ?: return emptyList()
        val type = object : TypeToken<List<QuizResult>>() {}.type
        return gson.fromJson(json, type)
    }

    fun save(result: QuizResult) {
        val all = load() + result
        prefs.edit().putString(KEY_RESULTS, gson.toJson(all)).apply()
    }

    companion object {
        private const val KEY_RESULTS = "results"
    }
}
