package com.example.memquiz.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.example.memquiz.data.QuizResult
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter

/** Ile ostatnich podejść pokazujemy na wykresie. */
private const val MAX_BARS = 10

private val percentFormatter = object : ValueFormatter() {
    override fun getFormattedValue(value: Float): String = "${value.toInt()}%"
}

private val attemptFormatter = object : ValueFormatter() {
    override fun getFormattedValue(value: Float): String = "#${value.toInt()}"
}

/**
 * Wykres słupkowy postępów (MPAndroidChart, zewnętrzna biblioteka – wymaganie b).
 * Oś X: numer podejścia, oś Y: % poprawnych odpowiedzi.
 * MPAndroidChart to klasyczny View, więc osadzamy go w Compose przez AndroidView.
 */
@Composable
fun ProgressChart(
    results: List<QuizResult>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary.toArgb()
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()

    AndroidView(
        modifier = modifier,
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(false)
                setFitBars(true)
                setNoDataText("Brak wyników")

                axisRight.isEnabled = false
                axisLeft.apply {
                    axisMinimum = 0f
                    axisMaximum = 100f
                    granularity = 25f
                    setLabelCount(5, true)
                    valueFormatter = percentFormatter
                }
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    setDrawGridLines(false)
                    valueFormatter = attemptFormatter
                }
            }
        },
        update = { chart ->
            val recent = results.takeLast(MAX_BARS)
            val firstAttempt = results.size - recent.size + 1
            val entries = recent.mapIndexed { i, result ->
                BarEntry((firstAttempt + i).toFloat(), result.percent.toFloat())
            }

            val dataSet = BarDataSet(entries, "Wynik").apply {
                color = barColor
                valueTextColor = textColor
                valueTextSize = 11f
                valueFormatter = percentFormatter
            }

            chart.data = BarData(dataSet).apply { barWidth = 0.6f }
            chart.axisLeft.textColor = textColor
            chart.xAxis.textColor = textColor
            chart.xAxis.setLabelCount(entries.size, false)
            chart.invalidate()
        }
    )
}
