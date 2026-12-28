package pl.sewer.cwiczenia.ui.screens.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.sewer.cwiczenia.ui.components.ChartPoint
import pl.sewer.cwiczenia.ui.components.MetricLineChart
import pl.sewer.cwiczenia.ui.components.formatSeconds
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val shortDateFmt = DateTimeFormatter.ofPattern("d.MM")
private val fullDateFmt = DateTimeFormatter.ofPattern("d.MM.yyyy")

private fun formatMillis(millis: Long, fmt: DateTimeFormatter = shortDateFmt): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(fmt)

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj pomiar")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
        ) {
            item {
                Text("Postępy", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Śledź wagę, obwód talii, rekordy i historię treningów.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                val latest = state.measurements.lastOrNull()
                val latestWeight = latest?.weightKg ?: state.profile.startWeightKg
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(
                        title = "Waga",
                        value = String.format(Locale.forLanguageTag("pl"), "%.1f kg", latestWeight),
                        subtitle = String.format(Locale.forLanguageTag("pl"), "cel: %.1f kg", state.profile.targetWeightKg),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        title = "Talia",
                        value = latest?.waistCm?.let { String.format(Locale.forLanguageTag("pl"), "%.1f cm", it) } ?: "—",
                        subtitle = String.format(Locale.forLanguageTag("pl"), "cel: %.1f cm", state.profile.targetWaistCm),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        title = "BMI",
                        value = String.format(Locale.forLanguageTag("pl"), "%.1f", state.bmi),
                        subtitle = state.bmiLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                BeforeAfterPhotosSection()
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Wykres wagi (kg)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        MetricLineChart(
                            points = state.measurements.map {
                                ChartPoint(formatMillis(it.dateMillis), it.weightKg)
                            },
                            lineColor = MaterialTheme.colorScheme.primary,
                            unit = "kg",
                            targetValue = state.profile.targetWeightKg
                        )
                        if (state.forecast.message.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = state.forecast.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            val waistPoints = state.measurements.mapNotNull { m ->
                m.waistCm?.let { ChartPoint(formatMillis(m.dateMillis), it) }
            }
            if (waistPoints.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Obwód talii (cm)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            MetricLineChart(
                                points = waistPoints,
                                lineColor = MaterialTheme.colorScheme.secondary,
                                unit = "cm",
                                targetValue = state.profile.targetWaistCm
                            )
                        }
                    }
                }
            }

            if (state.records.isNotEmpty()) {
                item {
                    Text(
                        text = "Rekordy osobiste",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(state.records.take(8), key = { it.exerciseId }) { rec ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Column {
                                    Text(rec.exerciseName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        formatMillis(rec.achievedAtMillis, fullDateFmt),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = if (rec.metricType == "TIME") formatSeconds(rec.value) else "${rec.value} powt.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (state.fitnessTests.isNotEmpty()) {
                item {
                    Text(
                        text = "Testy sprawności",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(state.fitnessTests, key = { it.id }) { test ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                formatMillis(test.dateMillis, fullDateFmt),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Pompki: ${test.pushupsMax}", fontWeight = FontWeight.SemiBold)
                                Text("Deska: ${test.plankSec} s", fontWeight = FontWeight.SemiBold)
                                Text("Przysiady: ${test.squats60s}", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Historia treningów",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            if (state.sessions.isEmpty()) {
                item {
                    Text(
                        text = "Jeszcze nie ukończyłeś żadnego treningu. Rozpocznij dzisiejszą sesję w zakładce „Dziś”!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.sessions, key = { it.id }) { s ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.planDayTitle, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${formatMillis(s.completedAtMillis, fullDateFmt)} • ${formatSeconds(s.durationSeconds)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "~${s.estimatedCalories} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMeasurementDialog(
            initialWeight = state.measurements.lastOrNull()?.weightKg ?: state.profile.startWeightKg,
            initialWaist = state.measurements.lastOrNull()?.waistCm,
            onDismiss = { showAddDialog = false },
            onSave = { w, waist ->
                viewModel.addMeasurement(w, waist)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun SummaryMetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AddMeasurementDialog(
    initialWeight: Float,
    initialWaist: Float?,
    onDismiss: () -> Unit,
    onSave: (Float, Float?) -> Unit
) {
    var weightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialWeight)) }
    var waistText by remember { mutableStateOf(initialWaist?.let { String.format(Locale.US, "%.1f", it) } ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy pomiar") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Waga (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = waistText,
                    onValueChange = { waistText = it },
                    label = { Text("Obwód talii (cm, opcjonalnie)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.replace(",", ".").toFloatOrNull()
                    if (w != null && w in 30f..250f) {
                        val waist = waistText.replace(",", ".").toFloatOrNull()
                        onSave(w, waist)
                    }
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj") }
        }
    )
}
