package com.example.memquiz.data

import com.google.gson.JsonElement

/**
 * Jedno pytanie z pliku questions.json.
 * Pole "correct" to indeks (dla "choice") albo true/false (dla "truefalse"),
 * dlatego jest wczytywane jako JsonElement.
 */
data class Question(
    val id: Int,
    val type: String,
    val question: String,
    val answers: List<String>? = null,
    val correct: JsonElement,
    val hint: String
) {
    val isTrueFalse: Boolean
        get() = type == "truefalse"

    /** Odpowiedzi do wyświetlenia. Dla prawda/fałsz: 0 = Prawda, 1 = Fałsz. */
    fun options(): List<String> =
        if (isTrueFalse) listOf("Prawda", "Fałsz") else answers.orEmpty()

    /** Indeks poprawnej odpowiedzi w liście options(). */
    fun correctIndex(): Int =
        if (isTrueFalse) {
            if (correct.asBoolean) 0 else 1
        } else {
            correct.asInt
        }
}

/** Wynik jednego podejścia do quizu, zapisywany lokalnie. */
data class QuizResult(
    val timestamp: Long,
    val score: Int,
    val total: Int
) {
    val percent: Int
        get() = if (total == 0) 0 else score * 100 / total
}
