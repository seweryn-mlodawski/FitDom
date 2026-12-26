package pl.sewer.cwiczenia.ui.screens.workout

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.PersonalRecordEntity
import pl.sewer.cwiczenia.data.db.PlanDao
import pl.sewer.cwiczenia.data.db.ProgressionTargetEntity
import pl.sewer.cwiczenia.data.db.SessionSetEntity
import pl.sewer.cwiczenia.data.db.WorkoutDao
import pl.sewer.cwiczenia.data.db.WorkoutSessionEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import pl.sewer.cwiczenia.domain.CalorieEstimator
import pl.sewer.cwiczenia.domain.ProgressionEngine
import pl.sewer.cwiczenia.domain.ReadinessLevel
import pl.sewer.cwiczenia.domain.RpeRating
import pl.sewer.cwiczenia.tts.TtsManager
import javax.inject.Inject

data class WorkoutStep(
    val exerciseId: String,
    val exerciseName: String,
    val category: String,
    val metricType: String,
    val met: Double,
    val frameA: String,
    val frameB: String,
    val setNumber: Int,
    val totalSets: Int,
    val targetReps: Int,
    val targetDurationSec: Int,
    val restSec: Int
)

enum class WorkoutPhase {
    LOADING, ACTIVE, REST, RPE_SUMMARY, SAVED, ERROR
}

