package com.example.memquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.memquiz.ui.QuizScreen
import com.example.memquiz.ui.QuizViewModel
import com.example.memquiz.ui.ResultsScreen
import com.example.memquiz.ui.StartScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MemQuizApp()
            }
        }
    }
}

private object Routes {
    const val START = "start"
    const val QUIZ = "quiz"
    const val RESULTS = "results"
}

@Composable
fun MemQuizApp(vm: QuizViewModel = viewModel()) {
    val nav = rememberNavController()

    Scaffold { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.START,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.START) {
                StartScreen(
                    loadState = vm.loadState,
                    onStart = {
                        vm.startQuiz()
                        nav.navigate(Routes.QUIZ)
                    },
                    onResults = { nav.navigate(Routes.RESULTS) },
                    onRetry = vm::loadQuestions
                )
            }
            composable(Routes.QUIZ) {
                QuizScreen(
                    state = vm.quiz,
                    onAnswer = vm::answer,
                    onHint = vm::showHint,
                    onNext = vm::next,
                    onFinished = {
                        nav.navigate(Routes.RESULTS) {
                            popUpTo(Routes.START) // po quizie "wstecz" wraca do menu
                        }
                    }
                )
            }
            composable(Routes.RESULTS) {
                ResultsScreen(
                    results = vm.results,
                    onBack = { nav.popBackStack(Routes.START, inclusive = false) }
                )
            }
        }
    }
}
