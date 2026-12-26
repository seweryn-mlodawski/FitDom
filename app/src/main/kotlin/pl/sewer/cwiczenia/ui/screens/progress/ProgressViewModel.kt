package pl.sewer.cwiczenia.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.BodyMeasurementEntity
import pl.sewer.cwiczenia.data.db.ExerciseDao
import pl.sewer.cwiczenia.data.db.FitnessTestEntity
import pl.sewer.cwiczenia.data.db.PersonalRecordEntity
import pl.sewer.cwiczenia.data.db.WorkoutDao
import pl.sewer.cwiczenia.data.db.WorkoutSessionEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import pl.sewer.cwiczenia.data.prefs.UserProfile
import pl.sewer.cwiczenia.domain.GoalForecast
import pl.sewer.cwiczenia.domain.GoalForecastResult
import pl.sewer.cwiczenia.domain.WeightPoint
import javax.inject.Inject

data class RecordDisplay(
    val exerciseId: String,
    val exerciseName: String,
    val metricType: String,
    val value: Int,
    val achievedAtMillis: Long
)

data class ProgressUiState(
    val profile: UserProfile = UserProfile(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val forecast: GoalForecastResult = GoalForecastResult(0.0, null, ""),
    val bmi: Float = 0f,
    val bmiLabel: String = "—",
    val records: List<RecordDisplay> = emptyList(),
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val fitnessTests: List<FitnessTestEntity> = emptyList()
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val bodyDao: BodyDao,
    workoutDao: WorkoutDao,
    exerciseDao: ExerciseDao,
    prefs: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = combine(
        prefs.profileFlow,
        bodyDao.observeMeasurements(),
        workoutDao.observeAllRecords(),
        exerciseDao.observeAll(),
        combine(
            workoutDao.observeRecentSessions(30),
            bodyDao.observeFitnessTests()
        ) { s, t -> s to t }
    ) { profile, measurements, rawRecords, exercises, (sessions, tests) ->
        val exMap = exercises.associateBy { it.id }
        val latestWeight = measurements.lastOrNull()?.weightKg ?: profile.startWeightKg
        val bmi = GoalForecast.bmi(latestWeight, profile.heightCm)
        val baseMillis = measurements.firstOrNull()?.dateMillis ?: System.currentTimeMillis()
        val weightPoints = measurements.map {
            WeightPoint(
                dayOffset = (it.dateMillis - baseMillis) / 86_400_000.0,
                weightKg = it.weightKg.toDouble()
            )
        }
        val forecast = GoalForecast.forecast(weightPoints, profile.targetWeightKg)

        val recDisplay = rawRecords.mapNotNull { rec: PersonalRecordEntity ->
            val ex = exMap[rec.exerciseId] ?: return@mapNotNull null
            RecordDisplay(
                exerciseId = rec.exerciseId,
                exerciseName = ex.name,
                metricType = ex.metricType,
                value = if (ex.metricType == "TIME") rec.bestDurationSec else rec.bestReps,
                achievedAtMillis = rec.achievedAtMillis
            )
        }.sortedByDescending { it.achievedAtMillis }

        ProgressUiState(
            profile = profile,
            measurements = measurements,
            forecast = forecast,
            bmi = bmi,
            bmiLabel = GoalForecast.bmiLabel(bmi),
            records = recDisplay,
            sessions = sessions,
            fitnessTests = tests
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

    fun addMeasurement(weightKg: Float, waistCm: Float?) {
        viewModelScope.launch {
            bodyDao.insertMeasurement(
                BodyMeasurementEntity(
                    dateMillis = System.currentTimeMillis(),
                    weightKg = weightKg,
                    waistCm = waistCm
                )
            )
        }
    }
}
