package pl.sewer.cwiczenia.ui.screens.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.sewer.cwiczenia.domain.ReadinessLevel
import pl.sewer.cwiczenia.ui.components.dayOfWeekFull
import pl.sewer.cwiczenia.ui.components.formatSeconds
import java.time.LocalDate
import java.util.Locale

@Composable
fun TodayScreen(
    onStartWorkout: (Long, Int) -> Unit,
    onOpenExercise: (String) -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var readinessDialogDayId by remember { mutableStateOf<Long?>(null) }
    val todayDow = LocalDate.now().dayOfWeek.value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        item {
            val hello = if (state.profile.name.isBlank()) "Dzień dobry!" else "Cześć, ${state.profile.name}!"
            Text(hello, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "${dayOfWeekFull(todayDow)} • ${state.activePlan?.name ?: "Plan startowy"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    title = "Seria",
                    value = "${state.streakDays} dni",
                    icon = {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = "Treningi",
                    value = "${state.totalWorkouts}",
                    icon = null,
                    modifier = Modifier.weight(1f)
                )
                val diff = state.latestWeightKg - state.profile.targetWeightKg
                StatChipCard(
                    title = "Do celu",
                    value = if (diff <= 0.1f) "OK!" else String.format(Locale.forLanguageTag("pl"), "%.1f kg", diff),
                    icon = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            val today = state.todayPlanDay
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.completedToday) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Dzisiejszy trening zaliczony!",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (today == null || today.isRest) {
                        Text(
                            text = "Dzień regeneracji",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Organizm wzmacnia się w czasie odpoczynku. Jeśli masz ochotę na ruch, zrób 10 minut lekkiego rozciągania.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        state.stretchDayId?.let { stretchId ->
                            Button(
                                onClick = { onStartWorkout(stretchId, ReadinessLevel.OK.code) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.SelfImprovement, contentDescription = null)
                                Text("  Zrób rozciąganie (10 min)")
                            }
                        }
                    } else {
                        Text(
                            text = today.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Ok. ${today.estimatedMinutes} min • ${state.exercises.size} ćwiczeń • bez sprzętu",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Button(
                            onClick = { readinessDialogDayId = today.id },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text(
                                text = if (state.completedToday) "  Powtórz trening" else "  Zacznij trening",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (state.exercises.isNotEmpty()) {
            item {
                Text(
                    text = "Plan na dziś",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(state.exercises, key = { it.planItem.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenExercise(item.planItem.exerciseId) },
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.exerciseName, fontWeight = FontWeight.SemiBold)
                            val target = if (item.metricType == "TIME") {
                                formatSeconds(item.planItem.durationSec)
                            } else {
                                "${item.planItem.reps} powt."
                            }
                            Text(
                                text = "${item.planItem.sets} × $target • przerwa ${item.planItem.restSec} s",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (state.stretchDayId != null && state.todayPlanDay?.isRest == false) {
            item {
                OutlinedButton(
                    onClick = { onStartWorkout(state.stretchDayId!!, ReadinessLevel.OK.code) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.SelfImprovement, contentDescription = null)
                    Text("  Szybkie rozciąganie (10 min)")
                }
            }
        }
    }

    readinessDialogDayId?.let { dayId ->
        AlertDialog(
            onDismissRequest = { readinessDialogDayId = null },
            title = { Text("Jak się dziś czujesz?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Dopasuję objętość dzisiejszej sesji do Twojej energii:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    ReadinessLevel.entries.forEach { level ->
                        Button(
                            onClick = {
                                readinessDialogDayId = null
                                onStartWorkout(dayId, level.code)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(level.label)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { readinessDialogDayId = null }) { Text("Anuluj") }
            }
        )
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    icon: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                icon?.invoke()
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
