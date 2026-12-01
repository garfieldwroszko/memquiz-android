package com.example.memquiz.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memquiz.data.Question
import com.example.memquiz.data.QuestionApi
import com.example.memquiz.data.QuizResult
import com.example.memquiz.data.ResultsStorage
import kotlinx.coroutines.launch

const val QUESTIONS_PER_QUIZ = 10
const val MAX_HINTS = 3

/** Stan pobierania pytań (ekran Start). */
sealed interface LoadState {
    data object Loading : LoadState
    data class Error(val message: String) : LoadState
    data object Ready : LoadState
}

/** Stan trwającego quizu (ekran Quiz). */
data class QuizState(
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val score: Int = 0,
    val hintsLeft: Int = MAX_HINTS,
    val hintVisible: Boolean = false,
    val selectedAnswer: Int? = null,
    val finished: Boolean = false
) {
    val current: Question?
        get() = questions.getOrNull(index)

    val isLastQuestion: Boolean
        get() = index == questions.lastIndex
}

class QuizViewModel(app: Application) : AndroidViewModel(app) {

    private val api = QuestionApi.create()
    private val storage = ResultsStorage(app)
    private var allQuestions: List<Question> = emptyList()

    var loadState by mutableStateOf<LoadState>(LoadState.Loading)
        private set

    var quiz by mutableStateOf(QuizState())
        private set

    var results by mutableStateOf(storage.load())
        private set

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        loadState = LoadState.Loading
        viewModelScope.launch {
            loadState = try {
                allQuestions = api.getQuestions()
                LoadState.Ready
            } catch (e: Exception) {
                LoadState.Error("Nie udało się pobrać pytań. Sprawdź połączenie z internetem.")
            }
        }
    }

    fun startQuiz() {
        quiz = QuizState(questions = allQuestions.shuffled().take(QUESTIONS_PER_QUIZ))
    }

    fun answer(index: Int) {
        val question = quiz.current ?: return
        if (quiz.selectedAnswer != null) return // już odpowiedziano
        val points = if (index == question.correctIndex()) 1 else 0
        quiz = quiz.copy(selectedAnswer = index, score = quiz.score + points)
    }

    /** Wywoływane przyciskiem, a później także potrząśnięciem telefonu. */
    fun showHint() {
        if (quiz.hintVisible || quiz.hintsLeft == 0 || quiz.selectedAnswer != null) return
        quiz = quiz.copy(hintVisible = true, hintsLeft = quiz.hintsLeft - 1)
    }

    fun next() {
        if (quiz.selectedAnswer == null) return
        if (quiz.isLastQuestion) {
            storage.save(QuizResult(System.currentTimeMillis(), quiz.score, quiz.questions.size))
            results = storage.load()
            quiz = quiz.copy(finished = true)
        } else {
            quiz = quiz.copy(index = quiz.index + 1, selectedAnswer = null, hintVisible = false)
        }
    }
}
