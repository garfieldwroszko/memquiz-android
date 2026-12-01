package com.example.memquiz.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CorrectGreen = Color(0xFF2E7D32)

@Composable
fun QuizScreen(
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onHint: () -> Unit,
    onNext: () -> Unit,
    onFinished: () -> Unit
) {
    LaunchedEffect(state.finished) {
        if (state.finished) onFinished()
    }

    val question = state.current ?: return
    val selected = state.selectedAnswer
    val correct = question.correctIndex()

    // Sensory: potrząśnięcie = podpowiedź, przechylenie w lewo = Fałsz, w prawo = Prawda
    MotionSensorEffect(
        onShake = onHint,
        onTiltLeft = { if (question.isTrueFalse) onAnswer(1) },
        onTiltRight = { if (question.isTrueFalse) onAnswer(0) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pytanie ${state.index + 1}/${state.questions.size}")
            Text("Podpowiedzi: ${state.hintsLeft}")
        }

        LinearProgressIndicator(
            progress = { (state.index + 1f) / state.questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        Text(question.question, style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(16.dp))

        if (state.hintVisible) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Podpowiedź: ${question.hint}", modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }

        question.options().forEachIndexed { i, option ->
            val container = when {
                selected == null -> MaterialTheme.colorScheme.primary
                i == correct -> CorrectGreen
                i == selected -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val content =
                if (container == MaterialTheme.colorScheme.surfaceVariant) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    Color.White
                }

            Button(
                onClick = { onAnswer(i) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(option)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (selected == null) {
            if (question.isTrueFalse) {
                Text(
                    "Przechyl telefon: w lewo = Fałsz, w prawo = Prawda",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (state.hintsLeft > 0 && !state.hintVisible) {
                Text(
                    "Potrząśnij telefonem, aby zobaczyć podpowiedź",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // Przycisk zapasowy (np. do testów na emulatorze)
            TextButton(
                onClick = onHint,
                enabled = state.hintsLeft > 0 && !state.hintVisible
            ) {
                Text("Pokaż podpowiedź")
            }
        } else {
            Text(
                if (selected == correct) "Dobrze!" else "Niestety, źle.",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.isLastQuestion) "Zakończ" else "Dalej")
            }
        }
    }
}
