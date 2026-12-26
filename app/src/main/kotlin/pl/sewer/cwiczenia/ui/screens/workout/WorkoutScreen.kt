package pl.sewer.cwiczenia.ui.screens.workout

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.sewer.cwiczenia.domain.RpeRating
import pl.sewer.cwiczenia.ui.components.ExerciseAnimationView
import pl.sewer.cwiczenia.ui.components.formatSeconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    onExit: () -> Unit,
    viewModel: WorkoutViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Ekran nie gaśnie podczas treningu
    DisposableEffect(Unit) {
        val window = (context as? ComponentActivity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                val total = state.steps.size.coerceAtLeast(1)
                Text(
                    when (state.phase) {
                        WorkoutPhase.REST -> "Przerwa"
                        WorkoutPhase.RPE_SUMMARY -> "Podsumowanie"
                        else -> "Seria ${state.currentIndex + 1} / $total"
                    }
                )
            },
            actions = {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.Close, contentDescription = "Zakończ")
                }
            }
        )

        if (state.steps.isNotEmpty() && state.phase != WorkoutPhase.RPE_SUMMARY) {
            LinearProgressIndicator(
                progress = { (state.currentIndex.toFloat() / state.steps.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        when (state.phase) {
            WorkoutPhase.LOADING -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Przygotowuję trening...")
                }
            }

            WorkoutPhase.ERROR -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.errorMessage ?: "Nie można uruchomić treningu")
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onExit) { Text("Wróć") }
                }
            }

            WorkoutPhase.ACTIVE -> {
                val step = state.currentStep ?: return@Column
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (state.readiness.volumeScale < 0.99f) {
                            Text(
                                text = "Tryb lżejszy (70% objętości)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        ExerciseAnimationView(
                            frameAName = step.frameA,
                            frameBName = step.frameB,
                            category = step.category,
                            exerciseName = step.exerciseName,
                            animate = true,
                            showBadge = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = step.exerciseName,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Seria ${step.setNumber} z ${step.totalSets}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(20.dp))

                        if (step.metricType == "TIME") {
                            Text(
                                text = formatSeconds(state.timerRemainingSec),
                                fontSize = 58.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Utrzymaj tempo i oddychaj spokojnie",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "${step.targetReps} powt.",
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Po wykonaniu serii naciśnij „Gotowe”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (step.metricType == "TIME") {
                            OutlinedButton(
                                onClick = viewModel::toggleTimerPause,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                            ) {
                                Icon(
                                    if (state.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null
                                )
                                Text(if (state.timerRunning) " Pauza" else " Wznów")
                            }
                        }
                        Button(
                            onClick = viewModel::completeCurrentStep,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(56.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Text("  Gotowe", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            WorkoutPhase.REST -> {
                val next = state.nextStep
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(16.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Czas na oddech",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = formatSeconds(state.timerRemainingSec),
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (next != null) {
                            Spacer(Modifier.height(24.dp))
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "Następne ćwiczenie",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        next.exerciseName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    val goal = if (next.metricType == "TIME") formatSeconds(next.targetDurationSec) else "${next.targetReps} powt."
                                    Text(
                                        "Seria ${next.setNumber}/${next.totalSets} • $goal",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = viewModel::skipRest,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null)
                        Text("  Pomiń przerwę", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            WorkoutPhase.RPE_SUMMARY, WorkoutPhase.SAVED -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Brawo! Trening ukończony 🎉",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Czas: ${formatSeconds(state.elapsedSeconds)} • Szac. spalenie: ~${state.estimatedCalories} kcal",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Jak oceniasz trudność dzisiejszej sesji?",
                        style = MaterialTheme.typography.titleLarge
                    )
                    RpeRating.entries.forEach { rpe ->
                        val selected = state.selectedRpe == rpe
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectRpe(rpe) },
                            shape = RoundedCornerShape(16.dp),
                            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(rpe.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    rpe.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.saveSessionAndFinish(onExit) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("Zapisz i aktualizuj cele", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
