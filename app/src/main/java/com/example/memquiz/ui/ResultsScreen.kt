package com.example.memquiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memquiz.data.QuizResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultsScreen(
    results: List<QuizResult>,
    onBack: () -> Unit
) {
    val last = results.lastOrNull()
    val dateFormat = remember {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("pl"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Wyniki", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        if (last == null) {
            Text("Nie masz jeszcze żadnych wyników. Rozwiąż pierwszy quiz!")
            Spacer(Modifier.weight(1f))
        } else {
            Text("Ostatni quiz", style = MaterialTheme.typography.titleMedium)
            Text(
                "${last.score}/${last.total} (${last.percent}%)",
                style = MaterialTheme.typography.displaySmall
            )

            Spacer(Modifier.height(16.dp))

            // TODO: tutaj wstawimy wykres postępów z MPAndroidChart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Miejsce na wykres postępów")
            }

            Spacer(Modifier.height(16.dp))
            Text("Historia", style = MaterialTheme.typography.titleMedium)

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(results.reversed()) { result ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(dateFormat.format(Date(result.timestamp)))
                        Text("${result.score}/${result.total}")
                    }
                }
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Powrót do menu")
        }
    }
}