data class WorkoutUiState(
    val phase: WorkoutPhase = WorkoutPhase.LOADING,
    val planId: String? = null,
    val planDayTitle: String = "",
    val readiness: ReadinessLevel = ReadinessLevel.OK,
    val steps: List<WorkoutStep> = emptyList(),
    val currentIndex: Int = 0,
    val timerRemainingSec: Int = 0,
    val timerRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val estimatedCalories: Int = 0,
    val selectedRpe: RpeRating = RpeRating.OK,
    val progressionNotes: List<String> = emptyList(),
    val errorMessage: String? = null
) {
    val currentStep: WorkoutStep? get() = steps.getOrNull(currentIndex)
    val nextStep: WorkoutStep? get() = steps.getOrNull(currentIndex + 1)
}

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val planDao: PlanDao,
    private val workoutDao: WorkoutDao,
    private val bodyDao: BodyDao,
    private val prefs: UserPreferencesRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val planDayId: Long = checkNotNull(savedStateHandle["planDayId"])
    private val readinessCode: Int = savedStateHandle["readiness"] ?: ReadinessLevel.OK.code

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var startedAtMillis: Long = System.currentTimeMillis()
    private var userWeightKg: Float = 80f
    private var ttsEnabled: Boolean = true
    private var beepEnabled: Boolean = true
    private val completedSets = mutableListOf<SessionSetEntity>()
    private var toneGenerator: ToneGenerator? = null

    init {
        viewModelScope.launch {
            loadWorkout()
        }
    }

    private suspend fun loadWorkout() {
        val profile = prefs.profileFlow.first()
        ttsEnabled = profile.ttsEnabled
        beepEnabled = profile.soundBeepEnabled
        userWeightKg = bodyDao.getLatestMeasurement()?.weightKg ?: profile.startWeightKg
        if (ttsEnabled) ttsManager.ensureInitialized()
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
        } catch (_: Exception) {
            toneGenerator = null
        }

        val readiness = ReadinessLevel.fromCode(readinessCode)
        val rawExercises = planDao.getExercisesForDay(planDayId)
        if (rawExercises.isEmpty()) {
            _uiState.update {
                it.copy(phase = WorkoutPhase.ERROR, errorMessage = "Ten dzień nie zawiera żadnych ćwiczeń.")
            }
            return
        }

        val steps = mutableListOf<WorkoutStep>()
        for (item in rawExercises) {
            val override = workoutDao.getProgressionTarget(item.planItem.exerciseId)
            val baseReps = override?.targetReps?.takeIf { it > 0 } ?: item.planItem.reps
            val baseDur = override?.targetDurationSec?.takeIf { it > 0 } ?: item.planItem.durationSec
            val scaledReps = ProgressionEngine.applyReadiness(baseReps, readiness, minFloor = 3)
            val scaledDur = ProgressionEngine.applyReadiness(baseDur, readiness, minFloor = 10)

            for (s in 1..item.planItem.sets) {
                steps.add(
                    WorkoutStep(
                        exerciseId = item.planItem.exerciseId,
                        exerciseName = item.exerciseName,
                        category = item.category,
                        metricType = item.metricType,
                        met = item.met,
                        frameA = item.frameA,
                        frameB = item.frameB,
                        setNumber = s,
                        totalSets = item.planItem.sets,
                        targetReps = scaledReps,
                        targetDurationSec = scaledDur,
                        restSec = item.planItem.restSec
                    )
                )
            }
        }

        startedAtMillis = System.currentTimeMillis()
        val first = steps.first()
        _uiState.value = WorkoutUiState(
            phase = WorkoutPhase.ACTIVE,
            planId = profile.activePlanId,
            planDayTitle = "Trening (${steps.size} serii)",
            readiness = readiness,
            steps = steps,
            currentIndex = 0,
            timerRemainingSec = if (first.metricType == "TIME") first.targetDurationSec else 0,
            timerRunning = first.metricType == "TIME"
        )
        announceStep(first)
        if (first.metricType == "TIME") {
            startCountdown(first.targetDurationSec) { completeCurrentStep() }
        }
    }

    private fun announceStep(step: WorkoutStep) {
        if (!ttsEnabled) return
        val goal = if (step.metricType == "TIME") {
            "${step.targetDurationSec} sekund"
        } else {
            "${step.targetReps} powtórzeń"
        }
        ttsManager.speak("${step.exerciseName}. Seria ${step.setNumber} z ${step.totalSets}. Cel: $goal.")
    }

    private fun playBeep() {
        if (!beepEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
        } catch (_: Exception) {
        }
    }

    private fun startCountdown(seconds: Int, onFinish: () -> Unit) {
        timerJob?.cancel()
        _uiState.update { it.copy(timerRemainingSec = seconds, timerRunning = true) }
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000)
                remaining--
                _uiState.update { it.copy(timerRemainingSec = remaining) }
                if (remaining in 1..3 && ttsEnabled) {
                    ttsManager.speak(remaining.toString())
                }
            }
            playBeep()
            _uiState.update { it.copy(timerRunning = false) }
            onFinish()
        }
    }

    fun toggleTimerPause() {
        val state = _uiState.value
        if (state.timerRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(timerRunning = false) }
        } else if (state.timerRemainingSec > 0) {
            val callback: () -> Unit = if (state.phase == WorkoutPhase.REST) {
                { startNextActiveStep() }
            } else {
                { completeCurrentStep() }
            }
            startCountdown(state.timerRemainingSec, callback)
        }
    }

    fun completeCurrentStep() {
        timerJob?.cancel()
        val state = _uiState.value
        val step = state.currentStep ?: return

        val actualDur = if (step.metricType == "TIME") {
            (step.targetDurationSec - state.timerRemainingSec).coerceAtLeast(1)
        } else {
            step.targetReps * 3
        }
        val kcal = CalorieEstimator.estimateKcal(step.met, userWeightKg, actualDur)

        completedSets.add(
            SessionSetEntity(
                sessionId = 0,
                exerciseId = step.exerciseId,
                setNumber = step.setNumber,
                targetReps = step.targetReps,
                actualReps = step.targetReps,
                targetDurationSec = step.targetDurationSec,
                actualDurationSec = if (step.metricType == "TIME") step.targetDurationSec else 0,
                rpe = 2
            )
        )

        val newCalories = state.estimatedCalories + kcal
        val isLast = state.currentIndex >= state.steps.lastIndex
        val totalElapsed = ((System.currentTimeMillis() - startedAtMillis) / 1000L).toInt().coerceAtLeast(1)

        if (isLast) {
            playBeep()
            if (ttsEnabled) ttsManager.speak("Trening ukończony! Świetna robota. Oceń trudność sesji.")
            _uiState.update {
                it.copy(
                    phase = WorkoutPhase.RPE_SUMMARY,
                    estimatedCalories = newCalories,
                    elapsedSeconds = totalElapsed,
                    timerRunning = false
                )
            }
        } else if (step.restSec > 0) {
            if (ttsEnabled) ttsManager.speak("Przerwa ${step.restSec} sekund.")
            _uiState.update {
                it.copy(
                    phase = WorkoutPhase.REST,
                    estimatedCalories = newCalories,
                    elapsedSeconds = totalElapsed
                )
            }
            startCountdown(step.restSec) { startNextActiveStep() }
        } else {
            _uiState.update { it.copy(estimatedCalories = newCalories, elapsedSeconds = totalElapsed) }
            startNextActiveStep()
        }
    }

    fun skipRest() {
        timerJob?.cancel()
        startNextActiveStep()
    }

    private fun startNextActiveStep() {
        val state = _uiState.value
        val nextIdx = state.currentIndex + 1
        val next = state.steps.getOrNull(nextIdx) ?: return
        _uiState.update {
            it.copy(
                phase = WorkoutPhase.ACTIVE,
                currentIndex = nextIdx,
                timerRemainingSec = if (next.metricType == "TIME") next.targetDurationSec else 0,
                timerRunning = next.metricType == "TIME"
            )
        }
        playBeep()
        announceStep(next)
        if (next.metricType == "TIME") {
            startCountdown(next.targetDurationSec) { completeCurrentStep() }
        }
    }

    fun selectRpe(rpe: RpeRating) {
        _uiState.update { it.copy(selectedRpe = rpe) }
    }

    fun saveSessionAndFinish(onDone: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val sessionId = workoutDao.insertSession(
                WorkoutSessionEntity(
                    planId = state.planId,
                    planDayTitle = state.planDayTitle,
                    startedAtMillis = startedAtMillis,
                    completedAtMillis = now,
                    durationSeconds = state.elapsedSeconds.coerceAtLeast(30),
                    estimatedCalories = state.estimatedCalories.coerceAtLeast(10),
                    overallRpe = state.selectedRpe.code,
                    readinessLevel = state.readiness.code,
                    volumeScale = state.readiness.volumeScale
                )
            )
            workoutDao.insertSets(
                completedSets.map { it.copy(sessionId = sessionId, rpe = state.selectedRpe.code) }
            )

            // Rekordy osobiste i auto-progresja
            val notes = mutableListOf<String>()
            val uniqueExercises = state.steps.distinctBy { it.exerciseId }
            for (ex in uniqueExercises) {
                val existingRecord = workoutDao.getRecord(ex.exerciseId)
                val newBestReps = if (ex.metricType == "REPS") {
                    maxOf(existingRecord?.bestReps ?: 0, ex.targetReps)
                } else {
                    existingRecord?.bestReps ?: 0
                }
                val newBestDur = if (ex.metricType == "TIME") {
                    maxOf(existingRecord?.bestDurationSec ?: 0, ex.targetDurationSec)
                } else {
                    existingRecord?.bestDurationSec ?: 0
                }
                if (existingRecord == null ||
                    newBestReps > existingRecord.bestReps ||
                    newBestDur > existingRecord.bestDurationSec
                ) {
                    workoutDao.upsertRecord(
                        PersonalRecordEntity(
                            exerciseId = ex.exerciseId,
                            bestReps = newBestReps,
                            bestDurationSec = newBestDur,
                            achievedAtMillis = now
                        )
                    )
                }

                // Progresja tylko dla sesji o normalnej energii (100%)
                if (state.readiness.volumeScale >= 0.99f) {
                    val prev = workoutDao.getProgressionTarget(ex.exerciseId)
                    val res = ProgressionEngine.nextTarget(
                        metricType = ex.metricType,
                        currentReps = ex.targetReps,
                        currentDurationSec = ex.targetDurationSec,
                        previousOkStreak = prev?.okSessionsStreak ?: 0,
                        rpe = state.selectedRpe
                    )
                    workoutDao.upsertProgressionTarget(
                        ProgressionTargetEntity(
                            exerciseId = ex.exerciseId,
                            targetReps = res.nextTargetReps,
                            targetDurationSec = res.nextTargetDurationSec,
                            okSessionsStreak = res.nextOkStreak,
                            updatedAtMillis = now
                        )
                    )
                    notes.add("${ex.exerciseName}: ${res.note}")
                }
            }

            _uiState.update { it.copy(phase = WorkoutPhase.SAVED, progressionNotes = notes) }
            delay(150)
            onDone()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        ttsManager.stop()
        toneGenerator?.release()
        super.onCleared()
    }
}
