package com.example.memquiz.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun StartScreen(
    loadState: LoadState,
    onStart: () -> Unit,
    onResults: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("MemQuiz", style = MaterialTheme.typography.displayMedium)
        Text("Quiz o zarządzaniu pamięcią", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(48.dp))

        when (loadState) {
            LoadState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
                Text("Pobieranie pytań…")
            }

            is LoadState.Error -> {
                Text(
                    loadState.message,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry) { Text("Spróbuj ponownie") }
            }

            LoadState.Ready -> {
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                    Text("Rozpocznij quiz")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = onResults, modifier = Modifier.fillMaxWidth()) {
            Text("Moje wyniki")
        }
    }
}
